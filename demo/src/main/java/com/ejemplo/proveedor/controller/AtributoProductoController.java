package com.ejemplo.proveedor.controller;

import com.ejemplo.proveedor.model.AtributoProducto;
import com.ejemplo.proveedor.service.AtributoProductoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/atributos-producto")
public class AtributoProductoController {
  private final AtributoProductoService service;
  public AtributoProductoController(AtributoProductoService service) { this.service = service; }
  @GetMapping public List<AtributoProducto> listar() { return service.listar(); }
  @GetMapping("/{id}") public ResponseEntity<AtributoProducto> obtener(@PathVariable Long id) {
    return service.obtener(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }
  @PostMapping public ResponseEntity<AtributoProducto> crear(@Valid @RequestBody AtributoProducto datos) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(datos));
  }
  @PutMapping("/{id}") public ResponseEntity<AtributoProducto> actualizar(@PathVariable Long id,
      @Valid @RequestBody AtributoProducto datos) {
    return service.actualizar(id, datos).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }
  @DeleteMapping("/{id}") public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    return service.eliminar(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
  }
}