package com.ejemplo.proveedor.service;

import com.ejemplo.proveedor.model.MovimientoCaja;
import com.ejemplo.proveedor.repository.MovimientoCajaRepository;
import java.util.List;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MovimientoCajaService extends CrudService<MovimientoCaja, Long> {
  private final MovimientoCajaRepository movimientoRepository;

  public MovimientoCajaService(MovimientoCajaRepository repository) {
    super(repository);
    this.movimientoRepository = repository;
  }

  @Transactional(readOnly = true)
  public List<MovimientoCaja> listarPorTurno(Long turnoId) {
    return movimientoRepository.findAllByTurnoIdOrderByFechaMovimientoDesc(turnoId);
  }

  @Override
  protected void prepararNuevo(MovimientoCaja datos) {
    datos.setMovimientoId(null);
  }

  @Override
  protected void copiarEditables(MovimientoCaja datos, MovimientoCaja actual) {
    BeanUtils.copyProperties(datos, actual, "movimientoId", "fechaMovimiento");
  }
}
