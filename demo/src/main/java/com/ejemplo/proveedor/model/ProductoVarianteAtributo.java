package com.ejemplo.proveedor.model;

import java.io.Serializable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "producto_variante_atributo", schema = "public")
@IdClass(ProductoVarianteAtributo.Clave.class)
@Data
public class ProductoVarianteAtributo {
  @Id @Column(name = "id_variante", nullable = false)
  private Long idVariante;
  @Id @Column(name = "id_valor", nullable = false)
  private Long idValor;

  @Data
  public static class Clave implements Serializable {
    private Long idVariante;
    private Long idValor;

    public Clave() { }

    public Clave(Long idVariante, Long idValor) {
      this.idVariante = idVariante;
      this.idValor = idValor;
    }
  }
}