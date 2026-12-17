package com.ejemplo.proveedor.service;

import com.ejemplo.proveedor.model.CorteMensual;
import com.ejemplo.proveedor.repository.CorteMensualRepository;
import java.util.List;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CorteMensualService extends CrudService<CorteMensual, Long> {
  private final CorteMensualRepository corteRepository;

  public CorteMensualService(CorteMensualRepository repository) {
    super(repository);
    this.corteRepository = repository;
  }

  @Transactional(readOnly = true)
  public List<CorteMensual> listarPorSucursal(Integer sucursalId) {
    return corteRepository.findAllBySucursalIdOrderByAnioDescMesDesc(sucursalId);
  }

  @Override
  protected void prepararNuevo(CorteMensual datos) {
    datos.setCorteMensualId(null);
  }

  @Override
  protected void copiarEditables(CorteMensual datos, CorteMensual actual) {
    BeanUtils.copyProperties(datos, actual, "corteMensualId", "fechaRegistro");
  }
}
