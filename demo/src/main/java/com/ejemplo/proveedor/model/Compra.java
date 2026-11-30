package com.ejemplo.proveedor.model;

import java.math.BigDecimal;
import java.time.LocalDate;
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
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "compras", schema = "public",
    uniqueConstraints = @UniqueConstraint(name = "compras_folio_compra_key", columnNames = "folio_compra"))
@Getter
@Setter
public class Compra {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id_compra", nullable = false)
  private Long idCompra;

  @Column(name = "folio_compra", nullable = false, length = 30)
  private String folioCompra;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "id_proveedor", nullable = false)
  private Proveedor proveedor;

  @Column(name = "fecha_compra", nullable = false)
  private LocalDate fechaCompra;

  @Column(name = "subtotal", nullable = false, precision = 14, scale = 2)
  private BigDecimal subtotal = BigDecimal.ZERO;

  @Column(name = "iva", nullable = false, precision = 14, scale = 2)
  private BigDecimal iva = BigDecimal.ZERO;

  @Column(name = "total", nullable = false, precision = 14, scale = 2)
  private BigDecimal total = BigDecimal.ZERO;

  @Column(name = "metodo_pago", length = 30)
  private String metodoPago = "CREDITO";

  @Column(name = "estatus", nullable = false, length = 20)
  private String estatus = "PENDIENTE";

  @Column(name = "observaciones", columnDefinition = "text")
  private String observaciones;

  @Column(name = "fecha_auditoria", nullable = false)
  private LocalDateTime fechaAuditoria;

  @Column(name = "usuario_auditoria", length = 50)
  private String usuarioAuditoria;

  @PrePersist
  void alCrear() {
    if (fechaCompra == null) fechaCompra = LocalDate.now();
    if (subtotal == null) subtotal = BigDecimal.ZERO;
    if (iva == null) iva = BigDecimal.ZERO;
    if (total == null) total = subtotal.add(iva);
    if (metodoPago == null) metodoPago = "CREDITO";
    if (estatus == null) estatus = "PENDIENTE";
    fechaAuditoria = LocalDateTime.now();
  }

  @PreUpdate
  void alActualizar() { fechaAuditoria = LocalDateTime.now(); }
}