package com.ejemplo.proveedor.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ejemplo.proveedor.model.ConteoDenominacion;
import com.ejemplo.proveedor.model.TipoDenominacion;
import com.ejemplo.proveedor.repository.ConteoDenominacionRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class ConteoDenominacionServiceTest {
  @Test
  void crearCalculaElSubtotalConLasPiezasRegistradas() {
    ConteoDenominacionRepository repository = mock(ConteoDenominacionRepository.class);
    when(repository.saveAndFlush(any(ConteoDenominacion.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
    ConteoDenominacionService service = new ConteoDenominacionService(repository);
    ConteoDenominacion datos = conteo(0L, "20.00", 5);
    datos.setSubtotal(BigDecimal.ZERO);

    ConteoDenominacion creado = service.crear(datos);

    assertEquals(new BigDecimal("100.00"), creado.getSubtotal());
    verify(repository).saveAndFlush(datos);
  }

  @Test
  void actualizarRecalculaElSubtotalYConservaElId() {
    ConteoDenominacionRepository repository = mock(ConteoDenominacionRepository.class);
    ConteoDenominacion actual = conteo(8L, "10.00", 2);
    actual.setConteoId(8L);
    when(repository.findById(8L)).thenReturn(Optional.of(actual));
    when(repository.saveAndFlush(any(ConteoDenominacion.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
    ConteoDenominacionService service = new ConteoDenominacionService(repository);

    ConteoDenominacion actualizado = service.actualizar(8L, conteo(0L, "50.00", 3)).orElseThrow();

    assertEquals(8L, actualizado.getConteoId());
    assertEquals(new BigDecimal("150.00"), actualizado.getSubtotal());
  }

  @Test
  void rechazaUnSubtotalQueExcedeLaPrecisionDeLaTabla() {
    ConteoDenominacionRepository repository = mock(ConteoDenominacionRepository.class);
    ConteoDenominacionService service = new ConteoDenominacionService(repository);

    assertThrows(
        ResponseStatusException.class,
        () -> service.crear(conteo(1L, "1000.00", Integer.MAX_VALUE)));
  }

  private ConteoDenominacion conteo(Long turnoId, String denominacion, int piezas) {
    ConteoDenominacion conteo = new ConteoDenominacion();
    conteo.setTurnoId(turnoId);
    conteo.setDenominacion(new BigDecimal(denominacion));
    conteo.setTipo(TipoDenominacion.BILLETE);
    conteo.setPiezas(piezas);
    return conteo;
  }
}
