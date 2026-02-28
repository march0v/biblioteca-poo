/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mainbiblioteca;

/**
 * Entidad de dominio para libros.
 * Mantiene datos basicos y stock disponible.
 */


import java.io.Serializable;

public class Libro implements Serializable {

    private String titulo;
    private String autor;
    private int cantidadDisponible;
    private String rutaImagen; // opcional

    public Libro(String titulo, String autor, int cantidadDisponible, String rutaImagen) {
        this.titulo = titulo;
        this.autor = autor;
        this.cantidadDisponible = cantidadDisponible;
        this.rutaImagen = rutaImagen;
    }

    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public int getCantidadDisponible() { return cantidadDisponible; }
    public String getRutaImagen() { return rutaImagen; }

    public void setRutaImagen(String rutaImagen) {
        this.rutaImagen = rutaImagen;
    }

    // Descuenta una unidad cuando se registra un prestamo.
    public void prestarLibro() { cantidadDisponible--; }
    // Suma una unidad cuando se registra una devolucion.
    public void devolverLibro() { cantidadDisponible++; }
}
