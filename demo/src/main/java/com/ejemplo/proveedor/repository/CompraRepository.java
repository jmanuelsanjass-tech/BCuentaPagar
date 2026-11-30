package com.ejemplo.proveedor.repository;

import com.ejemplo.proveedor.model.Compra;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompraRepository extends JpaRepository<Compra, Long> {
  boolean existsByFolioCompra(String folioCompra);
  boolean existsByFolioCompraAndIdCompraNot(String folioCompra, Long idCompra);
}