package com.ejemplo.proveedor.model;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Entity
@Table(name = "atributos_producto", schema = "public", uniqueConstraints = @UniqueConstraint(name = "uq_atributo_nombre", columnNames = "nombre"))
@Data
public class AtributoProducto {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id_atributo", nullable = false)
  private Long idAtributo;
  @NotBlank @Size(max = 50) @Column(name = "nombre", nullable = false, length = 50)
  private String nombre;
  @Size(max = 200) @Column(name = "descripcion", length = 200)
  private String descripcion;
  @NotNull @Column(name = "activo", nullable = false)
  private Boolean activo = true;
  @Column(name = "creado_en", nullable = false, updatable = false)
  private LocalDateTime creadoEn;

  @PrePersist
  void alCrear() { if (creadoEn == null) creadoEn = LocalDateTime.now(); }
}