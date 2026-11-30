package com.ejemplo.proveedor.repository;

import com.ejemplo.proveedor.model.InventarioAlmacen;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventarioAlmacenRepository extends JpaRepository<InventarioAlmacen, Long> {
}