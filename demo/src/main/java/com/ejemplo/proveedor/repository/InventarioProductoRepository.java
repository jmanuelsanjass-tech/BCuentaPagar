package com.ejemplo.proveedor.repository;

import com.ejemplo.proveedor.model.InventarioProducto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventarioProductoRepository extends JpaRepository<InventarioProducto, Long> {
  boolean existsByCodigoProducto(String codigoProducto);
  boolean existsByCodigoProductoAndIdProductoNot(String codigoProducto, Long idProducto);
  boolean existsByCodigoBarras(String codigoBarras);
  boolean existsByCodigoBarrasAndIdProductoNot(String codigoBarras, Long idProducto);
}