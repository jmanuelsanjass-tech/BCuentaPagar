package com.ejemplo.proveedor.service;

import com.ejemplo.proveedor.model.ConteoDenominacion;
import com.ejemplo.proveedor.repository.ConteoDenominacionRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ConteoDenominacionService extends CrudService<ConteoDenominacion, Long> {
  private static final BigDecimal SUBTOTAL_MAXIMO = new BigDecimal("9999999999.99");
  private final ConteoDenominacionRepository conteoRepository;

  public ConteoDenominacionService(ConteoDenominacionRepository repository) {
    super(repository);
    this.conteoRepository = repository;
  }

  @Transactional(readOnly = true)
  public List<ConteoDenominacion> listarPorTurno(Long turnoId) {
    return conteoRepository.findAllByTurnoIdOrderByDenominacionDescTipoAsc(turnoId);
  }

  @Override
  protected void prepararNuevo(ConteoDenominacion datos) {
    datos.setConteoId(null);
    calcularSubtotal(datos);
  }

  @Override
  protected void copiarEditables(ConteoDenominacion datos, ConteoDenominacion actual) {
    BeanUtils.copyProperties(datos, actual, "conteoId", "subtotal");
    calcularSubtotal(actual);
  }

  private void calcularSubtotal(ConteoDenominacion datos) {
    BigDecimal subtotal =
        datos.getDenominacion().multiply(BigDecimal.valueOf(datos.getPiezas())).setScale(2);
    if (subtotal.compareTo(SUBTOTAL_MAXIMO) > 0) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "El subtotal excede el máximo permitido por la base de datos.");
    }
    datos.setSubtotal(subtotal);
  }
}
