package com.ejemplo.proveedor.controller;

import com.ejemplo.proveedor.model.ProductoVarianteAtributo;
import com.ejemplo.proveedor.model.ProductoVarianteAtributo.Clave;
import com.ejemplo.proveedor.service.ProductoVarianteAtributoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/producto-variante-atributos")
public class ProductoVarianteAtributoController {
  private final ProductoVarianteAtributoService service;
  public ProductoVarianteAtributoController(ProductoVarianteAtributoService service) { this.service = service; }
  @GetMapping public List<ProductoVarianteAtributo> listar() { return service.listar(); }
  @GetMapping("/{idVariante}/{idValor}")
  public ResponseEntity<ProductoVarianteAtributo> obtener(@PathVariable Long idVariante, @PathVariable Long idValor) {
    return service.obtener(new Clave(idVariante, idValor)).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }
  @PostMapping public ResponseEntity<ProductoVarianteAtributo> crear(@Valid @RequestBody ProductoVarianteAtributo datos) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(datos));
  }
  @PutMapping("/{idVariante}/{idValor}")
  public ResponseEntity<ProductoVarianteAtributo> actualizar(@PathVariable Long idVariante, @PathVariable Long idValor,
      @Valid @RequestBody ProductoVarianteAtributo datos) {
    return service.actualizar(new Clave(idVariante, idValor), datos)
        .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }
  @DeleteMapping("/{idVariante}/{idValor}")
  public ResponseEntity<Void> eliminar(@PathVariable Long idVariante, @PathVariable Long idValor) {
    return service.eliminar(new Clave(idVariante, idValor))
        ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
  }
}