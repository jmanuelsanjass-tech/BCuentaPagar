package com.ejemplo.proveedor.service;

import com.ejemplo.proveedor.model.Caja;
import com.ejemplo.proveedor.repository.CajaRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class CajaService extends CrudService<Caja, Integer> {
  public CajaService(CajaRepository repository) {
    super(repository);
  }

  @Override
  protected void prepararNuevo(Caja datos) {
    datos.setCajaId(null);
  }

  @Override
  protected void copiarEditables(Caja datos, Caja actual) {
    BeanUtils.copyProperties(datos, actual, "cajaId", "creadoEn");
  }
}
