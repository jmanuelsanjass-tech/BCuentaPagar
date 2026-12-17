package com.ejemplo.proveedor.service;

import com.ejemplo.proveedor.model.InventarioProducto;
import com.ejemplo.proveedor.repository.InventarioProductoRepository;
import com.ejemplo.proveedor.repository.ProveedorRepository;
import java.math.BigDecimal;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InventarioProductoService extends CrudService<InventarioProducto, Long> {
  private final InventarioProductoRepository inventarioRepository;
  private final ProveedorRepository proveedorRepository;

  public InventarioProductoService(InventarioProductoRepository repository, ProveedorRepository proveedorRepository) {
    super(repository);
    this.inventarioRepository = repository;
    this.proveedorRepository = proveedorRepository;
  }

  @Override protected void prepararNuevo(InventarioProducto datos) {
    datos.setIdProducto(null);
    datos.setCreadoEn(null);
    datos.setFechaRegistro(null);
    datos.setFechaAuditoria(null);
    if (datos.getStock() == null) datos.setStock(0);
    if (datos.getStockMin() == null) datos.setStockMin(0);
    if (datos.getCostoUnitario() == null) datos.setCostoUnitario(BigDecimal.ZERO);
    if (datos.getUnidadMedida() == null) datos.setUnidadMedida("PIEZA");
    if (datos.getEstado() == null) datos.setEstado("activo");
    if (datos.getActivo() == null) datos.setActivo(true);
  }
  @Override protected void copiarEditables(InventarioProducto datos, InventarioProducto actual) {
    BeanUtils.copyProperties(datos, actual, "idProducto", "fechaRegistro", "creadoEn",
        "actualizadoEn", "fechaAuditoria");
  }
  @Override protected void validarReferencias(InventarioProducto datos) {
    if (datos.getCodigoProducto() == null || datos.getCodigoProducto().isBlank()
        || datos.getCodigoBarras() == null || datos.getCodigoBarras().isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
          "Código de producto y código de barras son obligatorios");
    }
    datos.setCodigoProducto(datos.getCodigoProducto().trim());
    datos.setCodigoBarras(datos.getCodigoBarras().trim());
    boolean codigoDuplicado = datos.getIdProducto() == null
        ? inventarioRepository.existsByCodigoProducto(datos.getCodigoProducto())
        : inventarioRepository.existsByCodigoProductoAndIdProductoNot(
            datos.getCodigoProducto(), datos.getIdProducto());
    if (codigoDuplicado) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "El código de producto ya existe");
    }
    boolean barrasDuplicado = datos.getIdProducto() == null
        ? inventarioRepository.existsByCodigoBarras(datos.getCodigoBarras())
        : inventarioRepository.existsByCodigoBarrasAndIdProductoNot(
            datos.getCodigoBarras(), datos.getIdProducto());
    if (barrasDuplicado) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "El código de barras ya existe");
    }
    if (datos.getEstado() != null && !datos.getEstado().matches("activo|inactivo")) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El estado debe ser activo o inactivo");
    }
    if (datos.getIdProveedor() != null && !proveedorRepository.existsById(datos.getIdProveedor())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El proveedor indicado no existe");
    }
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication != null && authentication.isAuthenticated()
        && !"anonymousUser".equals(authentication.getName())) {
      datos.setUsuarioAuditoria(authentication.getName());
    }
  }
}