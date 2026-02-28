package com.mycompany.mainbiblioteca;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Interfaz principal del sistema.
 * Orquesta eventos de UI y delega reglas de negocio a Biblioteca.
 */
public class BibliotecaGUI extends JFrame {

    private final Biblioteca biblioteca = new Biblioteca();
    private JTable tabla;
    private DefaultTableModel modelo;
    private JLabel lblImagen;
    private JLabel lblTitulo;
    private JLabel lblAutor;
    private JLabel lblDisponibles;
    private String vistaActual = "";

    private JButton btnEliminarLibro;
    private JButton btnEliminarUsuario;
    private JButton btnCambiarImagen;

    public BibliotecaGUI() {

        setTitle("Sistema Biblioteca");
        setSize(1100, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout());
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cerrarSesion();
            }
        });

        JPanel lateral = new JPanel(new GridLayout(15, 1, 5, 5));
        lateral.setPreferredSize(new Dimension(220, 0));
        add(lateral, BorderLayout.WEST);

        modelo = new DefaultTableModel();
        tabla = new JTable(modelo);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel panelDerecho = new JPanel(new BorderLayout());
        panelDerecho.setPreferredSize(new Dimension(250, 0));
        panelDerecho.setBorder(BorderFactory.createTitledBorder("Detalle del Libro"));

        JPanel panelInfo = new JPanel();
        panelInfo.setLayout(new BoxLayout(panelInfo, BoxLayout.Y_AXIS));

        lblTitulo = new JLabel("Titulo: ");
        lblAutor = new JLabel("Autor: ");
        lblDisponibles = new JLabel("Disponibles: ");

        lblImagen = new JLabel();
        lblImagen.setHorizontalAlignment(JLabel.CENTER);
        lblImagen.setPreferredSize(new Dimension(200, 220));

        panelInfo.add(lblImagen);
        panelInfo.add(Box.createVerticalStrut(10));
        panelInfo.add(lblTitulo);
        panelInfo.add(lblAutor);
        panelInfo.add(lblDisponibles);

        panelDerecho.add(panelInfo, BorderLayout.NORTH);
        add(panelDerecho, BorderLayout.EAST);

        JButton btnAgregarLibro = new JButton("Agregar Libro");
        JButton btnAgregarUsuario = new JButton("Agregar Usuario");
        JButton btnPrestar = new JButton("Prestar Libro");
        JButton btnDevolver = new JButton("Devolver Libro");
        JButton btnVerLibros = new JButton("Ver Libros");
        JButton btnVerUsuarios = new JButton("Ver Usuarios");
        JButton btnVerPrestamos = new JButton("Ver Prestamos");
        JButton btnCerrarSesion = new JButton("Cerrar Sesion");

        btnEliminarLibro = new JButton("Eliminar Libro");
        btnEliminarUsuario = new JButton("Eliminar Usuario");
        btnCambiarImagen = new JButton("Cambiar Imagen");

        btnEliminarLibro.setEnabled(false);
        btnEliminarUsuario.setEnabled(false);
        btnCambiarImagen.setVisible(false);

        lateral.add(btnAgregarLibro);
        lateral.add(btnAgregarUsuario);
        lateral.add(btnPrestar);
        lateral.add(btnDevolver);
        lateral.add(btnVerLibros);
        lateral.add(btnVerUsuarios);
        lateral.add(btnVerPrestamos);
        lateral.add(btnEliminarLibro);
        lateral.add(btnEliminarUsuario);
        lateral.add(btnCambiarImagen);
        lateral.add(btnCerrarSesion);

        btnAgregarLibro.addActionListener(e -> {
            String titulo = JOptionPane.showInputDialog("Titulo:");
            if (titulo == null || titulo.trim().isEmpty()) {
                return;
            }

            String autor = JOptionPane.showInputDialog("Autor:");
            if (autor == null || autor.trim().isEmpty()) {
                return;
            }

            String cantidadStr = JOptionPane.showInputDialog("Cantidad:");
            if (cantidadStr == null || cantidadStr.trim().isEmpty()) {
                return;
            }

            int cantidad;
            try {
                cantidad = Integer.parseInt(cantidadStr);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Cantidad invalida");
                return;
            }

            String resultado = biblioteca.registrarLibro(
                    new Libro(titulo.trim(), autor.trim(), cantidad, null));
            JOptionPane.showMessageDialog(this, resultado);
            refrescarVistaActual();
        });

        btnAgregarUsuario.addActionListener(e -> {
            String nombre = JOptionPane.showInputDialog("Nombre:");
            if (nombre == null || nombre.trim().isEmpty()) {
                return;
            }

            String id = JOptionPane.showInputDialog("ID:");
            if (id == null || id.trim().isEmpty()) {
                return;
            }

            String resultado = biblioteca.registrarUsuario(
                    new Usuario(nombre.trim(), id.trim()));
            JOptionPane.showMessageDialog(this, resultado);
            refrescarVistaActual();
        });

        btnPrestar.addActionListener(e -> {
            String titulo = JOptionPane.showInputDialog("Titulo del libro:");
            if (titulo == null || titulo.trim().isEmpty()) {
                return;
            }

            String id = JOptionPane.showInputDialog("ID usuario:");
            if (id == null || id.trim().isEmpty()) {
                return;
            }

            String resultado = biblioteca.prestarLibro(titulo.trim(), id.trim());
            JOptionPane.showMessageDialog(this, resultado);
            refrescarVistaActual();
        });

        btnDevolver.addActionListener(e -> {
            String titulo = JOptionPane.showInputDialog("Titulo del libro:");
            if (titulo == null || titulo.trim().isEmpty()) {
                return;
            }

            String id = JOptionPane.showInputDialog("ID usuario:");
            if (id == null || id.trim().isEmpty()) {
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Confirmar devolucion?",
                    "Confirmar",
                    JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            String resultado = biblioteca.devolverLibro(titulo.trim(), id.trim());
            JOptionPane.showMessageDialog(this, resultado);
            refrescarVistaActual();
        });

        btnEliminarLibro.addActionListener(e -> {
            if (!"LIBROS".equals(vistaActual)) {
                JOptionPane.showMessageDialog(this, "Debes estar en la vista de libros.");
                return;
            }

            int fila = tabla.getSelectedRow();
            if (fila < 0) {
                JOptionPane.showMessageDialog(this, "Selecciona un libro.");
                return;
            }

            String titulo = String.valueOf(modelo.getValueAt(fila, 0));
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Eliminar libro '" + titulo + "'?",
                    "Confirmar",
                    JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            String resultado = biblioteca.eliminarLibro(titulo);
            JOptionPane.showMessageDialog(this, resultado);
            actualizarTablaLibros();
        });

        btnEliminarUsuario.addActionListener(e -> {
            if (!"USUARIOS".equals(vistaActual)) {
                JOptionPane.showMessageDialog(this, "Debes estar en la vista de usuarios.");
                return;
            }

            int fila = tabla.getSelectedRow();
            if (fila < 0) {
                JOptionPane.showMessageDialog(this, "Selecciona un usuario.");
                return;
            }

            String idUsuario = String.valueOf(modelo.getValueAt(fila, 1));
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Eliminar usuario con ID '" + idUsuario + "'?",
                    "Confirmar",
                    JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            String resultado = biblioteca.eliminarUsuario(idUsuario);
            JOptionPane.showMessageDialog(this, resultado);
            actualizarTablaUsuarios();
        });

        btnCambiarImagen.addActionListener(e -> {
            if (!"LIBROS".equals(vistaActual)) {
                JOptionPane.showMessageDialog(this, "Debes estar en la vista de libros.");
                return;
            }

            int fila = tabla.getSelectedRow();
            if (fila < 0) {
                JOptionPane.showMessageDialog(this, "Selecciona un libro.");
                return;
            }

            String titulo = String.valueOf(modelo.getValueAt(fila, 0));
            JFileChooser fileChooser = new JFileChooser();
            int resultado = fileChooser.showOpenDialog(this);
            if (resultado != JFileChooser.APPROVE_OPTION) {
                return;
            }

            String nuevaRuta = fileChooser.getSelectedFile().getAbsolutePath();
            String mensaje = biblioteca.actualizarImagenLibro(titulo, nuevaRuta);
            JOptionPane.showMessageDialog(this, mensaje);
            actualizarTablaLibros();
            seleccionarLibroPorTitulo(titulo);
        });

        btnVerLibros.addActionListener(e -> actualizarTablaLibros());
        btnVerUsuarios.addActionListener(e -> actualizarTablaUsuarios());
        btnVerPrestamos.addActionListener(e -> actualizarTablaPrestamos());
        btnCerrarSesion.addActionListener(e -> cerrarSesion());

        // Actualiza estado de botones y panel derecho segun la seleccion actual.
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }

            int fila = tabla.getSelectedRow();
            btnEliminarLibro.setEnabled(false);
            btnEliminarUsuario.setEnabled(false);
            btnCambiarImagen.setVisible(false);

            if (fila < 0) {
                limpiarDetalleLibro();
                return;
            }

            if ("LIBROS".equals(vistaActual)) {
                btnEliminarLibro.setEnabled(true);
                btnCambiarImagen.setVisible(true);

                String titulo = String.valueOf(modelo.getValueAt(fila, 0));
                Libro libro = biblioteca.buscarLibro(titulo);
                mostrarDetalleLibro(libro);
                return;
            }

            if ("USUARIOS".equals(vistaActual)) {
                btnEliminarUsuario.setEnabled(true);
            }

            limpiarDetalleLibro();
        });

        actualizarTablaLibros();
    }

    private void actualizarTablaLibros() {
        // Vista de catalogo: habilita operaciones sobre libros.
        vistaActual = "LIBROS";
        modelo.setRowCount(0);
        modelo.setColumnIdentifiers(new String[]{"Titulo", "Autor", "Disponibles"});

        for (Libro l : biblioteca.getLibros()) {
            modelo.addRow(new Object[]{
                    l.getTitulo(),
                    l.getAutor(),
                    l.getCantidadDisponible()
            });
        }

        tabla.clearSelection();
        btnEliminarLibro.setEnabled(false);
        btnEliminarUsuario.setEnabled(false);
        btnCambiarImagen.setVisible(false);
        limpiarDetalleLibro();
    }

    private void actualizarTablaUsuarios() {
        // Vista de usuarios: permite eliminacion solo de usuarios.
        vistaActual = "USUARIOS";
        modelo.setRowCount(0);
        modelo.setColumnIdentifiers(new String[]{"Nombre", "ID", "Prestados"});

        for (Usuario u : biblioteca.getUsuarios()) {
            modelo.addRow(new Object[]{
                    u.getNombre(),
                    u.getId(),
                    u.getLibrosPrestados()
            });
        }

        tabla.clearSelection();
        btnEliminarLibro.setEnabled(false);
        btnEliminarUsuario.setEnabled(false);
        btnCambiarImagen.setVisible(false);
        limpiarDetalleLibro();
    }

    private void actualizarTablaPrestamos() {
        // Vista informativa de prestamos activos.
        vistaActual = "PRESTAMOS";
        modelo.setRowCount(0);
        modelo.setColumnIdentifiers(new String[]{"ID", "Libro", "Usuario", "Prestado", "Devuelve"});

        for (Prestamo p : biblioteca.getPrestamos()) {
            modelo.addRow(new Object[]{
                    p.getIdPrestamo(),
                    p.getLibro().getTitulo(),
                    p.getUsuario().getNombre(),
                    p.getFechaPrestamo(),
                    p.getFechaDevolucion()
            });
        }

        tabla.clearSelection();
        btnEliminarLibro.setEnabled(false);
        btnEliminarUsuario.setEnabled(false);
        btnCambiarImagen.setVisible(false);
        limpiarDetalleLibro();
    }

    private void refrescarVistaActual() {
        // Re-renderiza la tabla despues de cada operacion.
        if ("LIBROS".equals(vistaActual)) {
            actualizarTablaLibros();
            return;
        }
        if ("USUARIOS".equals(vistaActual)) {
            actualizarTablaUsuarios();
            return;
        }
        if ("PRESTAMOS".equals(vistaActual)) {
            actualizarTablaPrestamos();
        }
    }

    private void mostrarDetalleLibro(Libro libro) {
        if (libro == null) {
            limpiarDetalleLibro();
            return;
        }

        lblTitulo.setText("Titulo: " + libro.getTitulo());
        lblAutor.setText("Autor: " + libro.getAutor());
        lblDisponibles.setText("Disponibles: " + libro.getCantidadDisponible());

        if (libro.getRutaImagen() == null || libro.getRutaImagen().trim().isEmpty()) {
            lblImagen.setIcon(null);
            return;
        }

        ImageIcon icon = new ImageIcon(libro.getRutaImagen());
        Image img = icon.getImage().getScaledInstance(180, 220, Image.SCALE_SMOOTH);
        lblImagen.setIcon(new ImageIcon(img));
    }

    private void limpiarDetalleLibro() {
        lblTitulo.setText("Titulo: ");
        lblAutor.setText("Autor: ");
        lblDisponibles.setText("Disponibles: ");
        lblImagen.setIcon(null);
    }

    private void seleccionarLibroPorTitulo(String titulo) {
        for (int i = 0; i < modelo.getRowCount(); i++) {
            if (titulo.equals(String.valueOf(modelo.getValueAt(i, 0)))) {
                tabla.setRowSelectionInterval(i, i);
                return;
            }
        }
    }

    private void cerrarSesion() {
        // Genera reporte antes de cerrar para no perder trazabilidad.
        biblioteca.generarReporteSesion();
        dispose();
        new LoginGUI().setVisible(true);
    }
}
