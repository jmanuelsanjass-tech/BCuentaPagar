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
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
@Table(
    name = "corte_mensual",
    schema = "public",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uq_corte_mensual_sucursal_periodo",
            columnNames = {"sucursal_id", "anio", "mes"}))
@Getter
@Setter
public class CorteMensual {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "corte_mensual_id", nullable = false, updatable = false)
  private Long corteMensualId;

  @NotNull
  @Positive
  @Column(name = "sucursal_id", nullable = false)
  private Integer sucursalId;

  @NotNull
  @Min(2000)
  @Column(name = "anio", nullable = false)
  private Integer anio;

  @NotNull
  @Min(1)
  @Max(12)
  @Column(name = "mes", nullable = false)
  private Integer mes;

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
  @Digits(integer = 12, fraction = 2)
  @Column(name = "base_fiscal", nullable = false, precision = 14, scale = 2)
  private BigDecimal baseFiscal = BigDecimal.ZERO;

  @NotNull
  @DecimalMin("0.00")
  @Digits(integer = 12, fraction = 2)
  @Column(name = "facturado", nullable = false, precision = 14, scale = 2)
  private BigDecimal facturado = BigDecimal.ZERO;

  @NotNull
  @DecimalMin("0.00")
  @Digits(integer = 12, fraction = 2)
  @Column(name = "cobrado", nullable = false, precision = 14, scale = 2)
  private BigDecimal cobrado = BigDecimal.ZERO;

  @NotBlank
  @Size(max = 64)
  @Column(name = "hash_integridad", nullable = false, length = 64)
  private String hashIntegridad;

  @Generated(event = EventType.INSERT)
  @Column(name = "fecha_registro", nullable = false, insertable = false, updatable = false)
  private OffsetDateTime fechaRegistro;
}
