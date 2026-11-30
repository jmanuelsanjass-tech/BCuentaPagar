package com.ejemplo.proveedor.service;

import com.ejemplo.proveedor.model.ProductoVarianteAtributo;
import com.ejemplo.proveedor.repository.AtributoValorRepository;
import com.ejemplo.proveedor.repository.ProductoVarianteAtributoRepository;
import com.ejemplo.proveedor.repository.ProductoVarianteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductoVarianteAtributoService extends CrudService<ProductoVarianteAtributo, ProductoVarianteAtributo.Clave> {
  private final ProductoVarianteRepository varianteRepository;
  private final AtributoValorRepository valorRepository;

  public ProductoVarianteAtributoService(ProductoVarianteAtributoRepository repository,
      ProductoVarianteRepository varianteRepository, AtributoValorRepository valorRepository) {
    super(repository);
    this.varianteRepository = varianteRepository;
    this.valorRepository = valorRepository;
  }

  @Override protected void prepararNuevo(ProductoVarianteAtributo datos) { }
  @Override protected void copiarEditables(ProductoVarianteAtributo datos, ProductoVarianteAtributo actual) { }
  @Override protected void validarReferencias(ProductoVarianteAtributo datos) {
    if (datos.getIdVariante() == null || !varianteRepository.existsById(datos.getIdVariante())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La variante indicada no existe");
    }
    if (datos.getIdValor() == null || !valorRepository.existsById(datos.getIdValor())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El valor de atributo indicado no existe");
    }
  }
}