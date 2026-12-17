package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ejemplo.proveedor.repository.VentaRepository;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class DemoApplicationTests {

  @Autowired
  private VentaRepository ventaRepository;

  @Test
  void contextLoads() {
  }

  @Test
  void salesReportQueryAcceptsNullOptionalFilters() {
    LocalDateTime fechaInicio = LocalDateTime.of(2026, 12, 14, 0, 0);
    LocalDateTime fechaFin = LocalDateTime.of(2026, 12, 20, 0, 0);

    assertTrue(ventaRepository.generarReporte(fechaInicio, fechaFin, null, null).isEmpty());
    assertTrue(ventaRepository.generarReporte(fechaInicio, fechaFin, 1L, 2L).isEmpty());
  }
}
