package com.ejemplo.proveedor.service;

import com.ejemplo.proveedor.model.AsientoCorreccion;
import com.ejemplo.proveedor.model.TipoCorte;
import com.ejemplo.proveedor.repository.AsientoCorreccionRepository;
import java.util.List;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AsientoCorreccionService extends CrudService<AsientoCorreccion, Long> {
  private final AsientoCorreccionRepository asientoRepository;

  public AsientoCorreccionService(AsientoCorreccionRepository repository) {
    super(repository);
    this.asientoRepository = repository;
  }

  @Transactional(readOnly = true)
  public List<AsientoCorreccion> listarPorCorte(TipoCorte tipoCorte, Long corteId) {
    return asientoRepository.findAllByTipoCorteAndCorteIdOrderByFechaAsientoDesc(tipoCorte, corteId);
  }

  @Override
  protected void prepararNuevo(AsientoCorreccion datos) {
    datos.setAsientoId(null);
  }

  @Override
  protected void copiarEditables(AsientoCorreccion datos, AsientoCorreccion actual) {
    BeanUtils.copyProperties(datos, actual, "asientoId", "fechaAsiento");
  }
}
