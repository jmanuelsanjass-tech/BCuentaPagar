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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

@Entity
@Table(
    name = "corte_diario",
    schema = "public",
    uniqueConstraints = @UniqueConstraint(name = "uq_corte_diario_turno", columnNames = "turno_id"))
@Getter
@Setter
public class CorteDiario {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "corte_diario_id", nullable = false, updatable = false)
  private Long corteDiarioId;

  @NotNull
  @Positive
  @Column(name = "turno_id", nullable = false)
  private Long turnoId;

  @NotNull
  @Positive
  @Column(name = "caja_id", nullable = false)
  private Integer cajaId;

  @NotNull
  @Column(name = "fecha_corte", nullable = false)
  private LocalDate fechaCorte;

  @NotNull
  @DecimalMin("0.00")
  @Digits(integer = 10, fraction = 2)
  @Column(name = "fondo_inicial", nullable = false, precision = 12, scale = 2)
  private BigDecimal fondoInicial;

  @NotNull
  @DecimalMin("0.00")
  @Digits(integer = 10, fraction = 2)
  @Column(name = "total_ventas_efectivo", nullable = false, precision = 12, scale = 2)
  private BigDecimal totalVentasEfectivo = BigDecimal.ZERO;

  @NotNull
  @DecimalMin("0.00")
  @Digits(integer = 10, fraction = 2)
  @Column(name = "total_ventas_tarjeta", nullable = false, precision = 12, scale = 2)
  private BigDecimal totalVentasTarjeta = BigDecimal.ZERO;

  @NotNull
  @DecimalMin("0.00")
  @Digits(integer = 10, fraction = 2)
  @Column(name = "total_ventas_transf", nullable = false, precision = 12, scale = 2)
  private BigDecimal totalVentasTransf = BigDecimal.ZERO;

  @NotNull
  @DecimalMin("0.00")
  @Digits(integer = 10, fraction = 2)
  @Column(name = "total_ventas_qr", nullable = false, precision = 12, scale = 2)
  private BigDecimal totalVentasQr = BigDecimal.ZERO;

  @NotNull
  @DecimalMin("0.00")
  @Digits(integer = 10, fraction = 2)
  @Column(name = "total_entradas", nullable = false, precision = 12, scale = 2)
  private BigDecimal totalEntradas = BigDecimal.ZERO;

  @NotNull
  @DecimalMin("0.00")
  @Digits(integer = 10, fraction = 2)
  @Column(name = "total_devoluciones", nullable = false, precision = 12, scale = 2)
  private BigDecimal totalDevoluciones = BigDecimal.ZERO;

  @NotNull
  @DecimalMin("0.00")
  @Digits(integer = 10, fraction = 2)
  @Column(name = "total_gastos", nullable = false, precision = 12, scale = 2)
  private BigDecimal totalGastos = BigDecimal.ZERO;

  @NotNull
  @DecimalMin("0.00")
  @Digits(integer = 10, fraction = 2)
  @Column(name = "total_retiros", nullable = false, precision = 12, scale = 2)
  private BigDecimal totalRetiros = BigDecimal.ZERO;

  @NotNull
  @DecimalMin("0.00")
  @Digits(integer = 10, fraction = 2)
  @Column(name = "efectivo_esperado", nullable = false, precision = 12, scale = 2)
  private BigDecimal efectivoEsperado;

  @NotNull
  @DecimalMin("0.00")
  @Digits(integer = 10, fraction = 2)
  @Column(name = "efectivo_contado", nullable = false, precision = 12, scale = 2)
  private BigDecimal efectivoContado;

  @NotNull
  @Digits(integer = 10, fraction = 2)
  @Column(name = "diferencia", nullable = false, precision = 12, scale = 2)
  private BigDecimal diferencia;

  @NotNull
  @Enumerated(EnumType.STRING)
  @Column(name = "semaforo", nullable = false, length = 8)
  private SemaforoCorte semaforo;

  @Size(max = 200)
  @Column(name = "observaciones", length = 200)
  private String observaciones;

  @NotBlank
  @Size(max = 64)
  @Column(name = "hash_integridad", nullable = false, length = 64)
  private String hashIntegridad;

  @Generated(event = EventType.INSERT)
  @Column(name = "fecha_registro", nullable = false, insertable = false, updatable = false)
  private OffsetDateTime fechaRegistro;
}
