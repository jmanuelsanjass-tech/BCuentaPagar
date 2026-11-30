package com.ejemplo.proveedor.repository;

import com.ejemplo.proveedor.model.ProductoVarianteAtributo;
import com.ejemplo.proveedor.model.ProductoVarianteAtributo.Clave;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoVarianteAtributoRepository extends JpaRepository<ProductoVarianteAtributo, Clave> {
}