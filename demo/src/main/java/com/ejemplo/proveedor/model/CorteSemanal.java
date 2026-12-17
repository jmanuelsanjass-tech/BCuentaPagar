package com.ejemplo.proveedor.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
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
    name = "corte_semanal",
    schema = "public",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uq_corte_semanal_periodo",
            columnNames = {"sucursal_id", "caja_id", "fecha_inicio", "fecha_fin"}))
@Getter
@Setter
public class CorteSemanal {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "corte_semanal_id", nullable = false, updatable = false)
  private Long corteSemanalId;

  @NotNull
  @Positive
  @Column(name = "sucursal_id", nullable = false)
  private Integer sucursalId;

  @NotNull
  @PositiveOrZero
  @Column(name = "caja_id", nullable = false)
  private Integer cajaId = 0;

  @NotNull
  @Column(name = "fecha_inicio", nullable = false)
  private LocalDate fechaInicio;

  @NotNull
  @Column(name = "fecha_fin", nullable = false)
  private LocalDate fechaFin;

  @NotNull
  @DecimalMin("0.00")
  @Digits(integer = 12, fraction = 2)
  @Column(name = "total_ventas", nullable = false, precision = 14, scale = 2)
  private BigDecimal totalVentas = BigDecimal.ZERO;

  @NotNull
  @Digits(integer = 10, fraction = 2)
  @Column(name = "total_diferencia", nullable = false, precision = 12, scale = 2)
  private BigDecimal totalDiferencia = BigDecimal.ZERO;

  @NotNull
  @DecimalMin("0.00")
  @Digits(integer = 10, fraction = 2)
  @Column(name = "total_gastos", nullable = false, precision = 12, scale = 2)
  private BigDecimal totalGastos = BigDecimal.ZERO;

  @NotNull
  @DecimalMin("0.00")
  @Digits(integer = 10, fraction = 2)
  @Column(name = "efectivo_retirado", nullable = false, precision = 12, scale = 2)
  private BigDecimal efectivoRetirado = BigDecimal.ZERO;

  @NotNull
  @DecimalMin("0.00")
  @Digits(integer = 10, fraction = 2)
  @Column(name = "efectivo_depositado", nullable = false, precision = 12, scale = 2)
  private BigDecimal efectivoDepositado = BigDecimal.ZERO;

  @NotNull
  @DecimalMin("0.00")
  @Digits(integer = 10, fraction = 2)
  @Column(name = "efectivo_transito", nullable = false, precision = 12, scale = 2)
  private BigDecimal efectivoTransito = BigDecimal.ZERO;

  @NotNull
  @Min(0)
  @Column(name = "dias_con_diferencia", nullable = false)
  private Integer diasConDiferencia = 0;

  @NotBlank
  @Size(max = 64)
  @Column(name = "hash_integridad", nullable = false, length = 64)
  private String hashIntegridad;

  @Generated(event = EventType.INSERT)
  @Column(name = "fecha_registro", nullable = false, insertable = false, updatable = false)
  private OffsetDateTime fechaRegistro;
}
