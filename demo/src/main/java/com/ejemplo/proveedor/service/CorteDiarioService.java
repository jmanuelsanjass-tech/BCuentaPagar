package com.ejemplo.proveedor.service;

import com.ejemplo.proveedor.model.CorteDiario;
import com.ejemplo.proveedor.repository.CorteDiarioRepository;
import java.util.List;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CorteDiarioService extends CrudService<CorteDiario, Long> {
  private final CorteDiarioRepository corteRepository;

  public CorteDiarioService(CorteDiarioRepository repository) {
    super(repository);
    this.corteRepository = repository;
  }

  @Transactional(readOnly = true)
  public List<CorteDiario> listarPorCaja(Integer cajaId) {
    return corteRepository.findAllByCajaIdOrderByFechaCorteDesc(cajaId);
  }

  @Override
  protected void prepararNuevo(CorteDiario datos) {
    datos.setCorteDiarioId(null);
  }

  @Override
  protected void copiarEditables(CorteDiario datos, CorteDiario actual) {
    BeanUtils.copyProperties(datos, actual, "corteDiarioId", "fechaRegistro");
  }
}
