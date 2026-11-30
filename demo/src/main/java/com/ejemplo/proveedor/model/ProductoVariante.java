package com.ejemplo.proveedor.model;

import java.math.BigDecimal;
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
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Entity
@Table(name = "producto_variante", schema = "public", uniqueConstraints = {
    @UniqueConstraint(name = "uq_producto_variante_sku", columnNames = "sku"),
    @UniqueConstraint(name = "uq_producto_variante_codigo_barras", columnNames = "codigo_barras")})
@Data
public class ProductoVariante {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id_variante", nullable = false)
  private Long idVariante;
  @NotNull @Column(name = "id_producto", nullable = false)
  private Long idProducto;
  @NotBlank @Size(max = 100) @Column(name = "sku", nullable = false, length = 100)
  private String sku;
  @Size(max = 50) @Column(name = "codigo_barras", length = 50)
  private String codigoBarras;
  @Size(max = 250) @Column(name = "descripcion", length = 250)
  private String descripcion;
  @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2)
  @Column(name = "costo", nullable = false, precision = 12, scale = 2)
  private BigDecimal costo = BigDecimal.ZERO;
  @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2)
  @Column(name = "precio", nullable = false, precision = 12, scale = 2)
  private BigDecimal precio = BigDecimal.ZERO;
  @Digits(integer = 9, fraction = 3) @Column(name = "peso", precision = 12, scale = 3)
  private BigDecimal peso;
  @Digits(integer = 9, fraction = 3) @Column(name = "volumen", precision = 12, scale = 3)
  private BigDecimal volumen;
  @NotNull @Column(name = "activo", nullable = false)
  private Boolean activo = true;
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