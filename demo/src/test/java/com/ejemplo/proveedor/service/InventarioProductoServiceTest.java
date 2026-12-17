package com.ejemplo.proveedor.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.ejemplo.proveedor.model.InventarioProducto;
import com.ejemplo.proveedor.repository.InventarioProductoRepository;
import com.ejemplo.proveedor.repository.ProveedorRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class InventarioProductoServiceTest {

  @Test
  void crearAplicaValoresPorDefectoDeLaTabla() {
    InventarioProductoRepository repository = mock(InventarioProductoRepository.class);
    ProveedorRepository proveedorRepository = mock(ProveedorRepository.class);
    when(repository.saveAndFlush(any(InventarioProducto.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    InventarioProductoService service =
        new InventarioProductoService(repository, proveedorRepository);
    InventarioProducto datos = productoBase();
    datos.setStockMin(null);
    datos.setCostoUnitario(null);
    datos.setPeso(new BigDecimal("1.250"));
    datos.setIdProductoVariant(17L);

    InventarioProducto creado = service.crear(datos);

    assertEquals(0, creado.getStockMin());
    assertEquals(BigDecimal.ZERO, creado.getCostoUnitario());
    assertEquals(new BigDecimal("1.250"), creado.getPeso());
    assertEquals(17L, creado.getIdProductoVariant());
  }

  @Test
  void actualizarPersisteLosCamposAdicionalesDeInventario() {
    InventarioProductoRepository repository = mock(InventarioProductoRepository.class);
    ProveedorRepository proveedorRepository = mock(ProveedorRepository.class);
    InventarioProducto actual = productoBase();
    actual.setIdProducto(5L);
    when(repository.findById(5L)).thenReturn(Optional.of(actual));
    when(repository.saveAndFlush(any(InventarioProducto.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    InventarioProducto datos = productoBase();
    datos.setPeso(new BigDecimal("0.750"));
    datos.setStockMin(4);
    datos.setCostoUnitario(new BigDecimal("12.35"));
    datos.setIdProductoVariant(29L);

    Optional<InventarioProducto> resultado = new InventarioProductoService(
        repository, proveedorRepository).actualizar(5L, datos);

    InventarioProducto actualizado = resultado.orElseThrow();
    assertEquals(new BigDecimal("0.750"), actualizado.getPeso());
    assertEquals(4, actualizado.getStockMin());
    assertEquals(new BigDecimal("12.35"), actualizado.getCostoUnitario());
    assertEquals(29L, actualizado.getIdProductoVariant());
  }

  private InventarioProducto productoBase() {
    InventarioProducto producto = new InventarioProducto();
    producto.setCodigoProducto("PROD-001");
    producto.setCodigoBarras("7501234567890");
    producto.setNombre("Producto");
    producto.setPrecio(new BigDecimal("20.00"));
    return producto;
  }
}
