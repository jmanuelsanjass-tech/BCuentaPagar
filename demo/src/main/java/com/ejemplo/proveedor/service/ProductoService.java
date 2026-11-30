package com.ejemplo.proveedor.service;

import com.ejemplo.proveedor.model.Producto;
import com.ejemplo.proveedor.model.Proveedor;
import com.ejemplo.proveedor.dto.ProductoBusquedaResponse;
import com.ejemplo.proveedor.dto.ProductoRequest;
import com.ejemplo.proveedor.repository.ProductoRepository;
import com.ejemplo.proveedor.repository.ProveedorRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductoService {

  private final ProductoRepository repository;
  private final ProveedorRepository proveedorRepository;

  public ProductoService(ProductoRepository repository, ProveedorRepository proveedorRepository) {
    this.repository = repository;
    this.proveedorRepository = proveedorRepository;
  }

  @Transactional(readOnly = true)
  public List<Producto> listar() {
    return repository.findAll();
  }

  // RESTAURADO: Método para buscar por nombre
  @Transactional(readOnly = true)
  public List<Producto> buscarPorNombre(String nombre) {
    return repository.findByNombreContainingIgnoreCase(nombre.trim());
  }

  // RESTAURADO: Método para la búsqueda predictiva
  @Transactional(readOnly = true)
  public List<ProductoBusquedaResponse> buscarPredictivo(String nombre) {
    return repository.buscarPredictivo(nombre.trim(), PageRequest.of(0, 10));
  }

  @Transactional(readOnly = true)
  public Optional<Producto> obtener(Long idProducto) {
    return repository.findById(idProducto);
  }

  @Transactional(readOnly = true)
  public Optional<Producto> obtenerPorCodigoBarras(String codigoBarras) {
    return repository.findByCodigoBarras(codigoBarras);
  }

  @Transactional
public Producto crear(
        ProductoRequest request) {

    Producto producto = new Producto();
    aplicarRequest(producto, request);
    validarUnicidad(producto);
    return repository.saveAndFlush(producto);
}

  @Transactional
  public Optional<Producto> actualizar(
        Long idProducto,
        ProductoRequest request) {
return repository.findById(idProducto)
    .map(producto -> {
    aplicarRequest(producto, request);
    validarUnicidad(producto);
    return repository.saveAndFlush(producto);
    });
  }


  @Transactional
  public Optional<Producto> actualizarPorCodigoBarras(String codigoBarras, Producto datos) {
    return repository.findByCodigoBarras(codigoBarras).map(producto -> {
      aplicarDatos(producto, datos);
      validarUnicidad(producto);
      return repository.saveAndFlush(producto);
    });
  }

  @Transactional
  public boolean eliminar(Long idProducto) {
    return repository.findById(idProducto).map(producto -> {
      repository.delete(producto);
      return true;
    }).orElse(false);
  }

  @Transactional
  public boolean eliminarPorCodigoBarras(String codigoBarras) {
    return repository.findByCodigoBarras(codigoBarras).map(producto -> {
      repository.delete(producto);
      return true;
    }).orElse(false);
  }

  private void aplicarDatos(Producto producto, Producto datos) {
    producto.setNombre(datos.getNombre());
    producto.setDescripcion(datos.getDescripcion());
    producto.setCodigoProducto(datos.getCodigoProducto() == null
      ? datos.getCodigoBarras() : datos.getCodigoProducto());
    producto.setMarca(datos.getMarca());
    producto.setUnidadMedida(datos.getUnidadMedida() == null ? "PIEZA" : datos.getUnidadMedida());
    producto.setPrecio(datos.getPrecio());
    producto.setStock(datos.getStock() == null ? 0 : datos.getStock());
    producto.setEstado(datos.getEstado() == null ? "activo" : datos.getEstado());
    producto.setActivo(datos.getActivo() == null ? "activo".equals(producto.getEstado()) : datos.getActivo());
    producto.setCodigoBarras(datos.getCodigoBarras());
    producto.setUsuarioAuditoria(usuarioAutenticado());
    producto.setQrCode(datos.getQrCode());

    // LÓGICA PARA ASIGNAR EL PROVEEDOR
    if (datos.getProveedor() != null && datos.getProveedor().getIdProveedor() != null) {
      Proveedor proveedor = proveedorRepository.findById(datos.getProveedor().getIdProveedor())
          .orElseThrow(
              () -> new RuntimeException("Proveedor no encontrado con ID: " + datos.getProveedor().getIdProveedor()));
      producto.setProveedor(proveedor);
    } else {
      producto.setProveedor(null);
    }
  }

  private void aplicarRequest(Producto producto, ProductoRequest request) {
    if (request.codigoBarras() == null || request.codigoBarras().isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El código de barras es obligatorio");
    }
    String codigoProducto = request.codigoProducto() == null || request.codigoProducto().isBlank()
        ? request.codigoBarras() : request.codigoProducto();
    if (request.nombre() == null || request.nombre().isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre es obligatorio");
    }
    if (request.precio() == null || request.precio().signum() <= 0) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El precio debe ser mayor que cero");
    }

    String estado = request.estado() == null ? "activo" : request.estado();
    if (!estado.matches("activo|inactivo")) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El estado debe ser activo o inactivo");
    }
    producto.setCodigoProducto(codigoProducto.trim());
    producto.setCodigoBarras(request.codigoBarras().trim());
    producto.setNombre(request.nombre().trim());
    producto.setDescripcion(request.descripcion());
    producto.setCategoria(request.categoria());
    producto.setMarca(request.marca());
    producto.setUnidadMedida(request.unidadMedida() == null ? "PIEZA" : request.unidadMedida());
    producto.setPrecio(request.precio());
    producto.setStock(request.stock() == null ? 0 : request.stock());
    producto.setEstado(estado);
    producto.setActivo(request.activo() == null ? "activo".equals(estado) : request.activo());
    producto.setQrCode(request.qrCode());
    producto.setUsuarioAuditoria(usuarioAutenticado());

    if (request.idProveedor() == null) {
      producto.setProveedor(null);
    } else {
      Proveedor proveedor = proveedorRepository.findById(request.idProveedor())
          .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Proveedor no encontrado"));
      producto.setProveedor(proveedor);
    }
    if (producto.getStock() < 0) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El stock no puede ser negativo");
    }
    if (producto.getUnidadMedida().isBlank() || producto.getUnidadMedida().length() > 20) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La unidad de medida es obligatoria y admite hasta 20 caracteres");
    }
  }

  private void validarUnicidad(Producto producto) {
    Long id = producto.getIdProducto();
    boolean codigoDuplicado = id == null
        ? repository.existsByCodigoProducto(producto.getCodigoProducto())
        : repository.existsByCodigoProductoAndIdProductoNot(producto.getCodigoProducto(), id);
    if (codigoDuplicado) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "El código de producto ya existe");
    }
    boolean barrasDuplicado = id == null
        ? repository.existsByCodigoBarras(producto.getCodigoBarras())
        : repository.existsByCodigoBarrasAndIdProductoNot(producto.getCodigoBarras(), id);
    if (barrasDuplicado) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "El código de barras ya existe");
    }
  }

  private String usuarioAutenticado() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null || !authentication.isAuthenticated()
        || "anonymousUser".equals(authentication.getName())) {
      return null;
    }
    return authentication.getName();
  }
}