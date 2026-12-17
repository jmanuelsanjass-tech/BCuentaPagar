package com.ejemplo.proveedor.service;

import com.ejemplo.proveedor.dto.VentaDetalleRequest;
import com.ejemplo.proveedor.dto.VentaDetalleResponse;
import com.ejemplo.proveedor.dto.VentaRequest;
import com.ejemplo.proveedor.dto.VentaReporteResponse;
import com.ejemplo.proveedor.dto.VentaResponse;
import com.ejemplo.proveedor.model.Cliente;
import com.ejemplo.proveedor.model.Producto;
import com.ejemplo.proveedor.model.Venta;
import com.ejemplo.proveedor.model.VentaDetalle;
import com.ejemplo.proveedor.repository.VentaRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.text.Normalizer;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class VentaService {

  private static final BigDecimal MAX_AMOUNT = new BigDecimal("9999999999.99");
  private static final BigDecimal IVA_FACTOR = new BigDecimal("1.16");
  private static final BigDecimal IVA_RATE = new BigDecimal("0.16");
  private static final String PAYMENT_CASH = "Pesos";
  private static final String PAYMENT_CREDIT_CARD = "Tarjeta Credito";

  private final VentaRepository repository;

  @PersistenceContext
  private EntityManager entityManager;

  public VentaService(VentaRepository repository) {
    this.repository = repository;
  }

  @Transactional(readOnly = true)
  public List<VentaResponse> listar() {
    return repository.findAll().stream().map(this::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public List<VentaReporteResponse> generarReporte(
      LocalDate fechaInicio,
      LocalDate fechaFin,
      Long clienteId,
      Long proveedorId) {
    if (fechaInicio == null || fechaFin == null) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Debes indicar la fecha inicial y la fecha final");
    }
    if (fechaInicio.isAfter(fechaFin)) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "La fecha inicial no puede ser posterior a la fecha final");
    }

    return repository.generarReporte(
        fechaInicio.atStartOfDay(),
        fechaFin.plusDays(1).atStartOfDay(),
        clienteId,
        proveedorId);
  }

  @Transactional(readOnly = true)
  public Optional<VentaResponse> obtener(Long ventaId) {
    return repository.findWithDetailsByIdVenta(ventaId).map(this::toResponse);
  }

  @Transactional
  public VentaResponse crear(VentaRequest request) {
    Venta venta = new Venta();
    aplicarRequest(venta, request);
    Venta guardada = repository.saveAndFlush(venta);
    return cargarRespuesta(guardada.getIdVenta());
  }

  @Transactional
  public Optional<VentaResponse> actualizar(Long ventaId, VentaRequest request) {
    return repository.findById(ventaId).map(venta -> {
      aplicarRequest(venta, request);
      repository.saveAndFlush(venta);
      return cargarRespuesta(ventaId);
    });
  }

  @Transactional
  public boolean eliminar(Long ventaId) {
    return repository.findById(ventaId).map(venta -> {
      repository.delete(venta);
      return true;
    }).orElse(false);
  }

  private void aplicarRequest(Venta venta, VentaRequest request) {
    List<VentaDetalle> detalles = request.detalles().stream()
        .map(this::toDetalle)
        .toList();
    BigDecimal subtotal = BigDecimal.ZERO.setScale(2);
    BigDecimal descuentoDetalles = BigDecimal.ZERO.setScale(2);
    BigDecimal importeTotalConIva = BigDecimal.ZERO.setScale(2);
    for (VentaDetalle detalle : detalles) {
      BigDecimal importe = BigDecimal.valueOf(detalle.getCantidad())
          .multiply(detalle.getPrecioUnitario())
          .setScale(2, RoundingMode.HALF_UP);
      if (detalle.getDescuento().compareTo(importe) > 0) {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST, "El descuento no puede exceder el subtotal del detalle");
      }
      subtotal = subtotal.add(importe);
      descuentoDetalles = descuentoDetalles.add(detalle.getDescuento());
      importeTotalConIva = importeTotalConIva.add(importeLineaConIva(
          detalle.getCantidad(), detalle.getPrecioUnitario()));
    }

    BigDecimal descuentoVenta = request.descuento() == null
        ? BigDecimal.ZERO.setScale(2)
        : request.descuento().setScale(2, RoundingMode.HALF_UP);
    BigDecimal descuento = descuentoVenta.add(descuentoDetalles).setScale(2, RoundingMode.HALF_UP);
    BigDecimal iva = calcularIvaSobreImporteConIva(importeTotalConIva);
    if (descuento.compareTo(subtotal) > 0) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "El descuento no puede exceder el subtotal");
    }
    BigDecimal total = redondearTotalArriba(subtotal.subtract(descuento).add(iva));

    PagoVenta pago = calcularPago(
        total, request.montoRecibido(), request.tipoMoneda());

    if (subtotal.compareTo(MAX_AMOUNT) > 0
        || importeTotalConIva.compareTo(MAX_AMOUNT) > 0
        || descuento.compareTo(MAX_AMOUNT) > 0
        || iva.compareTo(MAX_AMOUNT) > 0
        || total.compareTo(MAX_AMOUNT) > 0
        || pago.montoRecibido().compareTo(MAX_AMOUNT) > 0
        || pago.montoSobrante().compareTo(MAX_AMOUNT) > 0) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Los importes exceden el máximo permitido para una venta");
    }

    venta.setCliente(entityManager.getReference(Cliente.class, request.clienteId()));
    venta.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
    venta.setDescuento(descuento);
    venta.setIva(iva);
    venta.setTotal(total);
    venta.setMontoRecibido(pago.montoRecibido());
    venta.setMontoSobrante(pago.montoSobrante());
    venta.setTipoMoneda(pago.tipoMoneda());
    venta.setBancoCorto(limpiarBancoCorto(request.bancoCorto()));
    if (request.estado() != null) {
      venta.setEstado(request.estado());
    }
    venta.setUsuarioAuditoria(usuarioAutenticado());
    venta.setQrCode(request.qrCode());
    venta.reemplazarDetalles(detalles);
  }

  static BigDecimal importeLineaConIva(int cantidad, BigDecimal precioUnitario) {
    BigDecimal precioConIva = precioUnitario.multiply(IVA_FACTOR)
        .setScale(2, RoundingMode.HALF_UP)
        .setScale(0, RoundingMode.CEILING);
    return precioConIva.multiply(BigDecimal.valueOf(cantidad))
        .setScale(2, RoundingMode.HALF_UP)
        .setScale(0, RoundingMode.CEILING)
        .setScale(2);
  }

  static BigDecimal redondearTotalArriba(BigDecimal total) {
    return total.setScale(2, RoundingMode.HALF_UP)
        .setScale(0, RoundingMode.CEILING)
        .setScale(2);
  }

  static BigDecimal calcularIvaSobreImporteConIva(BigDecimal importeTotalConIva) {
    return importeTotalConIva.multiply(IVA_RATE).setScale(2, RoundingMode.HALF_UP);
  }

  private VentaDetalle toDetalle(VentaDetalleRequest request) {
    VentaDetalle detalle = new VentaDetalle();
    detalle.setProducto(entityManager.getReference(Producto.class, request.idProducto()));
    detalle.setCantidad(request.cantidad());
    detalle.setPrecioUnitario(request.precioUnitario());
    detalle.setDescuento(request.descuento() == null
        ? BigDecimal.ZERO.setScale(2)
        : request.descuento().setScale(2, RoundingMode.HALF_UP));
    detalle.setUsuarioAuditoria(usuarioAutenticado());
    return detalle;
  }

  private VentaResponse cargarRespuesta(Long ventaId) {
    entityManager.clear();
    return repository.findWithDetailsByIdVenta(ventaId)
        .map(this::toResponse)
        .orElseThrow(() -> new IllegalStateException("No se pudo recargar la venta guardada"));
  }

  private String usuarioAutenticado() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null || !authentication.isAuthenticated()
        || "anonymousUser".equals(authentication.getName())) {
      return null;
    }
    return authentication.getName();
  }

  static PagoVenta calcularPago(
      BigDecimal total, BigDecimal montoRecibidoRequest, String tipoMonedaRequest) {
    String tipoMoneda = tipoMonedaRequest == null || tipoMonedaRequest.isBlank()
        ? PAYMENT_CASH
        : tipoMonedaRequest.trim();
    String tipoNormalizado = Normalizer.normalize(tipoMoneda, Normalizer.Form.NFD)
        .replaceAll("\\p{M}+", "");
    if ("tarjeta de credito".equalsIgnoreCase(tipoNormalizado)) {
      tipoMoneda = PAYMENT_CREDIT_CARD;
    } else if (PAYMENT_CASH.equalsIgnoreCase(tipoMoneda)) {
      tipoMoneda = PAYMENT_CASH;
    }
    if (PAYMENT_CREDIT_CARD.equals(tipoMoneda)) {
      return new PagoVenta(total, BigDecimal.ZERO.setScale(2), tipoMoneda);
    }
    if (!PAYMENT_CASH.equals(tipoMoneda)) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "El tipo de pago debe ser Pesos o Tarjeta de Credito");
    }

    BigDecimal montoRecibido = montoRecibidoRequest == null
        ? total
        : montoRecibidoRequest.setScale(2, RoundingMode.HALF_UP);
    if (montoRecibido.compareTo(total) < 0) {
    throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "El monto recibido no puede ser menor que el total");
    }
    BigDecimal montoSobrante = montoRecibido.subtract(total).setScale(2, RoundingMode.HALF_UP);
    return new PagoVenta(montoRecibido, montoSobrante, tipoMoneda);
  }

  record PagoVenta(BigDecimal montoRecibido, BigDecimal montoSobrante, String tipoMoneda) {
  }

  private String limpiarBancoCorto(String bancoCorto) {
    return bancoCorto == null || bancoCorto.isBlank() ? null : bancoCorto.trim();
  }

  private VentaResponse toResponse(Venta venta) {
    List<VentaDetalleResponse> detalles = venta.getDetalles().stream()
        .map(detalle -> new VentaDetalleResponse(
            detalle.getDetalleId(),
            detalle.getProducto().getIdProducto(),
            detalle.getProducto().getCodigoBarras(),
            detalle.getProducto().getNombre(),
            detalle.getCantidad(),
            detalle.getPrecioUnitario(),
            detalle.getSubtotal(),
            detalle.getDescuento(),
            detalle.getIva(),
            detalle.getTotal()))
        .toList();
    return new VentaResponse(
        venta.getIdVenta(),
        venta.getCliente().getIdCliente(),
        venta.getFechaVenta(),
        venta.getSubtotal(),
        venta.getDescuento(),
        venta.getIva(),
        venta.getTotal(),
        venta.getMontoRecibido(),
        venta.getMontoSobrante(),
        venta.getTipoMoneda(),
        venta.getBancoCorto(),
        venta.getEstado(),
        venta.getUsuarioAuditoria(),
        venta.getFechaAuditoria(),
        venta.getQrCode(),
        detalles);
  }
}
