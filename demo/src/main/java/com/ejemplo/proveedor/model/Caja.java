package com.ejemplo.proveedor.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

@Entity
@Table(name = "caja", schema = "public")
@Getter
@Setter
public class Caja {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "caja_id", nullable = false, updatable = false)
  private Integer cajaId;

  @NotNull
  @Positive
  @Column(name = "sucursal_id", nullable = false)
  private Integer sucursalId;

  @NotBlank
  @Size(max = 30)
  @Column(name = "nombre_caja", nullable = false, length = 30)
  private String nombreCaja;

  @NotNull
  @DecimalMin("0.00")
  @Digits(integer = 10, fraction = 2)
  @Column(name = "fondo_fijo", nullable = false, precision = 12, scale = 2)
  private BigDecimal fondoFijo = BigDecimal.ZERO;

  @NotNull
  @DecimalMin("0.00")
  @Digits(integer = 10, fraction = 2)
  @Column(name = "limite_efectivo", nullable = false, precision = 12, scale = 2)
  private BigDecimal limiteEfectivo = BigDecimal.ZERO;

  @NotNull
  @Column(name = "activa", nullable = false)
  private Boolean activa = true;

  @Generated(event = EventType.INSERT)
  @Column(name = "creado_en", nullable = false, insertable = false, updatable = false)
  private OffsetDateTime creadoEn;
}
