package com.ejemplo.proveedor.service;

import com.ejemplo.proveedor.dto.UniversoActualizarRequest;
import com.ejemplo.proveedor.model.Universo;
import com.ejemplo.proveedor.repository.UniversoRepository;
import java.util.Optional;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UniversoService extends CrudService<Universo, Long> {
  private final UniversoRepository universoRepository;

  public UniversoService(UniversoRepository repository) {
    super(repository);
    this.universoRepository = repository;
  }

  @Override
  protected void prepararNuevo(Universo datos) {
    datos.setId(null);
    if (datos.getIndicador() == null) {
      datos.setIndicador(false);
    }
    if (datos.getCantidad() == null) {
      datos.setCantidad(0L);
    }
  }

  @Override
  protected void copiarEditables(Universo datos, Universo actual) {
    BeanUtils.copyProperties(datos, actual, "id");
  }

  @Override
  protected void validarReferencias(Universo datos) {
    boolean duplicado =
        datos.getId() == null
            ? universoRepository.existsByNumero1AndNumero2AndNumero3AndNumero4AndNumero5AndNumero6(
                datos.getNumero1(),
                datos.getNumero2(),
                datos.getNumero3(),
                datos.getNumero4(),
                datos.getNumero5(),
                datos.getNumero6())
            : universoRepository
                .existsByNumero1AndNumero2AndNumero3AndNumero4AndNumero5AndNumero6AndIdNot(
                    datos.getNumero1(),
                    datos.getNumero2(),
                    datos.getNumero3(),
                    datos.getNumero4(),
                    datos.getNumero5(),
                    datos.getNumero6(),
                    datos.getId());

    if (duplicado) {
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "La combinación de números ya existe en Universo");
    }
  }

  @Transactional
  public Optional<Universo> actualizarPorNumeros(UniversoActualizarRequest request) {
    return universoRepository
        .findByNumero1AndNumero2AndNumero3AndNumero4AndNumero5AndNumero6(
            request.r1(),
            request.r2(),
            request.r3(),
            request.r4(),
            request.r5(),
            request.r6())
        .map(
            universo -> {
              universo.setIndicador(true);
              universo.setFecha(request.fecha());
              universo.setCantidad(request.bolse());
              return universoRepository.saveAndFlush(universo);
            });
  }
}
