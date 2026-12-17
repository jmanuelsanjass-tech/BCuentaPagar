package com.ejemplo.proveedor.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.ejemplo.proveedor.model.CorteSemanal;
import com.ejemplo.proveedor.repository.CorteSemanalRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class CorteSemanalServiceTest {
  @Test
  void crearRechazaUnPeriodoConFechaFinAnterior() {
    CorteSemanalRepository repository = mock(CorteSemanalRepository.class);
    CorteSemanalService service = new CorteSemanalService(repository);
    CorteSemanal datos = new CorteSemanal();
    datos.setFechaInicio(LocalDate.of(2026, 12, 8));
    datos.setFechaFin(LocalDate.of(2026, 12, 7));

    ResponseStatusException error =
        assertThrows(ResponseStatusException.class, () -> service.crear(datos));

    assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    verify(repository, never()).saveAndFlush(any(CorteSemanal.class));
  }
}
