package com.ejemplo.proveedor.controller;

import com.ejemplo.proveedor.model.ConteoDenominacion;
import com.ejemplo.proveedor.service.ConteoDenominacionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/conteos-denominacion")
public class ConteoDenominacionController {
  private final ConteoDenominacionService service;

  public ConteoDenominacionController(ConteoDenominacionService service) {
    this.service = service;
  }

  @GetMapping
  public List<ConteoDenominacion> listarPorTurno(@RequestParam Long turnoId) {
    return service.listarPorTurno(turnoId);
  }

  @GetMapping("/{id}")
  public ResponseEntity<ConteoDenominacion> obtener(@PathVariable Long id) {
    return service.obtener(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @PostMapping
  public ResponseEntity<ConteoDenominacion> crear(@Valid @RequestBody ConteoDenominacion datos) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(datos));
  }

  @PutMapping("/{id}")
  public ResponseEntity<ConteoDenominacion> actualizar(
      @PathVariable Long id, @Valid @RequestBody ConteoDenominacion datos) {
    return service.actualizar(id, datos).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    return service.eliminar(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
  }
}
