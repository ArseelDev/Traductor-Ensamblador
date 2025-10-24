package ensamblador;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

public class Ventana extends JFrame {
    private JTextArea areaCodigo;
    private JTextArea areaResultado;
    private JTextArea areaConsola;
    private JButton btnSeleccionarArchivo;
    private JButton btnTraducir;
    private JButton btnGuardar;
    private JFileChooser selectorArchivo;
    private File archivoSeleccionado;

    public Ventana() {
        // === Configuración general ===
        setTitle("Traductor Ensamblador");
        setIconImage(new ImageIcon(getClass().getResource("/Images/h.png")).getImage());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setResizable(true);

        // === Panel superior de botones ===
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panelBotones.setBackground(new Color(35, 38, 41));

        btnSeleccionarArchivo = crearBoton("Seleccionar archivo");
        btnTraducir = crearBoton("Traducir");
        btnGuardar = crearBoton("Guardar");

        panelBotones.add(btnSeleccionarArchivo);
        panelBotones.add(btnTraducir);
        panelBotones.add(btnGuardar);
        add(panelBotones, BorderLayout.NORTH);

        // === Área de código con numeración ===
        areaCodigo = new JTextArea();
        areaCodigo.setFont(new Font("Consolas", Font.PLAIN, 14));
        areaCodigo.setBackground(new Color(250, 250, 250));
        areaCodigo.setForeground(new Color(33, 33, 33));
        areaCodigo.setCaretColor(Color.BLACK);
        areaCodigo.setMargin(new Insets(5, 5, 5, 5));
        areaCodigo.setLineWrap(false);

        //Numeracion numeracion = new Numeracion(areaCodigo);
        JScrollPane scrollCodigo = new JScrollPane(areaCodigo);
        //scrollCodigo.setRowHeaderView(numeracion);
        scrollCodigo.setBorder(BorderFactory.createTitledBorder("Código ASM"));

        // === Área de resultados ===
        areaResultado = new JTextArea();
        areaResultado.setFont(new Font("Consolas", Font.PLAIN, 14));
        areaResultado.setEditable(false);
        areaResultado.setBackground(new Color(245, 245, 245));
        areaResultado.setForeground(new Color(40, 40, 40));
        areaResultado.setMargin(new Insets(5, 5, 5, 5));

        JScrollPane scrollResultado = new JScrollPane(areaResultado);
        scrollResultado.setBorder(BorderFactory.createTitledBorder("Resultado (Hex/Bin)"));

        // === Consola inferior ===
        areaConsola = new JTextArea(5, 20);
        areaConsola.setFont(new Font("Consolas", Font.PLAIN, 13));
        areaConsola.setEditable(false);
        areaConsola.setBackground(new Color(20, 20, 20));
        areaConsola.setForeground(new Color(230, 230, 230));
        areaConsola.setMargin(new Insets(5, 5, 5, 5));

        JScrollPane scrollConsola = new JScrollPane(areaConsola);
        scrollConsola.setBorder(BorderFactory.createTitledBorder("Consola"));

        // === División principal ===
        JSplitPane splitVertical = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scrollCodigo, scrollResultado);
        splitVertical.setResizeWeight(0.6);

        // === División con consola inferior ===
        JSplitPane splitConsola = new JSplitPane(JSplitPane.VERTICAL_SPLIT, splitVertical, scrollConsola);
        splitConsola.setResizeWeight(0.85);

        add(splitConsola, BorderLayout.CENTER);

        // === Configurar selector de archivos ===
        selectorArchivo = new JFileChooser();
        selectorArchivo.setCurrentDirectory(new File("."));
        selectorArchivo.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos ASM", "asm"));

        // === Configurar eventos ===
        configurarEventos();

        setVisible(true);
    }

    // === Crear botón moderno con efecto hover ===
    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setFocusPainted(false);
        boton.setBackground(new Color(60, 63, 65));
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        boton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        boton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                boton.setBackground(new Color(75, 110, 175));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                boton.setBackground(new Color(60, 63, 65));
            }
        });

        return boton;
    }

    // === Configurar eventos de los botones ===
    private void configurarEventos() {
        // Seleccionar archivo
        btnSeleccionarArchivo.addActionListener(e -> {
            int opcion = selectorArchivo.showOpenDialog(this);
            if (opcion == JFileChooser.APPROVE_OPTION) {
                archivoSeleccionado = selectorArchivo.getSelectedFile();
                try (BufferedReader reader = new BufferedReader(new FileReader(archivoSeleccionado))) {
                    areaCodigo.read(reader, null);
                    logConsola("Archivo cargado: " + archivoSeleccionado.getName(), "info");
                } catch (IOException ex) {
                    logConsola("Error al leer el archivo: " + ex.getMessage(), "error");
                }
            }
        });

        // Traducir (YA CORREGIDO)
        btnTraducir.addActionListener(e -> {
            if (areaCodigo.getText().isBlank() && archivoSeleccionado == null) {
                logConsola("⚠ El área de código está vacía.", "warn");
                return;
            }
            try {
                Ensamblador ensamblador = new Ensamblador();
                String resultado;

                // Priorizar texto del editor (permite editar sin depender del archivo)
                if (!areaCodigo.getText().isBlank()) {
                    resultado = ensamblador.traducirTextoDetallado(areaCodigo.getText());
                } else {
                    // Si se traduce desde archivo, también mostrar BIN y HEX
                    resultado = ensamblador.traducirArchivoDetallado(archivoSeleccionado);
                }

                areaResultado.setText(resultado);
                logConsola("✔ Traducción completada correctamente. Líneas generadas: " +
                           (resultado.isEmpty() ? 0 : resultado.split("\\r?\\n").length), "success");
            } catch (Exception ex) {
                logConsola("❌ Error durante la traducción: " + ex.getMessage(), "error");
            }
        });

        // Guardar resultado
        btnGuardar.addActionListener(e -> {
            if (areaResultado.getText().isBlank()) {
                logConsola("⚠ No hay resultado para guardar.", "warn");
                return;
            }
            int opcion = selectorArchivo.showSaveDialog(this);
            if (opcion == JFileChooser.APPROVE_OPTION) {
                File archivo = selectorArchivo.getSelectedFile();
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(archivo + ".hex"))) {
                    areaResultado.write(writer);
                    logConsola("💾 Archivo guardado correctamente: " + archivo.getName() + ".hex", "success");
                } catch (IOException ex) {
                    logConsola("❌ Error al guardar el archivo: " + ex.getMessage(), "error");
                }
            }
        });
    }

    // === Mensajes de consola con colores según tipo ===
    private void logConsola(String mensaje, String tipo) {
        switch (tipo) {
            case "error" -> areaConsola.setForeground(new Color(255, 90, 90));
            case "warn" -> areaConsola.setForeground(new Color(255, 200, 100));
            case "success" -> areaConsola.setForeground(new Color(120, 255, 120));
            default -> areaConsola.setForeground(new Color(230, 230, 230));
        }
        areaConsola.append(mensaje + "\n");
        areaConsola.setCaretPosition(areaConsola.getDocument().getLength());
    }
}
