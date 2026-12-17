package com.ejemplo.proveedor.controller;

import com.ejemplo.proveedor.model.CorteMensual;
import com.ejemplo.proveedor.service.CorteMensualService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cortes-mensuales")
public class CorteMensualController {
  private final CorteMensualService service;

  public CorteMensualController(CorteMensualService service) {
    this.service = service;
  }

  @GetMapping
  public List<CorteMensual> listarPorSucursal(@RequestParam Integer sucursalId) {
    return service.listarPorSucursal(sucursalId);
  }

  @GetMapping("/{id}")
  public ResponseEntity<CorteMensual> obtener(@PathVariable Long id) {
    return service.obtener(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @PostMapping
  public ResponseEntity<CorteMensual> crear(@Valid @RequestBody CorteMensual datos) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(datos));
  }

  @PutMapping("/{id}")
  public ResponseEntity<CorteMensual> actualizar(
      @PathVariable Long id, @Valid @RequestBody CorteMensual datos) {
    return service.actualizar(id, datos).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    return service.eliminar(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
  }
}
