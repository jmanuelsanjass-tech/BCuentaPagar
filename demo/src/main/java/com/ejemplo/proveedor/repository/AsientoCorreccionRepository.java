package com.ejemplo.proveedor.repository;

import com.ejemplo.proveedor.model.AsientoCorreccion;
import com.ejemplo.proveedor.model.TipoCorte;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AsientoCorreccionRepository extends JpaRepository<AsientoCorreccion, Long> {
  List<AsientoCorreccion> findAllByTipoCorteAndCorteIdOrderByFechaAsientoDesc(
      TipoCorte tipoCorte, Long corteId);
}
