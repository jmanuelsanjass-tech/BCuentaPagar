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
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Entity
@Table(name = "almacenes", schema = "public", uniqueConstraints = @UniqueConstraint(name = "uq_almacen_codigo", columnNames = "codigo"))
@Data
public class Almacen {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id_almacen", nullable = false)
  private Long idAlmacen;
  @NotBlank @Size(max = 20) @Column(name = "codigo", nullable = false, length = 20)
  private String codigo;
  @NotBlank @Size(max = 100) @Column(name = "nombre", nullable = false, length = 100)
  private String nombre;
  @Size(max = 250) @Column(name = "descripcion", length = 250)
  private String descripcion;
  @NotBlank @Pattern(regexp = "ALMACEN|CEDIS|SUCURSAL|TIENDA|TRANSITO|DEVOLUCIONES|PRODUCCION")
  @Size(max = 30) @Column(name = "tipo", nullable = false, length = 30)
  private String tipo = "ALMACEN";
  @Size(max = 250) @Column(name = "direccion", length = 250)
  private String direccion;
  @Size(max = 100) @Column(name = "ciudad", length = 100)
  private String ciudad;
  @Size(max = 100) @Column(name = "estado", length = 100)
  private String estado;
  @Size(max = 10) @Column(name = "codigo_postal", length = 10)
  private String codigoPostal;
  @Size(max = 100) @Column(name = "responsable", length = 100)
  private String responsable;
  @Size(max = 20) @Column(name = "telefono", length = 20)
  private String telefono;
  @Email @Size(max = 150) @Column(name = "email", length = 150)
  private String email;
  @NotNull @Column(name = "permite_ventas", nullable = false)
  private Boolean permiteVentas = true;
  @NotNull @Column(name = "permite_compras", nullable = false)
  private Boolean permiteCompras = true;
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