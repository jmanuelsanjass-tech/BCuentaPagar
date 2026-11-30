package com.ejemplo.proveedor.repository;

import com.ejemplo.proveedor.model.ProveedorAlmacen;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProveedorAlmacenRepository extends JpaRepository<ProveedorAlmacen, Long> {
  List<ProveedorAlmacen> findAllByProveedor_IdProveedorOrderByIdProveedorAlmacen(Long idProveedor);
  List<ProveedorAlmacen> findAllByAlmacen_IdAlmacenOrderByIdProveedorAlmacen(Long idAlmacen);
  List<ProveedorAlmacen> findAllByProveedor_IdProveedorAndAlmacen_IdAlmacenOrderByIdProveedorAlmacen(
      Long idProveedor, Long idAlmacen);
  boolean existsByProveedor_IdProveedorAndAlmacen_IdAlmacen(Long idProveedor, Long idAlmacen);
  boolean existsByProveedor_IdProveedorAndAlmacen_IdAlmacenAndIdProveedorAlmacenNot(
      Long idProveedor, Long idAlmacen, Long idProveedorAlmacen);
}