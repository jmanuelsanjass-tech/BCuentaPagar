package com.ejemplo.proveedor.repository;

import com.ejemplo.proveedor.model.Universo;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UniversoRepository extends JpaRepository<Universo, Long> {
  Optional<Universo> findByNumero1AndNumero2AndNumero3AndNumero4AndNumero5AndNumero6(
      Integer numero1,
      Integer numero2,
      Integer numero3,
      Integer numero4,
      Integer numero5,
      Integer numero6);

  boolean existsByNumero1AndNumero2AndNumero3AndNumero4AndNumero5AndNumero6(
      Integer numero1,
      Integer numero2,
      Integer numero3,
      Integer numero4,
      Integer numero5,
      Integer numero6);

  boolean
      existsByNumero1AndNumero2AndNumero3AndNumero4AndNumero5AndNumero6AndIdNot(
          Integer numero1,
          Integer numero2,
          Integer numero3,
          Integer numero4,
          Integer numero5,
          Integer numero6,
          Long id);
}
