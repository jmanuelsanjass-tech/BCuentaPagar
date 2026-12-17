package com.ejemplo.proveedor.repository;

import com.ejemplo.proveedor.model.CorteDiario;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CorteDiarioRepository extends JpaRepository<CorteDiario, Long> {
  List<CorteDiario> findAllByCajaIdOrderByFechaCorteDesc(Integer cajaId);
}
