package com.example.tienda.service;

import com.example.tienda.model.Producto;
import com.example.tienda.repository.ProductoRepository;
import com.example.tienda.exception.ProductoNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional // Aplica transacciones a todos los métodos públicos por defecto
public class ProductoServiceImpl implements ProductoService {

    // Inyección de dependencias del repositorio (final para asegurar inmutabilidad)
    private final ProductoRepository productoRepository;

    // Constructor para inyección de dependencias (mejor práctica que @Autowired en campos)
    public ProductoServiceImpl(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    // Listar todos los productos
    @Override
    @Transactional(readOnly = true) // Optimización para operaciones de solo lectura
    public List<Producto> findAll() {
        return productoRepository.findAll();
    }

    // Buscar producto por ID
    @Override
    @Transactional(readOnly = true)
    public Producto findById(Long id) {
        // Busca el producto y lanza una excepción personalizada si no se encuentra
        return productoRepository.findById(id)
                .orElseThrow(() -> new ProductoNotFoundException("Producto no encontrado con id: " + id));
    }

    // Crear nuevo producto con validación de SKU único
    @Override
    public Producto create(Producto producto) {
        // Verifica si ya existe un producto con el mismo SKU antes de guardar
        Optional<Producto> existente = productoRepository.findBySku(producto.getSku());
        if (existente.isPresent()) {
            // Lanza una excepción si el SKU ya está en uso
            throw new IllegalArgumentException("Ya existe un producto con el SKU: " + producto.getSku());
        }
        // Guarda el nuevo producto si el SKU es único
        return productoRepository.save(producto);
    }

    // Actualizar producto existente por ID
    @Override
    public Producto update(Long id, Producto productoDetalles) {
        // Busca el producto existente o lanza excepción si no existe
        Producto existente = productoRepository.findById(id)
                .orElseThrow(() -> new ProductoNotFoundException("Producto no encontrado con id: " + id));

        // Validar que el nuevo SKU (si cambia) no esté en uso por OTRO producto diferente al actual
        productoRepository.findBySku(productoDetalles.getSku())
                // Nos aseguramos de que si encuentra un producto con ese SKU, no sea el mismo que estamos editando
                .filter(p -> !p.getId().equals(id))
                // Si encuentra otro producto con ese SKU, lanza excepción
                .ifPresent(p -> {
                    throw new IllegalArgumentException("El SKU '" + productoDetalles.getSku() + "' ya pertenece a otro producto.");
                });

        // Actualiza los campos del producto existente con los detalles recibidos
        existente.setNombre(productoDetalles.getNombre());
        existente.setSku(productoDetalles.getSku());
        existente.setDescripcion(productoDetalles.getDescripcion());
        existente.setPrecio(productoDetalles.getPrecio());
        existente.setVencimiento(productoDetalles.getVencimiento());
        existente.setCategoria(productoDetalles.getCategoria());


        // Guarda el producto actualizado en la base de datos
        return productoRepository.save(existente);
    }

    // Eliminar producto por ID
    @Override
    public void delete(Long id) {
        // Verifica si el producto existe antes de intentar eliminarlo
        Producto existente = productoRepository.findById(id)
                .orElseThrow(() -> new ProductoNotFoundException("Producto no encontrado con id: " + id));
        // Elimina el producto si existe
        productoRepository.delete(existente);
    }
}