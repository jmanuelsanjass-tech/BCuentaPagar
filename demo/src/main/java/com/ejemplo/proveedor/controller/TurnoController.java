package com.ejemplo.proveedor.controller;

import com.ejemplo.proveedor.model.Turno;
import com.ejemplo.proveedor.service.TurnoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/turnos")
public class TurnoController {
  private final TurnoService service;

  public TurnoController(TurnoService service) {
    this.service = service;
  }

  @GetMapping
  public List<Turno> listarPorCaja(@RequestParam Integer cajaId) {
    return service.listarPorCaja(cajaId);
  }

  @GetMapping("/{id}")
  public ResponseEntity<Turno> obtener(@PathVariable Long id) {
    return service.obtener(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @PostMapping
  public ResponseEntity<Turno> crear(@Valid @RequestBody Turno datos) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(datos));
  }

  @PutMapping("/{id}")
  public ResponseEntity<Turno> actualizar(@PathVariable Long id, @Valid @RequestBody Turno datos) {
    return service.actualizar(id, datos).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    return service.eliminar(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
  }
}
