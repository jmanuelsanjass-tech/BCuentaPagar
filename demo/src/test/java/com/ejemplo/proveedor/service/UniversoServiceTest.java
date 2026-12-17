package com.ejemplo.proveedor.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ejemplo.proveedor.dto.UniversoActualizarRequest;
import com.ejemplo.proveedor.model.Universo;
import com.ejemplo.proveedor.repository.UniversoRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class UniversoServiceTest {
  @Test
  void actualizarPorNumerosBuscaCadaCampoYActualiza() {
    UniversoRepository repository = mock(UniversoRepository.class);
    Universo existente = new Universo();
    existente.setNumero1(1);
    existente.setNumero2(2);
    existente.setNumero3(3);
    existente.setNumero4(4);
    existente.setNumero5(5);
    existente.setNumero6(6);
    when(repository.findByNumero1AndNumero2AndNumero3AndNumero4AndNumero5AndNumero6(
            1, 2, 3, 4, 5, 6))
        .thenReturn(Optional.of(existente));
    when(repository.saveAndFlush(any(Universo.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
    UniversoService service = new UniversoService(repository);

    Universo actualizado =
        service.actualizarPorNumeros(
                new UniversoActualizarRequest(
                    1, 2, 3, 4, 5, 6, LocalDate.of(2026, 12, 9), 7L))
            .orElseThrow();

    assertTrue(actualizado.getIndicador());
    assertEquals(LocalDate.of(2026, 12, 9), actualizado.getFecha());
    assertEquals(7L, actualizado.getCantidad());
    verify(repository).saveAndFlush(existente);
  }

  @Test
  void actualizarPorNumerosNoCreaRegistroCuandoNoEncuentraLaCombinacion() {
    UniversoRepository repository = mock(UniversoRepository.class);
    when(repository.findByNumero1AndNumero2AndNumero3AndNumero4AndNumero5AndNumero6(
            1, 2, 3, 4, 5, 6))
        .thenReturn(Optional.empty());
    UniversoService service = new UniversoService(repository);

    assertTrue(
        service
            .actualizarPorNumeros(
                new UniversoActualizarRequest(
                    1, 2, 3, 4, 5, 6, LocalDate.of(2026, 12, 9), 7L))
            .isEmpty());
    verify(repository, never()).saveAndFlush(any(Universo.class));
  }
}
