package com.ejemplo.proveedor.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

@Entity
@Table(name = "movimiento_caja", schema = "public")
@Getter
@Setter
public class MovimientoCaja {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "movimiento_id", nullable = false, updatable = false)
  private Long movimientoId;

  @NotNull
  @Positive
  @Column(name = "turno_id", nullable = false)
  private Long turnoId;

  @NotNull
  @Positive
  @Column(name = "caja_id", nullable = false)
  private Integer cajaId;

  @NotNull
  @Enumerated(EnumType.STRING)
  @Column(name = "tipo_movimiento", nullable = false, length = 20)
  private TipoMovimientoCaja tipoMovimiento;

  @NotNull
  @DecimalMin("0.01")
  @Digits(integer = 10, fraction = 2)
  @Column(name = "monto", nullable = false, precision = 12, scale = 2)
  private BigDecimal monto;

  @NotBlank
  @Pattern(regexp = "\\+|-")
  @Column(name = "signo", nullable = false, length = 1)
  private String signo;

  @Size(max = 100)
  @Column(name = "concepto", length = 100)
  private String concepto;

  @Size(max = 50)
  @Column(name = "comprobante", length = 50)
  private String comprobante;

  @NotBlank
  @Size(max = 20)
  @Column(name = "usuario_registro", nullable = false, length = 20)
  private String usuarioRegistro;

  @Size(max = 20)
  @Column(name = "autorizo", length = 20)
  private String autorizo;

  @Generated(event = EventType.INSERT)
  @Column(name = "fecha_movimiento", nullable = false, insertable = false, updatable = false)
  private OffsetDateTime fechaMovimiento;
}
