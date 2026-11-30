package com.ejemplo.proveedor.service;

import com.ejemplo.proveedor.model.Empresa;
import com.ejemplo.proveedor.repository.EmpresaRepository;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EmpresaService {

  private final EmpresaRepository repository;
  private final UuidV7Generator uuidV7Generator;

  public EmpresaService(EmpresaRepository repository, UuidV7Generator uuidV7Generator) {
    this.repository = repository;
    this.uuidV7Generator = uuidV7Generator;
  }

  @Transactional(readOnly = true)
  public java.util.List<Empresa> listar() {
    return repository.findAll();
  }

  @Transactional(readOnly = true)
  public java.util.Optional<Empresa> obtener(UUID id) {
    return repository.findById(id);
  }

  @Transactional
  public Empresa crear(Empresa empresa) {
    prepararRfc(empresa);
    validarRfc(empresa.getRfc(), null);
    empresa.setId(uuidV7Generator.generate());
    return repository.saveAndFlush(empresa);
  }

  @Transactional
  public java.util.Optional<Empresa> actualizar(UUID id, Empresa datos) {
    return repository.findById(id).map(actual -> {
      prepararRfc(datos);
      validarRfc(datos.getRfc(), id);
      actual.setRfc(datos.getRfc());
      actual.setRazonSocial(datos.getRazonSocial());
      actual.setNombreComercial(datos.getNombreComercial());
      actual.setDireccion(datos.getDireccion());
      actual.setTelefono(datos.getTelefono());
      actual.setCorreo(datos.getCorreo());
      actual.setActivo(datos.isActivo());
      return repository.saveAndFlush(actual);
    });
  }

  @Transactional
  public boolean eliminar(UUID id) {
    return repository.findById(id).map(empresa -> {
      repository.delete(empresa);
      return true;
    }).orElse(false);
  }

  private void prepararRfc(Empresa empresa) {
    empresa.setRfc(empresa.getRfc() == null ? null : empresa.getRfc().trim().toUpperCase());
  }

  private void validarRfc(String rfc, UUID id) {
    boolean duplicado = id == null
        ? repository.existsByRfcIgnoreCase(rfc)
        : repository.existsByRfcIgnoreCaseAndIdNot(rfc, id);
    if (duplicado) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "El RFC ya existe");
    }
  }
}
