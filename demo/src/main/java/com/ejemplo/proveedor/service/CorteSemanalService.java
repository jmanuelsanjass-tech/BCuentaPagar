package com.ejemplo.proveedor.service;

import com.ejemplo.proveedor.model.CorteSemanal;
import com.ejemplo.proveedor.repository.CorteSemanalRepository;
import java.util.List;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CorteSemanalService extends CrudService<CorteSemanal, Long> {
  private final CorteSemanalRepository corteRepository;

  public CorteSemanalService(CorteSemanalRepository repository) {
    super(repository);
    this.corteRepository = repository;
  }

  @Transactional(readOnly = true)
  public List<CorteSemanal> listarPorSucursal(Integer sucursalId) {
    return corteRepository.findAllBySucursalIdOrderByFechaInicioDesc(sucursalId);
  }

  @Override
  protected void prepararNuevo(CorteSemanal datos) {
    datos.setCorteSemanalId(null);
    validarFechas(datos);
  }

  @Override
  protected void copiarEditables(CorteSemanal datos, CorteSemanal actual) {
    BeanUtils.copyProperties(datos, actual, "corteSemanalId", "fechaRegistro");
    validarFechas(actual);
  }

  private void validarFechas(CorteSemanal datos) {
    if (datos.getFechaInicio() != null
        && datos.getFechaFin() != null
        && datos.getFechaFin().isBefore(datos.getFechaInicio())) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "La fecha fin no puede ser anterior a la fecha inicio.");
    }
  }
}
