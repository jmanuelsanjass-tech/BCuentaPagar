package com.ejemplo.proveedor.model;

import java.time.OffsetDateTime;
import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

@Entity
@Table(name = "empresas", schema = "public")
@Getter
@Setter
public class Empresa {

  @Id
  @Column(name = "id", nullable = false)
  private UUID id;

  @Column(name = "rfc", nullable = false, length = 13, unique = true)
  private String rfc;

  @Column(name = "razon_social", nullable = false, length = 255)
  private String razonSocial;

  @Column(name = "nombre_comercial", length = 255)
  private String nombreComercial;

  @Column(name = "direccion", length = 255)
  private String direccion;

  @Column(name = "telefono", length = 20)
  private String telefono;

  @Column(name = "correo", length = 100)
  private String correo;

  @Column(name = "activo", nullable = false)
  private boolean activo = true;

  @Generated(event = EventType.INSERT)
  @Column(name = "creado_en", nullable = false, insertable = false, updatable = false)
  private OffsetDateTime creadoEn;
}
