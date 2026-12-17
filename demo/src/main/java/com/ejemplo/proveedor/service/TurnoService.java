package com.ejemplo.proveedor.service;

import com.ejemplo.proveedor.model.Turno;
import com.ejemplo.proveedor.repository.TurnoRepository;
import java.util.List;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TurnoService extends CrudService<Turno, Long> {
  private final TurnoRepository turnoRepository;

  public TurnoService(TurnoRepository repository) {
    super(repository);
    this.turnoRepository = repository;
  }

  @Transactional(readOnly = true)
  public List<Turno> listarPorCaja(Integer cajaId) {
    return turnoRepository.findAllByCajaIdOrderByFechaAperturaDesc(cajaId);
  }

  @Override
  protected void prepararNuevo(Turno datos) {
    datos.setTurnoId(null);
  }

  @Override
  protected void copiarEditables(Turno datos, Turno actual) {
    BeanUtils.copyProperties(datos, actual, "turnoId", "fechaApertura");
  }
}
