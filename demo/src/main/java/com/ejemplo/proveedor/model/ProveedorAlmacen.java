package com.ejemplo.proveedor.model;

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
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "proveedor_almacen", schema = "public",
    uniqueConstraints = @UniqueConstraint(name = "uq_proveedor_almacen",
        columnNames = {"id_proveedor", "id_almacen"}))
@Getter
@Setter
public class ProveedorAlmacen {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id_proveedor_almacen", nullable = false)
  private Long idProveedorAlmacen;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "id_proveedor", nullable = false)
  private Proveedor proveedor;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "id_almacen", nullable = false)
  private Almacen almacen;

  @NotNull
  @Column(name = "proveedor_preferente", nullable = false)
  private Boolean proveedorPreferente = false;

  @Min(0)
  @Column(name = "plazo_entrega_dias")
  private Integer plazoEntregaDias;

  @Size(max = 250)
  @Column(name = "observaciones", length = 250)
  private String observaciones;

  @NotNull
  @Column(name = "activo", nullable = false)
  private Boolean activo = true;

  @Column(name = "creado_en", nullable = false, updatable = false)
  private LocalDateTime creadoEn;

  @PrePersist
  void alCrear() {
    if (creadoEn == null) creadoEn = LocalDateTime.now();
    if (proveedorPreferente == null) proveedorPreferente = false;
    if (activo == null) activo = true;
  }
}