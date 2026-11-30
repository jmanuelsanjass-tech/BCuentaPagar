package com.ejemplo.proveedor.service;

import com.ejemplo.proveedor.model.AtributoValor;
import com.ejemplo.proveedor.repository.AtributoProductoRepository;
import com.ejemplo.proveedor.repository.AtributoValorRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AtributoValorService extends CrudService<AtributoValor, Long> {
  private final AtributoProductoRepository atributoRepository;
  public AtributoValorService(AtributoValorRepository repository, AtributoProductoRepository atributoRepository) {
    super(repository);
    this.atributoRepository = atributoRepository;
  }
  @Override protected void prepararNuevo(AtributoValor datos) { datos.setIdValor(null); }
  @Override protected void copiarEditables(AtributoValor datos, AtributoValor actual) {
    BeanUtils.copyProperties(datos, actual, "idValor");
  }
  @Override protected void validarReferencias(AtributoValor datos) {
    if (datos.getIdAtributo() == null || !atributoRepository.existsById(datos.getIdAtributo())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El atributo indicado no existe");
    }
  }
}