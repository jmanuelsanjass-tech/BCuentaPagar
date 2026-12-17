package com.ejemplo.proveedor.controller;

import com.ejemplo.proveedor.model.CorteDiario;
import com.ejemplo.proveedor.service.CorteDiarioService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cortes-diarios")
public class CorteDiarioController {
  private final CorteDiarioService service;

  public CorteDiarioController(CorteDiarioService service) {
    this.service = service;
  }

  @GetMapping
  public List<CorteDiario> listarPorCaja(@RequestParam Integer cajaId) {
    return service.listarPorCaja(cajaId);
  }

  @GetMapping("/{id}")
  public ResponseEntity<CorteDiario> obtener(@PathVariable Long id) {
    return service.obtener(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @PostMapping
  public ResponseEntity<CorteDiario> crear(@Valid @RequestBody CorteDiario datos) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(datos));
  }

  @PutMapping("/{id}")
  public ResponseEntity<CorteDiario> actualizar(
      @PathVariable Long id, @Valid @RequestBody CorteDiario datos) {
    return service.actualizar(id, datos).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    return service.eliminar(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
  }
}
