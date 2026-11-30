package com.ejemplo.proveedor.controller;

import com.ejemplo.proveedor.model.InventarioProducto;
import com.ejemplo.proveedor.service.InventarioProductoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventarios")
public class InventarioProductoController {
  private final InventarioProductoService service;
  public InventarioProductoController(InventarioProductoService service) { this.service = service; }
  @GetMapping public List<InventarioProducto> listar() { return service.listar(); }
  @GetMapping("/{id}") public ResponseEntity<InventarioProducto> obtener(@PathVariable Long id) {
    return service.obtener(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }
  @PostMapping public ResponseEntity<InventarioProducto> crear(@Valid @RequestBody InventarioProducto datos) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(datos));
  }
  @PutMapping("/{id}") public ResponseEntity<InventarioProducto> actualizar(@PathVariable Long id,
      @Valid @RequestBody InventarioProducto datos) {
    return service.actualizar(id, datos).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }
  @DeleteMapping("/{id}") public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    return service.eliminar(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
  }
}