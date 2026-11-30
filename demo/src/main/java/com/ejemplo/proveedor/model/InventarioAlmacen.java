package com.ejemplo.proveedor.model;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Entity
@Table(name = "inventario_almacen", schema = "public",
    uniqueConstraints = @UniqueConstraint(name = "uq_inventario", columnNames = {"id_almacen", "id_variante"}))
@Data
public class InventarioAlmacen {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id_inventario", nullable = false)
  private Long idInventario;

  @NotNull @Column(name = "id_almacen", nullable = false)
  private Long idAlmacen;
  @NotNull @Column(name = "id_variante", nullable = false)
  private Long idVariante;

  @NotNull @Min(0) @Column(name = "stock_actual", nullable = false)
  private Integer stockActual = 0;
  @NotNull @Min(0) @Column(name = "stock_minimo", nullable = false)
  private Integer stockMinimo = 0;
  @NotNull @Min(0) @Column(name = "stock_maximo", nullable = false)
  private Integer stockMaximo = 0;
  @NotNull @Min(0) @Column(name = "stock_reservado", nullable = false)
  private Integer stockReservado = 0;
  @NotNull @Min(0) @Column(name = "stock_transito", nullable = false)
  private Integer stockTransito = 0;

  @Size(max = 100) @Column(name = "ubicacion", length = 100)
  private String ubicacion;
  @Column(name = "creado_en", nullable = false, updatable = false)
  private LocalDateTime creadoEn;
  @Column(name = "actualizado_en", nullable = false)
  private LocalDateTime actualizadoEn;

  @PrePersist
  void alCrear() {
    LocalDateTime ahora = LocalDateTime.now();
    if (creadoEn == null) creadoEn = ahora;
    actualizadoEn = ahora;
  }

  @PreUpdate
  void alActualizar() { actualizadoEn = LocalDateTime.now(); }
}
