package com.ejemplo.proveedor.controller;

import com.ejemplo.proveedor.model.Almacen;
import com.ejemplo.proveedor.service.AlmacenService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/almacenes")
public class AlmacenController {
  private final AlmacenService service;
  public AlmacenController(AlmacenService service) { this.service = service; }
  @GetMapping public List<Almacen> listar() { return service.listar(); }
  @GetMapping("/{id}") public ResponseEntity<Almacen> obtener(@PathVariable Long id) {
    return service.obtener(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }
  @PostMapping public ResponseEntity<Almacen> crear(@Valid @RequestBody Almacen datos) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(datos));
  }
  @PutMapping("/{id}") public ResponseEntity<Almacen> actualizar(@PathVariable Long id, @Valid @RequestBody Almacen datos) {
    return service.actualizar(id, datos).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }
  @DeleteMapping("/{id}") public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    return service.eliminar(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
  }
}