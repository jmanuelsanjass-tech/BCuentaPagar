package com.ejemplo.proveedor.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
    name = "conteo_denominacion",
    schema = "public",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uq_conteo_turno_denominacion_tipo",
            columnNames = {"turno_id", "denominacion", "tipo"}))
@Getter
@Setter
public class ConteoDenominacion {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "conteo_id", nullable = false, updatable = false)
  private Long conteoId;

  @NotNull
  @Positive
  @Column(name = "turno_id", nullable = false)
  private Long turnoId;

  @NotNull
  @DecimalMin("0.01")
  @Digits(integer = 8, fraction = 2)
  @Column(name = "denominacion", nullable = false, precision = 10, scale = 2)
  private BigDecimal denominacion;

  @NotNull
  @Enumerated(EnumType.STRING)
  @Column(name = "tipo", nullable = false, length = 6)
  private TipoDenominacion tipo;

  @NotNull
  @PositiveOrZero
  @Column(name = "piezas", nullable = false)
  private Integer piezas;

  @Column(name = "subtotal", nullable = false, precision = 12, scale = 2)
  private BigDecimal subtotal;
}
