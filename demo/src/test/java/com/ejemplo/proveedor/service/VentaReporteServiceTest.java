package com.ejemplo.proveedor.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.ejemplo.proveedor.repository.VentaRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class VentaReporteServiceTest {

  @Test
  void generarReporteConvierteElRangoAUnIntervaloInclusivoPorFecha() {
    VentaRepository repository = mock(VentaRepository.class);
    VentaService service = new VentaService(repository);
    LocalDate inicio = LocalDate.of(2026, 12, 1);
    LocalDate fin = LocalDate.of(2026, 12, 16);

    service.generarReporte(inicio, fin, 12L, 34L);

    verify(repository).generarReporte(
        inicio.atStartOfDay(),
        fin.plusDays(1).atStartOfDay(),
        12L,
        34L);
  }

  @Test
  void generarReporteRechazaUnRangoDeFechasInvertido() {
    VentaRepository repository = mock(VentaRepository.class);
    VentaService service = new VentaService(repository);

    ResponseStatusException error = assertThrows(
        ResponseStatusException.class,
        () -> service.generarReporte(
            LocalDate.of(2026, 12, 17),
            LocalDate.of(2026, 12, 16),
            null,
            null));

    assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    verifyNoInteractions(repository);
  }

  @Test
  void generarReporteRechazaFechasFaltantes() {
    VentaRepository repository = mock(VentaRepository.class);
    VentaService service = new VentaService(repository);

    ResponseStatusException error = assertThrows(
        ResponseStatusException.class,
        () -> service.generarReporte(null, null, null, null));

    assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    verifyNoInteractions(repository);
  }
}
