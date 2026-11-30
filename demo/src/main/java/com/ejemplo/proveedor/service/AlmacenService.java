package com.ejemplo.proveedor.service;

import com.ejemplo.proveedor.model.Almacen;
import com.ejemplo.proveedor.repository.AlmacenRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class AlmacenService extends CrudService<Almacen, Long> {
  public AlmacenService(AlmacenRepository repository) { super(repository); }
  @Override protected void prepararNuevo(Almacen datos) { datos.setIdAlmacen(null); }
  @Override protected void copiarEditables(Almacen datos, Almacen actual) {
    BeanUtils.copyProperties(datos, actual, "idAlmacen", "creadoEn", "actualizadoEn");
  }
}