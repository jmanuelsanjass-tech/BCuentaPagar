package com.ejemplo.proveedor.controller;

import com.ejemplo.proveedor.dto.DetalleCompraRequest;
import com.ejemplo.proveedor.dto.DetalleCompraResponse;
import com.ejemplo.proveedor.service.DetalleCompraService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/detalle-compras")
public class DetalleCompraController {
  private final DetalleCompraService service;

  public DetalleCompraController(DetalleCompraService service) { this.service = service; }

  @GetMapping
  public List<DetalleCompraResponse> listar() { return service.listar(); }

  @GetMapping("/{id}")
  public ResponseEntity<DetalleCompraResponse> obtener(@PathVariable Long id) {
    return service.obtener(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @PostMapping
  public ResponseEntity<DetalleCompraResponse> crear(@Valid @RequestBody DetalleCompraRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
  }

  @PutMapping("/{id}")
  public ResponseEntity<DetalleCompraResponse> actualizar(@PathVariable Long id,
      @Valid @RequestBody DetalleCompraRequest request) {
    return service.actualizar(id, request).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    return service.eliminar(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
  }
}