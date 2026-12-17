package com.ejemplo.proveedor.controller;

import com.ejemplo.proveedor.model.Caja;
import com.ejemplo.proveedor.service.CajaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cajas")
public class CajaController {
  private final CajaService service;

  public CajaController(CajaService service) {
    this.service = service;
  }

  @GetMapping
  public List<Caja> listar() {
    return service.listar();
  }

  @GetMapping("/{id}")
  public ResponseEntity<Caja> obtener(@PathVariable Integer id) {
    return service.obtener(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @PostMapping
  public ResponseEntity<Caja> crear(@Valid @RequestBody Caja datos) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(datos));
  }

  @PutMapping("/{id}")
  public ResponseEntity<Caja> actualizar(@PathVariable Integer id, @Valid @RequestBody Caja datos) {
    return service.actualizar(id, datos).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
    return service.eliminar(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
  }
}
