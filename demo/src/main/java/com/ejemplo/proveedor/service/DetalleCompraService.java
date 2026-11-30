package com.ejemplo.proveedor.service;

import com.ejemplo.proveedor.dto.DetalleCompraRequest;
import com.ejemplo.proveedor.dto.DetalleCompraResponse;
import com.ejemplo.proveedor.model.Compra;
import com.ejemplo.proveedor.model.DetalleCompra;
import com.ejemplo.proveedor.repository.CompraRepository;
import com.ejemplo.proveedor.repository.DetalleCompraRepository;
import com.ejemplo.proveedor.repository.InventarioProductoRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DetalleCompraService {
  private static final BigDecimal MAX_IMPORTE = new BigDecimal("999999999999.99");
  private final DetalleCompraRepository repository;
  private final CompraRepository compraRepository;
  private final InventarioProductoRepository productoRepository;

  public DetalleCompraService(DetalleCompraRepository repository, CompraRepository compraRepository,
      InventarioProductoRepository productoRepository) {
    this.repository = repository;
    this.compraRepository = compraRepository;
    this.productoRepository = productoRepository;
  }

  @Transactional(readOnly = true)
  public List<DetalleCompraResponse> listar() {
    return repository.findAll().stream().map(this::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public List<DetalleCompraResponse> listarPorCompra(Long idCompra) {
    verificarCompra(idCompra);
    return repository.findAllByCompra_IdCompraOrderByIdDetalleCompra(idCompra)
        .stream().map(this::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public Optional<DetalleCompraResponse> obtener(Long id) {
    return repository.findById(id).map(this::toResponse);
  }

  @Transactional
  public DetalleCompraResponse crear(DetalleCompraRequest request) {
    Compra compra = obtenerCompra(request.idCompra());
    validarProducto(request.idProducto());
    DetalleCompra detalle = new DetalleCompra();
    aplicar(detalle, compra, request);
    DetalleCompra guardado = repository.saveAndFlush(detalle);
    recalcularCompra(compra);
    return toResponse(guardado);
  }

  @Transactional
  public Optional<DetalleCompraResponse> actualizar(Long id, DetalleCompraRequest request) {
    return repository.findById(id).map(detalle -> {
      Compra compraAnterior = detalle.getCompra();
      Compra compraNueva = obtenerCompra(request.idCompra());
      validarProducto(request.idProducto());
      aplicar(detalle, compraNueva, request);
      DetalleCompra guardado = repository.saveAndFlush(detalle);
      if (!compraAnterior.getIdCompra().equals(compraNueva.getIdCompra())) {
        recalcularCompra(compraAnterior);
      }
      recalcularCompra(compraNueva);
      return toResponse(guardado);
    });
  }

  @Transactional
  public boolean eliminar(Long id) {
    return repository.findById(id).map(detalle -> {
      Compra compra = detalle.getCompra();
      repository.delete(detalle);
      repository.flush();
      recalcularCompra(compra);
      return true;
    }).orElse(false);
  }

  private void aplicar(DetalleCompra detalle, Compra compra, DetalleCompraRequest request) {
    BigDecimal subtotal = request.costoUnitario()
        .multiply(BigDecimal.valueOf(request.cantidad())).setScale(2, RoundingMode.HALF_UP);
    validarImporte(subtotal);
    detalle.setCompra(compra);
    detalle.setProducto(productoRepository.getReferenceById(request.idProducto()));
    detalle.setCantidad(request.cantidad());
    detalle.setCostoUnitario(request.costoUnitario());
    detalle.setSubtotal(subtotal);
  }

  private void recalcularCompra(Compra compra) {
    BigDecimal subtotal = repository.findAllByCompra_IdCompraOrderByIdDetalleCompra(compra.getIdCompra())
        .stream().map(DetalleCompra::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add)
        .setScale(2, RoundingMode.HALF_UP);
    BigDecimal total = subtotal.add(compra.getIva()).setScale(2, RoundingMode.HALF_UP);
    validarImporte(subtotal);
    validarImporte(total);
    compra.setSubtotal(subtotal);
    compra.setTotal(total);
    compraRepository.saveAndFlush(compra);
  }

  private void validarImporte(BigDecimal importe) {
    if (importe.compareTo(MAX_IMPORTE) > 0) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El importe calculado excede el máximo permitido");
    }
  }

  private Compra obtenerCompra(Long idCompra) {
    return compraRepository.findById(idCompra)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la compra indicada"));
  }

  private void verificarCompra(Long idCompra) { obtenerCompra(idCompra); }

  private void validarProducto(Long idProducto) {
    if (!productoRepository.existsById(idProducto)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el producto indicado");
    }
  }

  private DetalleCompraResponse toResponse(DetalleCompra detalle) {
    return new DetalleCompraResponse(detalle.getIdDetalleCompra(), detalle.getCompra().getIdCompra(),
        detalle.getProducto().getIdProducto(), detalle.getCantidad(), detalle.getCostoUnitario(),
        detalle.getSubtotal(), detalle.getFechaAuditoria());
  }
}