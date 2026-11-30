package com.ejemplo.proveedor.service;

import com.ejemplo.proveedor.model.AtributoProducto;
import com.ejemplo.proveedor.repository.AtributoProductoRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class AtributoProductoService extends CrudService<AtributoProducto, Long> {
  public AtributoProductoService(AtributoProductoRepository repository) { super(repository); }
  @Override protected void prepararNuevo(AtributoProducto datos) { datos.setIdAtributo(null); }
  @Override protected void copiarEditables(AtributoProducto datos, AtributoProducto actual) {
    BeanUtils.copyProperties(datos, actual, "idAtributo", "creadoEn");
  }
}