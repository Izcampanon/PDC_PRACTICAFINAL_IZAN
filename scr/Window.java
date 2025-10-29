package scr;

// Archivo: src/Window.java

import javax.swing.*;
import java.awt.*;

public class Window extends JFrame {
    
    // El área de texto donde se mostrará el log
    private final JTextArea logArea;

    /**
     * Constructor de la ventana.
     * @param title El título que aparecerá en la ventana.
     */
    public Window(String title) {
        super(title);
        
        // --- 1. Inicialización de Componentes ---
        // Creamos un área de texto de 30 filas por 80 columnas
        this.logArea = new JTextArea(30, 80);
        this.logArea.setEditable(false); // No permitir que el usuario escriba en el log
        this.logArea.setFont(new Font("Monospaced", Font.PLAIN, 12)); // Fuente para logs
        
        // Agregamos el área de texto a un panel desplazable
        JScrollPane scrollPane = new JScrollPane(logArea);
        
        // --- 2. Configuración de la Ventana (JFrame) ---
        // Usamos un layout simple de borde
        this.setLayout(new BorderLayout());
        this.add(scrollPane, BorderLayout.CENTER);
        
        // Configuración de cierre y visualización
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.pack(); // Ajusta el tamaño de la ventana a los componentes
        this.setLocationRelativeTo(null); // Centra la ventana en la pantalla
        this.setVisible(true); // Hace visible la ventana
    }
    
    /**
     * Método para añadir una nueva línea de log al área de texto.
     * Se usa SwingUtilities.invokeLater para asegurar que la actualización de la UI
     * se haga en el hilo de eventos de Swing, lo cual es fundamental
     * especialmente cuando se pase al modo CONCURRENT.
     * * @param line La línea completa del log, incluyendo timestamp.
     */
    public void appendLog(String line) {
        // Ejecuta la actualización de la UI de forma segura
        SwingUtilities.invokeLater(() -> {
            logArea.append(line);
            // Auto-scroll automático al final del texto
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    // No es necesario un método main en esta clase, ya que se iniciará desde Simulator.java
}