package com.ejemplo.proveedor.repository;

import com.ejemplo.proveedor.model.Empresa;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmpresaRepository extends JpaRepository<Empresa, UUID> {

  boolean existsByRfcIgnoreCase(String rfc);

  boolean existsByRfcIgnoreCaseAndIdNot(String rfc, UUID id);
}
