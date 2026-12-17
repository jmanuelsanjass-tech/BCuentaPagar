package com.ejemplo.proveedor.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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
@Table(name = "asiento_correccion", schema = "public")
@Getter
@Setter
public class AsientoCorreccion {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "asiento_id", nullable = false, updatable = false)
  private Long asientoId;

  @NotNull
  @Enumerated(EnumType.STRING)
  @Column(name = "tipo_corte", nullable = false, length = 6)
  private TipoCorte tipoCorte;

  @NotNull
  @Positive
  @Column(name = "corte_id", nullable = false)
  private Long corteId;

  @NotNull
  @Digits(integer = 10, fraction = 2)
  @Column(name = "monto", nullable = false, precision = 12, scale = 2)
  private BigDecimal monto;

  @NotBlank
  @Size(max = 200)
  @Column(name = "motivo", nullable = false, length = 200)
  private String motivo;

  @NotBlank
  @Size(max = 20)
  @Column(name = "autorizo", nullable = false, length = 20)
  private String autorizo;

  @Generated(event = EventType.INSERT)
  @Column(name = "fecha_asiento", nullable = false, insertable = false, updatable = false)
  private OffsetDateTime fechaAsiento;
}
