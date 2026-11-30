package com.ejemplo.proveedor.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "detalle_compras", schema = "public")
@Getter
@Setter
public class DetalleCompra {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id_detalle_compra", nullable = false)
  private Long idDetalleCompra;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "id_compra", nullable = false)
  private Compra compra;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "id_producto", nullable = false)
  private InventarioProducto producto;

  @Column(name = "cantidad", nullable = false)
  private Integer cantidad;

  @Column(name = "costo_unitario", nullable = false, precision = 14, scale = 2)
  private BigDecimal costoUnitario;

  @Column(name = "subtotal", nullable = false, precision = 14, scale = 2)
  private BigDecimal subtotal;

  @Column(name = "fecha_auditoria", nullable = false)
  private LocalDateTime fechaAuditoria;

  @PrePersist
  void alCrear() { fechaAuditoria = LocalDateTime.now(); }
}