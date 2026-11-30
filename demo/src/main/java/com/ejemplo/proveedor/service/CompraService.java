package com.ejemplo.proveedor.service;

import com.ejemplo.proveedor.dto.CompraRequest;
import com.ejemplo.proveedor.dto.CompraResponse;
import com.ejemplo.proveedor.model.Compra;
import com.ejemplo.proveedor.repository.CompraRepository;
import com.ejemplo.proveedor.repository.ProveedorRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CompraService {
  private static final BigDecimal MAX_IMPORTE = new BigDecimal("999999999999.99");
  private final CompraRepository repository;
  private final ProveedorRepository proveedorRepository;

  public CompraService(CompraRepository repository, ProveedorRepository proveedorRepository) {
    this.repository = repository;
    this.proveedorRepository = proveedorRepository;
  }

  @Transactional(readOnly = true)
  public List<CompraResponse> listar() {
    return repository.findAll().stream().map(this::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public Optional<CompraResponse> obtener(Long id) {
    return repository.findById(id).map(this::toResponse);
  }

  @Transactional
  public CompraResponse crear(CompraRequest request) {
    validar(request, null);
    Compra compra = new Compra();
    aplicar(compra, request);
    return toResponse(repository.saveAndFlush(compra));
  }

  @Transactional
  public Optional<CompraResponse> actualizar(Long id, CompraRequest request) {
    return repository.findById(id).map(compra -> {
      validar(request, id);
      aplicar(compra, request);
      return toResponse(repository.saveAndFlush(compra));
    });
  }

  @Transactional
  public boolean eliminar(Long id) {
    return repository.findById(id).map(compra -> {
      repository.delete(compra);
      return true;
    }).orElse(false);
  }

  private void validar(CompraRequest request, Long id) {
    String folio = request.folioCompra().trim();
    boolean duplicado = id == null
        ? repository.existsByFolioCompra(folio)
        : repository.existsByFolioCompraAndIdCompraNot(folio, id);
    if (duplicado) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "El folio de compra ya existe");
    }
    if (!proveedorRepository.existsById(request.idProveedor())) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el proveedor indicado");
    }
    BigDecimal iva = request.iva() == null ? BigDecimal.ZERO : request.iva();
    if (iva.compareTo(MAX_IMPORTE) > 0) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El IVA excede el máximo permitido");
    }
  }

  private void aplicar(Compra compra, CompraRequest request) {
    compra.setFolioCompra(request.folioCompra().trim());
    compra.setProveedor(proveedorRepository.getReferenceById(request.idProveedor()));
    compra.setFechaCompra(request.fechaCompra() == null ? LocalDate.now() : request.fechaCompra());
    compra.setIva(request.iva() == null ? BigDecimal.ZERO : request.iva());
    compra.setMetodoPago(request.metodoPago() == null ? "CREDITO" : request.metodoPago());
    compra.setEstatus(request.estatus() == null ? "PENDIENTE" : request.estatus());
    compra.setObservaciones(request.observaciones());
    compra.setUsuarioAuditoria(usuarioAutenticado());
    compra.setTotal(compra.getSubtotal().add(compra.getIva()));
    if (compra.getTotal().compareTo(MAX_IMPORTE) > 0) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El total excede el máximo permitido");
    }
  }

  private CompraResponse toResponse(Compra compra) {
    return new CompraResponse(compra.getIdCompra(), compra.getFolioCompra(),
        compra.getProveedor().getIdProveedor(), compra.getFechaCompra(), compra.getSubtotal(), compra.getIva(),
        compra.getTotal(), compra.getMetodoPago(), compra.getEstatus(), compra.getObservaciones(),
        compra.getFechaAuditoria(), compra.getUsuarioAuditoria());
  }

  private String usuarioAutenticado() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null || !authentication.isAuthenticated()
        || "anonymousUser".equals(authentication.getName())) return null;
    return authentication.getName();
  }
}