package com.ejemplo.proveedor.controller;

import com.ejemplo.proveedor.model.Empresa;
import com.ejemplo.proveedor.service.EmpresaService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/empresas")
public class EmpresaController {

  private final EmpresaService service;

  public EmpresaController(EmpresaService service) {
    this.service = service;
  }

  @GetMapping
  public List<Empresa> listar() {
    return service.listar();
  }

  @GetMapping("/{id}")
  public ResponseEntity<Empresa> obtener(@PathVariable UUID id) {
    return service.obtener(id).map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @PostMapping
  public ResponseEntity<Empresa> crear(@Valid @RequestBody Empresa datos) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(datos));
  }

  @PutMapping("/{id}")
  public ResponseEntity<Empresa> actualizar(
      @PathVariable UUID id, @Valid @RequestBody Empresa datos) {
    return service.actualizar(id, datos).map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
    return service.eliminar(id)
        ? ResponseEntity.noContent().build()
        : ResponseEntity.notFound().build();
  }
}
