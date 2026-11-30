package com.ejemplo.proveedor.repository;

import com.ejemplo.proveedor.model.ProductoVariante;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoVarianteRepository extends JpaRepository<ProductoVariante, Long> {
  boolean existsBySku(String sku);
}