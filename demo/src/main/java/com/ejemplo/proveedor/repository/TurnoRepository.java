package com.ejemplo.proveedor.repository;

import com.ejemplo.proveedor.model.Turno;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TurnoRepository extends JpaRepository<Turno, Long> {
  List<Turno> findAllByCajaIdOrderByFechaAperturaDesc(Integer cajaId);
}
