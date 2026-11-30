package com.ejemplo.proveedor.controller;

import com.ejemplo.proveedor.model.AtributoValor;
import com.ejemplo.proveedor.service.AtributoValorService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/atributo-valores")
public class AtributoValorController {
  private final AtributoValorService service;
  public AtributoValorController(AtributoValorService service) { this.service = service; }
  @GetMapping public List<AtributoValor> listar() { return service.listar(); }
  @GetMapping("/{id}") public ResponseEntity<AtributoValor> obtener(@PathVariable Long id) {
    return service.obtener(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }
  @PostMapping public ResponseEntity<AtributoValor> crear(@Valid @RequestBody AtributoValor datos) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(datos));
  }
  @PutMapping("/{id}") public ResponseEntity<AtributoValor> actualizar(@PathVariable Long id,
      @Valid @RequestBody AtributoValor datos) {
    return service.actualizar(id, datos).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }
  @DeleteMapping("/{id}") public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    return service.eliminar(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
  }
}