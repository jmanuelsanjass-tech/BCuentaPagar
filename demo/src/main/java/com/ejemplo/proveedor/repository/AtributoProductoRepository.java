package com.ejemplo.proveedor.repository;

import com.ejemplo.proveedor.model.AtributoProducto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AtributoProductoRepository extends JpaRepository<AtributoProducto, Long> {
}