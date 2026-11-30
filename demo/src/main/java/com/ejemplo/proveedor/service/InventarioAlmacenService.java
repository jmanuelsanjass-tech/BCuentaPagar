package com.ejemplo.proveedor.service;

import com.ejemplo.proveedor.model.InventarioAlmacen;
import com.ejemplo.proveedor.repository.AlmacenRepository;
import com.ejemplo.proveedor.repository.InventarioAlmacenRepository;
import com.ejemplo.proveedor.repository.ProductoVarianteRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InventarioAlmacenService extends CrudService<InventarioAlmacen, Long> {
  private final AlmacenRepository almacenRepository;
  private final ProductoVarianteRepository varianteRepository;

  public InventarioAlmacenService(InventarioAlmacenRepository repository, AlmacenRepository almacenRepository,
      ProductoVarianteRepository varianteRepository) {
    super(repository);
    this.almacenRepository = almacenRepository;
    this.varianteRepository = varianteRepository;
  }

  @Override protected void prepararNuevo(InventarioAlmacen datos) { datos.setIdInventario(null); }
  @Override protected void copiarEditables(InventarioAlmacen datos, InventarioAlmacen actual) {
    BeanUtils.copyProperties(datos, actual, "idInventario", "creadoEn", "actualizadoEn");
  }
  @Override protected void validarReferencias(InventarioAlmacen datos) {
    if (datos.getIdAlmacen() == null || !almacenRepository.existsById(datos.getIdAlmacen())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El almacén indicado no existe");
    }
    if (datos.getIdVariante() == null || !varianteRepository.existsById(datos.getIdVariante())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La variante indicada no existe");
    }
  }
}