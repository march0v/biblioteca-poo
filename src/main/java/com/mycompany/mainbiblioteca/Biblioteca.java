/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mainbiblioteca;

import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Capa de logica de negocio.
 * Administra libros, usuarios, prestamos, reporte y persistencia local.
 */
public class Biblioteca implements Serializable {

    private ArrayList<Libro> libros = new ArrayList<>();
    private ArrayList<Usuario> usuarios = new ArrayList<>();
    private ArrayList<Prestamo> prestamos = new ArrayList<>();
    private ArrayList<String> registroAcciones = new ArrayList<>();

    private final String ARCHIVO = "biblioteca.dat";

    public Biblioteca() {
        // Recupera datos guardados de sesiones anteriores.
        cargarDatos();
    }

    // =========================
    // REGISTRAR USUARIO
    // =========================
    public String registrarUsuario(Usuario usuario) {

        if (usuario == null || usuario.getId() == null || usuario.getId().trim().isEmpty())
            return "ID inválido.";

        if (buscarUsuario(usuario.getId()) != null)
            return "El ID ya está registrado.";

        usuarios.add(usuario);

        registrarAccion("Usuario registrado: " + usuario.getNombre());

        guardarDatos();

        return "Usuario registrado correctamente.";
    }

    // =========================
    // REGISTRAR LIBRO
    // =========================
    public String registrarLibro(Libro libro) {

        if (libro == null || libro.getTitulo() == null || libro.getTitulo().trim().isEmpty())
            return "Título inválido.";

        if (buscarLibro(libro.getTitulo()) != null)
            return "El libro ya está registrado.";

        if (libro.getCantidadDisponible() <= 0)
            return "La cantidad debe ser mayor que 0.";

        libros.add(libro);

        registrarAccion("Libro registrado: " + libro.getTitulo());

        guardarDatos();

        return "Libro registrado correctamente.";
    }

    // =========================
    // BUSCAR USUARIO
    // =========================
    public Usuario buscarUsuario(String id) {

        if (id == null) return null;

        for (Usuario u : usuarios) {
            if (u.getId() != null &&
                u.getId().equalsIgnoreCase(id)) {
                return u;
            }
        }

        return null;
    }

    // =========================
    // BUSCAR LIBRO
    // =========================
    public Libro buscarLibro(String titulo) {

        if (titulo == null) return null;

        for (Libro l : libros) {
            if (l.getTitulo() != null &&
                l.getTitulo().equalsIgnoreCase(titulo)) {
                return l;
            }
        }

        return null;
    }

    // =========================
    // PRESTAR LIBRO
    // =========================
    public String prestarLibro(String titulo, String idUsuario) {

        Libro libro = buscarLibro(titulo);
        Usuario usuario = buscarUsuario(idUsuario);

        if (libro == null || usuario == null)
            return "Libro o usuario no encontrado.";

        if (libro.getCantidadDisponible() <= 0)
            return "No hay libros disponibles.";

        // Regla del sistema: cada usuario puede tener maximo 2 prestamos.
        if (usuario.getLibrosPrestados() >= 2)
            return "El usuario ya tiene el límite de 2 libros.";

        Prestamo nuevoPrestamo = new Prestamo(libro, usuario);

        prestamos.add(nuevoPrestamo);

        libro.prestarLibro();
        usuario.prestarLibro();

        registrarAccion("Préstamo realizado ID: "
                + nuevoPrestamo.getIdPrestamo()
                + " | Libro: " + titulo
                + " | Usuario: " + idUsuario);

        guardarDatos();

        return "Préstamo realizado con éxito.";
    }

    // =========================
    // DEVOLVER LIBRO
    // =========================
    public String devolverLibro(String titulo, String idUsuario) {

        Prestamo encontrado = null;

        // Busca el prestamo activo que coincide con titulo e ID.
        for (Prestamo p : prestamos) {
            if (p.getLibro().getTitulo().equalsIgnoreCase(titulo)
                    && p.getUsuario().getId().equalsIgnoreCase(idUsuario)) {
                encontrado = p;
                break;
            }
        }

        if (encontrado == null)
            return "No existe ese préstamo.";

        encontrado.getLibro().devolverLibro();
        encontrado.getUsuario().devolverLibro();

        prestamos.remove(encontrado);

        registrarAccion("Libro devuelto: "
                + titulo + " por usuario " + idUsuario);

        guardarDatos();

        return "Libro devuelto correctamente.";
    }

    // =========================
    // ELIMINAR LIBRO
    // =========================
    public String eliminarLibro(String titulo) {

        Libro libro = buscarLibro(titulo);

        if (libro == null)
            return "Libro no encontrado.";

        for (Prestamo p : prestamos) {
            if (p.getLibro().getTitulo().equalsIgnoreCase(titulo)) {
                return "No se puede eliminar. Tiene préstamos activos.";
            }
        }

        libros.remove(libro);

        registrarAccion("Libro eliminado: " + titulo);

        guardarDatos();

        return "Libro eliminado correctamente.";
    }

    // =========================
    // ELIMINAR USUARIO
    // =========================
    public String eliminarUsuario(String id) {

        Usuario usuario = buscarUsuario(id);

        if (usuario == null)
            return "Usuario no encontrado.";

        for (Prestamo p : prestamos) {
            if (p.getUsuario().getId().equalsIgnoreCase(id)) {
                return "No se puede eliminar. Tiene préstamos activos.";
            }
        }

        usuarios.remove(usuario);

        registrarAccion("Usuario eliminado: " + usuario.getNombre());

        guardarDatos();

        return "Usuario eliminado correctamente.";
    }

    // =========================
    // ACTUALIZAR IMAGEN LIBRO
    // =========================
    public String actualizarImagenLibro(String titulo, String rutaImagen) {

        Libro libro = buscarLibro(titulo);

        if (libro == null)
            return "Libro no encontrado.";

        libro.setRutaImagen(rutaImagen);

        registrarAccion("Imagen actualizada: " + titulo);

        guardarDatos();

        return "Imagen actualizada.";
    }

    // =========================
    // GETTERS
    // =========================
    public ArrayList<Libro> getLibros() { return libros; }
    public ArrayList<Usuario> getUsuarios() { return usuarios; }
    public ArrayList<Prestamo> getPrestamos() { return prestamos; }

    // =========================
    // REGISTRO DE ACCIONES
    // =========================
    private void registrarAccion(String accion) {
        registroAcciones.add(LocalDateTime.now() + " - " + accion);
    }

    public void generarReporteSesion() {

        try {
            // Reporte simple para auditar acciones realizadas en la sesion.
            String nombreArchivo = "Reporte_Sesion_" +
                    LocalDateTime.now().toLocalDate() + ".txt";

            PrintWriter writer = new PrintWriter(nombreArchivo);

            writer.println("===== REPORTE DE SESIÓN =====");
            writer.println("Fecha: " + LocalDateTime.now());
            writer.println();

            for (String accion : registroAcciones) {
                writer.println(accion);
            }

            writer.close();

        } catch (Exception e) {
            System.out.println("Error al generar reporte.");
        }
    }

    // =========================
    // PERSISTENCIA
    // =========================
    private void guardarDatos() {
        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream(ARCHIVO))) {

            // Se guardan las colecciones en orden fijo para poder restaurarlas.
            oos.writeObject(libros);
            oos.writeObject(usuarios);
            oos.writeObject(prestamos);

        } catch (IOException e) {
            System.out.println("Error al guardar datos.");
        }
    }

    @SuppressWarnings("unchecked")
    private void cargarDatos() {

        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream(ARCHIVO))) {

            // Se leen en el mismo orden usado en guardarDatos().
            libros = (ArrayList<Libro>) ois.readObject();
            usuarios = (ArrayList<Usuario>) ois.readObject();
            prestamos = (ArrayList<Prestamo>) ois.readObject();

        } catch (Exception e) {
            libros = new ArrayList<>();
            usuarios = new ArrayList<>();
            prestamos = new ArrayList<>();
        }
    }
}
