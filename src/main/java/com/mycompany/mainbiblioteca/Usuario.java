/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mainbiblioteca;

/**
 * Entidad de dominio para usuarios de la biblioteca.
 * Lleva el conteo de libros prestados para aplicar limites.
 */
import java.io.Serializable;

public class Usuario implements Serializable {
    private String nombre;
    private String id;
    private int librosPrestados;

    public Usuario(String nombre, String id) {
        this.nombre = nombre;
        this.id = id;
        this.librosPrestados = 0;
    }

    public String getNombre() { return nombre; }
    public String getId() { return id; }
    public int getLibrosPrestados() { return librosPrestados; }

    // Incrementa contador cuando el usuario recibe un libro.
    public void prestarLibro() { librosPrestados++; }
    // Decrementa contador cuando el usuario devuelve un libro.
    public void devolverLibro() { librosPrestados--; }

    @Override
    public String toString() {
        return "Usuario: " + nombre +
                " | ID: " + id +
                " | Libros prestados: " + librosPrestados;
    }
}
