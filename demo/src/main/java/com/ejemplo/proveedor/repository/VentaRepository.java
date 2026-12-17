package com.ejemplo.proveedor.repository;

import com.ejemplo.proveedor.dto.VentaReporteResponse;
import com.ejemplo.proveedor.model.Venta;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VentaRepository extends JpaRepository<Venta, Long> {

  @Override
  @EntityGraph(attributePaths = {"detalles", "detalles.producto"})
  List<Venta> findAll();

  @EntityGraph(attributePaths = {"detalles", "detalles.producto"})
  Optional<Venta> findWithDetailsByIdVenta(Long idVenta);

  @Query("""
      select new com.ejemplo.proveedor.dto.VentaReporteResponse(
        venta.idVenta,
        venta.fechaVenta,
        cliente.idCliente,
        cliente.nombre,
        proveedor.idProveedor,
        proveedor.nombre,
        producto.idProducto,
        producto.nombre,
        producto.codigoBarras,
        detalle.cantidad,
        detalle.precioUnitario,
        detalle.subtotal,
        detalle.descuento,
        detalle.iva,
        detalle.total,
        venta.estado
      )
      from Venta venta
      join venta.cliente cliente
      join venta.detalles detalle
      join detalle.producto producto
      left join producto.proveedor proveedor
      where venta.fechaVenta >= :fechaInicio
        and venta.fechaVenta < :fechaFinExclusiva
        and coalesce(:clienteId, cliente.idCliente) = cliente.idCliente
        and coalesce(:proveedorId, proveedor.idProveedor, -1) =
            coalesce(proveedor.idProveedor, -1)
      order by venta.fechaVenta desc, venta.idVenta desc, detalle.detalleId
      """)
  List<VentaReporteResponse> generarReporte(
      @Param("fechaInicio") LocalDateTime fechaInicio,
      @Param("fechaFinExclusiva") LocalDateTime fechaFinExclusiva,
      @Param("clienteId") Long clienteId,
      @Param("proveedorId") Long proveedorId);
}
