package com.ejemplo.proveedor.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Entity
@Table(name = "atributo_valor", schema = "public")
@Data
public class AtributoValor {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id_valor", nullable = false)
  private Long idValor;
  @NotNull @Column(name = "id_atributo", nullable = false)
  private Long idAtributo;
  @NotBlank @Size(max = 100) @Column(name = "valor", nullable = false, length = 100)
  private String valor;
}