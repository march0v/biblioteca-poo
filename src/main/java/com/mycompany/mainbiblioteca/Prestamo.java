/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mainbiblioteca;

/**
 * Representa un prestamo activo entre un libro y un usuario.
 * Genera un ID unico y fecha de devolucion estimada (7 dias).
 */


import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

public class Prestamo implements Serializable {

    private String idPrestamo;
    private Libro libro;
    private Usuario usuario;
    private LocalDate fechaPrestamo;
    private LocalDate fechaDevolucion;

    public Prestamo(Libro libro, Usuario usuario) {
        // Cada prestamo se identifica de forma unica para seguimiento.
        this.idPrestamo = UUID.randomUUID().toString();
        this.libro = libro;
        this.usuario = usuario;
        this.fechaPrestamo = LocalDate.now();
        // Regla del sistema: devolucion en 7 dias.
        this.fechaDevolucion = fechaPrestamo.plusDays(7);
    }

    public String getIdPrestamo() { return idPrestamo; }
    public Libro getLibro() { return libro; }
    public Usuario getUsuario() { return usuario; }
    public LocalDate getFechaPrestamo() { return fechaPrestamo; }
    public LocalDate getFechaDevolucion() { return fechaDevolucion; }
}
