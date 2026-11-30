package com.ejemplo.proveedor.service;

import com.ejemplo.proveedor.dto.ProveedorAlmacenRequest;
import com.ejemplo.proveedor.dto.ProveedorAlmacenResponse;
import com.ejemplo.proveedor.model.Almacen;
import com.ejemplo.proveedor.model.Proveedor;
import com.ejemplo.proveedor.model.ProveedorAlmacen;
import com.ejemplo.proveedor.repository.AlmacenRepository;
import com.ejemplo.proveedor.repository.ProveedorAlmacenRepository;
import com.ejemplo.proveedor.repository.ProveedorRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProveedorAlmacenService {
  private final ProveedorAlmacenRepository repository;
  private final ProveedorRepository proveedorRepository;
  private final AlmacenRepository almacenRepository;

  public ProveedorAlmacenService(ProveedorAlmacenRepository repository,
      ProveedorRepository proveedorRepository, AlmacenRepository almacenRepository) {
    this.repository = repository;
    this.proveedorRepository = proveedorRepository;
    this.almacenRepository = almacenRepository;
  }

  @Transactional(readOnly = true)
  public List<ProveedorAlmacenResponse> listar() {
    return repository.findAll().stream().map(this::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public List<ProveedorAlmacenResponse> listarPorProveedor(Long idProveedor) {
    validarProveedor(idProveedor);
    return repository.findAllByProveedor_IdProveedorOrderByIdProveedorAlmacen(idProveedor)
        .stream().map(this::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public List<ProveedorAlmacenResponse> listarPorAlmacen(Long idAlmacen) {
    validarAlmacen(idAlmacen);
    return repository.findAllByAlmacen_IdAlmacenOrderByIdProveedorAlmacen(idAlmacen)
        .stream().map(this::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public List<ProveedorAlmacenResponse> listarPorProveedorYAlmacen(Long idProveedor, Long idAlmacen) {
    validarProveedor(idProveedor);
    validarAlmacen(idAlmacen);
    return repository.findAllByProveedor_IdProveedorAndAlmacen_IdAlmacenOrderByIdProveedorAlmacen(
        idProveedor, idAlmacen).stream().map(this::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public Optional<ProveedorAlmacenResponse> obtener(Long id) {
    return repository.findById(id).map(this::toResponse);
  }

  @Transactional
  public ProveedorAlmacenResponse crear(ProveedorAlmacenRequest request) {
    Proveedor proveedor = obtenerProveedor(request.idProveedor());
    Almacen almacen = obtenerAlmacen(request.idAlmacen());
    validarUnicidad(request, null);
    ProveedorAlmacen relacion = new ProveedorAlmacen();
    aplicar(relacion, proveedor, almacen, request);
    return toResponse(repository.saveAndFlush(relacion));
  }

  @Transactional
  public Optional<ProveedorAlmacenResponse> actualizar(Long id, ProveedorAlmacenRequest request) {
    return repository.findById(id).map(relacion -> {
      Proveedor proveedor = obtenerProveedor(request.idProveedor());
      Almacen almacen = obtenerAlmacen(request.idAlmacen());
      validarUnicidad(request, id);
      aplicar(relacion, proveedor, almacen, request);
      return toResponse(repository.saveAndFlush(relacion));
    });
  }

  @Transactional
  public boolean eliminar(Long id) {
    return repository.findById(id).map(relacion -> {
      repository.delete(relacion);
      return true;
    }).orElse(false);
  }

  private void aplicar(ProveedorAlmacen relacion, Proveedor proveedor, Almacen almacen,
      ProveedorAlmacenRequest request) {
    relacion.setProveedor(proveedor);
    relacion.setAlmacen(almacen);
    relacion.setProveedorPreferente(request.proveedorPreferente() == null
        ? Boolean.FALSE : request.proveedorPreferente());
    relacion.setPlazoEntregaDias(request.plazoEntregaDias());
    relacion.setObservaciones(request.observaciones());
    relacion.setActivo(request.activo() == null ? Boolean.TRUE : request.activo());
  }

  private void validarUnicidad(ProveedorAlmacenRequest request, Long id) {
    boolean duplicado = id == null
        ? repository.existsByProveedor_IdProveedorAndAlmacen_IdAlmacen(request.idProveedor(), request.idAlmacen())
        : repository.existsByProveedor_IdProveedorAndAlmacen_IdAlmacenAndIdProveedorAlmacenNot(
            request.idProveedor(), request.idAlmacen(), id);
    if (duplicado) {
      throw new ResponseStatusException(HttpStatus.CONFLICT,
          "Ya existe una relación entre este proveedor y este almacén");
    }
  }

  private Proveedor obtenerProveedor(Long id) {
    return proveedorRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el proveedor indicado"));
  }

  private Almacen obtenerAlmacen(Long id) {
    return almacenRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el almacén indicado"));
  }

  private void validarProveedor(Long id) { obtenerProveedor(id); }
  private void validarAlmacen(Long id) { obtenerAlmacen(id); }

  private ProveedorAlmacenResponse toResponse(ProveedorAlmacen relacion) {
    return new ProveedorAlmacenResponse(relacion.getIdProveedorAlmacen(),
        relacion.getProveedor().getIdProveedor(), relacion.getProveedor().getNombre(),
        relacion.getAlmacen().getIdAlmacen(), relacion.getAlmacen().getNombre(),
        relacion.getProveedorPreferente(), relacion.getPlazoEntregaDias(), relacion.getObservaciones(),
        relacion.getActivo(), relacion.getCreadoEn());
  }
}