package com.example.tienda.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate; // Importante para el tipo DATE de SQL

@Entity
@Table(name = "productos") // Asegura que la tabla se llame 'productos'
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100) // Coincide con VARCHAR(100) NOT NULL
    private String nombre;

    @Column(unique = true, nullable = false, length = 50) // Coincide con VARCHAR(50) NOT NULL UNIQUE
    private String sku;

    @Lob // Para campos TEXT
    @Column(columnDefinition = "TEXT", nullable = true) // Coincide con TEXT NULL (era NOT NULL antes)
    private String descripcion;

    @Column(nullable = false, precision = 10, scale = 2) // Coincide con DECIMAL(10,2) NOT NULL
    private BigDecimal precio; // BigDecimal es el tipo correcto para DECIMAL

    @Column(nullable = true) // Coincide con DATE NULL (era NOT NULL antes)
    private LocalDate vencimiento; // LocalDate es el tipo correcto para DATE

    @Column(nullable = true, length = 50) // Coincide con VARCHAR(50) NULL (era NOT NULL antes)
    private String categoria;

    // --- Constructores ---
    public Producto() {
        // Constructor vacío requerido por JPA
    }

    // Constructor con todos los campos (útil para pruebas, opcional)
    public Producto(String nombre, String sku, String descripcion, BigDecimal precio, LocalDate vencimiento, String categoria) {
        this.nombre = nombre;
        this.sku = sku;
        this.descripcion = descripcion;
        this.precio = precio;
        this.vencimiento = vencimiento;
        this.categoria = categoria;
    }

    // --- Getters y Setters --

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public LocalDate getVencimiento() {
        return vencimiento;
    }

    public void setVencimiento(LocalDate vencimiento) {
        this.vencimiento = vencimiento;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }
}

