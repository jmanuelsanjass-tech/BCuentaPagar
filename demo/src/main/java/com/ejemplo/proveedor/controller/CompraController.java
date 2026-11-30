package com.ejemplo.proveedor.controller;

import com.ejemplo.proveedor.dto.CompraRequest;
import com.ejemplo.proveedor.dto.CompraResponse;
import com.ejemplo.proveedor.dto.DetalleCompraResponse;
import com.ejemplo.proveedor.service.CompraService;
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
@RequestMapping("/api/compras")
public class CompraController {
  private final CompraService service;
  private final DetalleCompraService detalleService;

  public CompraController(CompraService service, DetalleCompraService detalleService) {
    this.service = service;
    this.detalleService = detalleService;
  }

  @GetMapping
  public List<CompraResponse> listar() { return service.listar(); }

  @GetMapping("/{id}")
  public ResponseEntity<CompraResponse> obtener(@PathVariable Long id) {
    return service.obtener(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @GetMapping("/{id}/detalles")
  public List<DetalleCompraResponse> listarDetalles(@PathVariable Long id) {
    return detalleService.listarPorCompra(id);
  }

  @PostMapping
  public ResponseEntity<CompraResponse> crear(@Valid @RequestBody CompraRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
  }

  @PutMapping("/{id}")
  public ResponseEntity<CompraResponse> actualizar(@PathVariable Long id,
      @Valid @RequestBody CompraRequest request) {
    return service.actualizar(id, request).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    return service.eliminar(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
  }
}