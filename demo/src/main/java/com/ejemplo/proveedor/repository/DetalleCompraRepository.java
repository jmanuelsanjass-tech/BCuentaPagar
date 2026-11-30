package com.ejemplo.proveedor.repository;

import com.ejemplo.proveedor.model.DetalleCompra;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetalleCompraRepository extends JpaRepository<DetalleCompra, Long> {
  List<DetalleCompra> findAllByCompra_IdCompraOrderByIdDetalleCompra(Long idCompra);
}