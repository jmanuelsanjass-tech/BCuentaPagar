package com.ejemplo.proveedor.model;

import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Entity
@Table(
    name = "\"Universo\"",
    schema = "public",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uk_universo",
            columnNames = {
              "numero_1",
              "numero_2",
              "numero_3",
              "numero_4",
              "numero_5",
              "numero_6"
            }))
@Data
public class Universo {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id", nullable = false)
  private Long id;

  @NotNull
  @Column(name = "numero_1", nullable = false)
  private Integer numero1;

  @NotNull
  @Column(name = "numero_2", nullable = false)
  private Integer numero2;

  @NotNull
  @Column(name = "numero_3", nullable = false)
  private Integer numero3;

  @NotNull
  @Column(name = "numero_4", nullable = false)
  private Integer numero4;

  @NotNull
  @Column(name = "numero_5", nullable = false)
  private Integer numero5;

  @NotNull
  @Column(name = "numero_6", nullable = false)
  private Integer numero6;

  @Column(name = "indicador")
  private Boolean indicador = false;

  @Column(name = "fecha")
  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
  private LocalDate fecha;

  @Column(name = "cantidad")
  private Long cantidad = 0L;
}
