package com.ejemplo.proveedor.repository;

import com.ejemplo.proveedor.model.ConteoDenominacion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConteoDenominacionRepository
    extends JpaRepository<ConteoDenominacion, Long> {
  List<ConteoDenominacion> findAllByTurnoIdOrderByDenominacionDescTipoAsc(Long turnoId);
}
