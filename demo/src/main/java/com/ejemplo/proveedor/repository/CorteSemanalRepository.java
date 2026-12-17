package com.ejemplo.proveedor.repository;

import com.ejemplo.proveedor.model.CorteSemanal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CorteSemanalRepository extends JpaRepository<CorteSemanal, Long> {
  List<CorteSemanal> findAllBySucursalIdOrderByFechaInicioDesc(Integer sucursalId);
}
