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
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

@Entity
@Table(name = "turno", schema = "public")
@Getter
@Setter
public class Turno {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "turno_id", nullable = false, updatable = false)
  private Long turnoId;

  @NotNull
  @Positive
  @Column(name = "caja_id", nullable = false)
  private Integer cajaId;

  @NotBlank
  @Size(max = 20)
  @Column(name = "usuario_apertura", nullable = false, length = 20)
  private String usuarioApertura;

  @Size(max = 20)
  @Column(name = "usuario_cierre", length = 20)
  private String usuarioCierre;

  @Generated(event = EventType.INSERT)
  @Column(name = "fecha_apertura", nullable = false, insertable = false, updatable = false)
  private OffsetDateTime fechaApertura;

  @Column(name = "fecha_cierre")
  private OffsetDateTime fechaCierre;

  @NotNull
  @DecimalMin("0.00")
  @Digits(integer = 10, fraction = 2)
  @Column(name = "fondo_inicial", nullable = false, precision = 12, scale = 2)
  private BigDecimal fondoInicial;

  @NotNull
  @Enumerated(EnumType.STRING)
  @Column(name = "estado", nullable = false, length = 10)
  private EstadoTurno estado = EstadoTurno.ABIERTO;

  @NotNull
  @Column(name = "es_corte_z", nullable = false)
  private Boolean esCorteZ = false;
}
