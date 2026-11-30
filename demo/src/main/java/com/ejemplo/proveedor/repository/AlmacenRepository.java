package com.ejemplo.proveedor.repository;

import com.ejemplo.proveedor.model.Almacen;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlmacenRepository extends JpaRepository<Almacen, Long> {
  boolean existsByCodigo(String codigo);
}