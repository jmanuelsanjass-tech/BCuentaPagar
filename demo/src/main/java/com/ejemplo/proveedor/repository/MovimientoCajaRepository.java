package com.ejemplo.proveedor.repository;

import com.ejemplo.proveedor.model.MovimientoCaja;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimientoCajaRepository extends JpaRepository<MovimientoCaja, Long> {
  List<MovimientoCaja> findAllByTurnoIdOrderByFechaMovimientoDesc(Long turnoId);
}
