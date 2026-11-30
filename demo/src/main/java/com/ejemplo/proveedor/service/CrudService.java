package com.ejemplo.proveedor.service;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

public abstract class CrudService<T, ID> {
  protected final JpaRepository<T, ID> repository;

  protected CrudService(JpaRepository<T, ID> repository) {
    this.repository = repository;
  }

  @Transactional(readOnly = true)
  public List<T> listar() { return repository.findAll(); }

  @Transactional(readOnly = true)
  public Optional<T> obtener(ID id) { return repository.findById(id); }

  @Transactional
  public T crear(T datos) {
    prepararNuevo(datos);
    validarReferencias(datos);
    return repository.saveAndFlush(datos);
  }

  @Transactional
  public Optional<T> actualizar(ID id, T datos) {
    return repository.findById(id).map(actual -> {
      copiarEditables(datos, actual);
      validarReferencias(actual);
      return repository.saveAndFlush(actual);
    });
  }

  @Transactional
  public boolean eliminar(ID id) {
    return repository.findById(id).map(actual -> {
      repository.delete(actual);
      return true;
    }).orElse(false);
  }

  protected abstract void prepararNuevo(T datos);
  protected abstract void copiarEditables(T datos, T actual);
  protected void validarReferencias(T datos) { }
}