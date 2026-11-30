package com.ejemplo.proveedor.controller;

import com.ejemplo.proveedor.model.ProductoVariante;
import com.ejemplo.proveedor.service.ProductoVarianteService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/producto-variantes")
public class ProductoVarianteController {
  private final ProductoVarianteService service;
  public ProductoVarianteController(ProductoVarianteService service) { this.service = service; }
  @GetMapping public List<ProductoVariante> listar() { return service.listar(); }
  @GetMapping("/{id}") public ResponseEntity<ProductoVariante> obtener(@PathVariable Long id) {
    return service.obtener(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }
  @PostMapping public ResponseEntity<ProductoVariante> crear(@Valid @RequestBody ProductoVariante datos) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(datos));
  }
  @PutMapping("/{id}") public ResponseEntity<ProductoVariante> actualizar(@PathVariable Long id,
      @Valid @RequestBody ProductoVariante datos) {
    return service.actualizar(id, datos).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }
  @DeleteMapping("/{id}") public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    return service.eliminar(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
  }
}