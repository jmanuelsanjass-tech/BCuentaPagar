package com.ejemplo.proveedor.controller;

import com.ejemplo.proveedor.model.MovimientoCaja;
import com.ejemplo.proveedor.service.MovimientoCajaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/movimientos-caja")
public class MovimientoCajaController {
  private final MovimientoCajaService service;

  public MovimientoCajaController(MovimientoCajaService service) {
    this.service = service;
  }

  @GetMapping
  public List<MovimientoCaja> listarPorTurno(@RequestParam Long turnoId) {
    return service.listarPorTurno(turnoId);
  }

  @GetMapping("/{id}")
  public ResponseEntity<MovimientoCaja> obtener(@PathVariable Long id) {
    return service.obtener(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @PostMapping
  public ResponseEntity<MovimientoCaja> crear(@Valid @RequestBody MovimientoCaja datos) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(datos));
  }

  @PutMapping("/{id}")
  public ResponseEntity<MovimientoCaja> actualizar(
      @PathVariable Long id, @Valid @RequestBody MovimientoCaja datos) {
    return service.actualizar(id, datos).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    return service.eliminar(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
  }
}
