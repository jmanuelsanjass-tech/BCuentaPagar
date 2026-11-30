package com.ejemplo.proveedor.controller;

import com.ejemplo.proveedor.dto.ProveedorAlmacenRequest;
import com.ejemplo.proveedor.dto.ProveedorAlmacenResponse;
import com.ejemplo.proveedor.service.ProveedorAlmacenService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/proveedor-almacen")
public class ProveedorAlmacenController {
  private final ProveedorAlmacenService service;

  public ProveedorAlmacenController(ProveedorAlmacenService service) { this.service = service; }

  @GetMapping
  public List<ProveedorAlmacenResponse> listar(
      @RequestParam(required = false) Long idProveedor,
      @RequestParam(required = false) Long idAlmacen) {
    if (idProveedor != null && idAlmacen != null) {
      return service.listarPorProveedorYAlmacen(idProveedor, idAlmacen);
    }
    if (idProveedor != null) return service.listarPorProveedor(idProveedor);
    if (idAlmacen != null) return service.listarPorAlmacen(idAlmacen);
    return service.listar();
  }

  @GetMapping("/{id}")
  public ResponseEntity<ProveedorAlmacenResponse> obtener(@PathVariable Long id) {
    return service.obtener(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @PostMapping
  public ResponseEntity<ProveedorAlmacenResponse> crear(@Valid @RequestBody ProveedorAlmacenRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
  }

  @PutMapping("/{id}")
  public ResponseEntity<ProveedorAlmacenResponse> actualizar(@PathVariable Long id,
      @Valid @RequestBody ProveedorAlmacenRequest request) {
    return service.actualizar(id, request).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    return service.eliminar(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
  }
}