package com.ejemplo.proveedor.repository;

import com.ejemplo.proveedor.model.CorteMensual;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CorteMensualRepository extends JpaRepository<CorteMensual, Long> {
  List<CorteMensual> findAllBySucursalIdOrderByAnioDescMesDesc(Integer sucursalId);
}
