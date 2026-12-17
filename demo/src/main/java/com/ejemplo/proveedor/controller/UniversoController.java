package com.ejemplo.proveedor.controller;

import com.ejemplo.proveedor.dto.UniversoActualizarRequest;
import com.ejemplo.proveedor.model.Universo;
import com.ejemplo.proveedor.service.UniversoService;
import jakarta.validation.Valid;
import java.util.List;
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
@RequestMapping("/api/universo")
public class UniversoController {
  private final UniversoService service;

  public UniversoController(UniversoService service) {
    this.service = service;
  }

  @GetMapping
  public List<Universo> listar() {
    return service.listar();
  }

  @GetMapping("/{id}")
  public ResponseEntity<Universo> obtener(@PathVariable Long id) {
    return service.obtener(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @PostMapping
  public ResponseEntity<Universo> crear(@Valid @RequestBody Universo datos) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(datos));
  }

  @PutMapping("/{id}")
  public ResponseEntity<Universo> actualizar(
      @PathVariable Long id, @Valid @RequestBody Universo datos) {
    return service.actualizar(id, datos).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @PutMapping("/actualizar-por-numeros")
  public ResponseEntity<Universo> actualizarPorNumeros(
      @Valid @RequestBody UniversoActualizarRequest request) {
    return service
        .actualizarPorNumeros(request)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    return service.eliminar(id)
        ? ResponseEntity.noContent().build()
        : ResponseEntity.notFound().build();
  }
}
