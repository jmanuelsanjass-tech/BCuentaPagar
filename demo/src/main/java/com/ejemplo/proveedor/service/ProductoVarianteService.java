package com.ejemplo.proveedor.service;

import com.ejemplo.proveedor.model.ProductoVariante;
import com.ejemplo.proveedor.repository.InventarioProductoRepository;
import com.ejemplo.proveedor.repository.ProductoVarianteRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductoVarianteService extends CrudService<ProductoVariante, Long> {
  private final InventarioProductoRepository productoRepository;

  public ProductoVarianteService(ProductoVarianteRepository repository, InventarioProductoRepository productoRepository) {
    super(repository);
    this.productoRepository = productoRepository;
  }

  @Override protected void prepararNuevo(ProductoVariante datos) { datos.setIdVariante(null); }
  @Override protected void copiarEditables(ProductoVariante datos, ProductoVariante actual) {
    BeanUtils.copyProperties(datos, actual, "idVariante", "creadoEn", "actualizadoEn");
  }
  @Override protected void validarReferencias(ProductoVariante datos) {
    if (datos.getIdProducto() == null || !productoRepository.existsById(datos.getIdProducto())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El producto indicado no existe");
    }
  }
}