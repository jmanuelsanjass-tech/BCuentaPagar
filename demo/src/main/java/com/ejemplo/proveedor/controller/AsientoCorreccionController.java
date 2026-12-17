package com.ejemplo.proveedor.controller;

import com.ejemplo.proveedor.model.AsientoCorreccion;
import com.ejemplo.proveedor.model.TipoCorte;
import com.ejemplo.proveedor.service.AsientoCorreccionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/asientos-correccion")
public class AsientoCorreccionController {
  private final AsientoCorreccionService service;

  public AsientoCorreccionController(AsientoCorreccionService service) {
    this.service = service;
  }

  @GetMapping
  public List<AsientoCorreccion> listarPorCorte(
      @RequestParam TipoCorte tipoCorte, @RequestParam Long corteId) {
    return service.listarPorCorte(tipoCorte, corteId);
  }

  @GetMapping("/{id}")
  public ResponseEntity<AsientoCorreccion> obtener(@PathVariable Long id) {
    return service.obtener(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @PostMapping
  public ResponseEntity<AsientoCorreccion> crear(@Valid @RequestBody AsientoCorreccion datos) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(datos));
  }

  @PutMapping("/{id}")
  public ResponseEntity<AsientoCorreccion> actualizar(
      @PathVariable Long id, @Valid @RequestBody AsientoCorreccion datos) {
    return service.actualizar(id, datos).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    return service.eliminar(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
  }
}
