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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

@Entity
@Table(name = "inventarios", schema = "public")
@Data
public class InventarioProducto {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id_producto", nullable = false)
  private Long idProducto;
  @NotBlank @Size(max = 50)
  @Column(name = "codigo_producto", nullable = false, unique = true, length = 50)
  private String codigoProducto;
  @NotBlank @Size(max = 20)
  @Column(name = "codigo_barras", nullable = false, unique = true, length = 20)
  private String codigoBarras;
  @NotBlank @Size(max = 150)
  @Column(name = "nombre", nullable = false, length = 150)
  private String nombre;
  @Column(name = "descripcion", columnDefinition = "text")
  private String descripcion;
  @Digits(integer = 9, fraction = 3)
  @Column(name = "peso", precision = 12, scale = 3)
  private BigDecimal peso;
  @NotNull @DecimalMin(value = "0.00", inclusive = false) @Digits(integer = 10, fraction = 2)
  @Column(name = "precio", nullable = false, precision = 12, scale = 2)
  private BigDecimal precio;
  @NotNull @Min(0) @Column(name = "stock", nullable = false)
  private Integer stock = 0;
  @NotNull @Min(0) @Column(name = "stock_min", nullable = false)
  private Integer stockMin = 0;
  @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2)
  @Column(name = "costo_unitario", nullable = false, precision = 12, scale = 2)
  private BigDecimal costoUnitario = BigDecimal.ZERO;
  @NotBlank @Size(max = 20) @Column(name = "unidad_medida", nullable = false, length = 20)
  private String unidadMedida = "PIEZA";
  @Column(name = "id_proveedor")
  private Long idProveedor;
  @Column(name = "id_producto_variant")
  private Long idProductoVariant;
  @Pattern(regexp = "activo|inactivo") @Size(max = 20) @Column(name = "estado", length = 20)
  private String estado = "activo";
  @NotNull @Column(name = "activo", nullable = false)
  private Boolean activo = true;
  @Generated(event = EventType.INSERT)
  @Column(name = "fecha_registro", insertable = false, updatable = false,
      columnDefinition = "timestamp default current_timestamp")
  private LocalDateTime fechaRegistro;
  @Column(name = "creado_en", nullable = false, updatable = false)
  private LocalDateTime creadoEn;
  @Column(name = "actualizado_en", nullable = false)
  private LocalDateTime actualizadoEn;
  @Generated(event = EventType.INSERT)
  @Column(name = "fecha_auditoria", insertable = false, updatable = false,
      columnDefinition = "timestamp default current_timestamp")
  private LocalDateTime fechaAuditoria;
  @Size(max = 50) @Column(name = "usuario_auditoria", length = 50)
  private String usuarioAuditoria;
  @Column(name = "qr_code", columnDefinition = "bytea")
  private byte[] qrCode;

  @PrePersist
  void alCrear() {
    LocalDateTime ahora = LocalDateTime.now();
    if (creadoEn == null) creadoEn = ahora;
    actualizadoEn = ahora;
    if (stock == null) stock = 0;
    if (stockMin == null) stockMin = 0;
    if (costoUnitario == null) costoUnitario = BigDecimal.ZERO;
    if (unidadMedida == null) unidadMedida = "PIEZA";
    if (estado == null) estado = "activo";
    if (activo == null) activo = true;
  }
  @PreUpdate
  void alActualizar() { actualizadoEn = LocalDateTime.now(); }
}