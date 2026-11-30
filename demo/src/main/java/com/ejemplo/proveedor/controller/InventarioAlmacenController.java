package com.ejemplo.proveedor.controller;

import com.ejemplo.proveedor.model.InventarioAlmacen;
import com.ejemplo.proveedor.service.InventarioAlmacenService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventario-almacen")
public class InventarioAlmacenController {
  private final InventarioAlmacenService service;
  public InventarioAlmacenController(InventarioAlmacenService service) { this.service = service; }
  @GetMapping public List<InventarioAlmacen> listar() { return service.listar(); }
  @GetMapping("/{id}") public ResponseEntity<InventarioAlmacen> obtener(@PathVariable Long id) {
    return service.obtener(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }
  @PostMapping public ResponseEntity<InventarioAlmacen> crear(@Valid @RequestBody InventarioAlmacen datos) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(datos));
  }
  @PutMapping("/{id}") public ResponseEntity<InventarioAlmacen> actualizar(@PathVariable Long id,
      @Valid @RequestBody InventarioAlmacen datos) {
    return service.actualizar(id, datos).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }
  @DeleteMapping("/{id}") public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    return service.eliminar(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
  }
}