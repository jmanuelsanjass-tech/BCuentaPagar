package com.ejemplo.proveedor.controller;

import com.ejemplo.proveedor.model.CorteSemanal;
import com.ejemplo.proveedor.service.CorteSemanalService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cortes-semanales")
public class CorteSemanalController {
  private final CorteSemanalService service;

  public CorteSemanalController(CorteSemanalService service) {
    this.service = service;
  }

  @GetMapping
  public List<CorteSemanal> listarPorSucursal(@RequestParam Integer sucursalId) {
    return service.listarPorSucursal(sucursalId);
  }

  @GetMapping("/{id}")
  public ResponseEntity<CorteSemanal> obtener(@PathVariable Long id) {
    return service.obtener(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @PostMapping
  public ResponseEntity<CorteSemanal> crear(@Valid @RequestBody CorteSemanal datos) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(datos));
  }

  @PutMapping("/{id}")
  public ResponseEntity<CorteSemanal> actualizar(
      @PathVariable Long id, @Valid @RequestBody CorteSemanal datos) {
    return service.actualizar(id, datos).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    return service.eliminar(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
  }
}
