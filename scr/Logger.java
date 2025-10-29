package scr;

// Archivo: src/Logger.java

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.File; // Necesario para crear directorios

public class Logger {
    private FileWriter fileWriter;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    // 1. ATRIBUTO AÑADIDO: Referencia a la ventana de visualización
    private Window window; 

    /**
     * 2. MÉTODO AÑADIDO: Permite al Simulator pasarle la referencia de la Window.
     */
    public void setWindow(Window window) {
        this.window = window;
    }

    /**
     * Inicializa el Logger, crea el archivo y escribe el primer evento.
     * @param mode El modo de simulación (SEQUENTIAL o CONCURRENT).
     */
    public void initialize(Mode mode) {
        String modeString = mode.toString().toLowerCase(); // "sequential" o "concurrent"
        // Usamos solo parte del timestamp para el nombre del archivo
        String timeStamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HHmmss")); 

        // logs/secuencial/aeron-secuencial-[time].log
        String dirPath = String.format("logs/%s", modeString);
        String logFilePath = String.format("%s/aeron-%s-%s.log", dirPath, modeString, timeStamp);
        
        try {
            // Lógica para crear el directorio si no existe
            File dir = new File(dirPath);
            if (!dir.exists()) {
                dir.mkdirs(); // Crea directorios y subdirectorios necesarios
            }
            
            this.fileWriter = new FileWriter(logFilePath, true); // true para appending
            
            // Escribe el evento de inicio
            logEvent(String.format("Iniciando simulación en modo: %s", modeString));

        } catch (IOException e) {
            System.err.println("Error al inicializar el Logger: " + e.getMessage());
        }
    }

    /**
     * Escribe un evento en el archivo, en la ventana y en la consola.
     * @param message El evento a registrar.
     */
    public void logEvent(String message) {
        if (fileWriter != null) {
            String timestamp = LocalDateTime.now().format(formatter);
            String logLine = String.format("[%s] %s%n", timestamp, message);

            try {
                fileWriter.write(logLine);
                
                // 3. MODIFICACIÓN: Enviar el log a la ventana si está disponible
                if (window != null) {
                    window.appendLog(logLine);
                }
                
                // Imprimir en consola para referencia rápida
                System.out.print(logLine); 
                
            } catch (IOException e) {
                System.err.println("Error al escribir el log: " + e.getMessage());
            }
        }
    }
    
    /**
     * Cierra el archivo de log.
     */
    public void close() {
        // Puedes añadir aquí el evento de "Simulación Finalizada" si lo deseas
        logEvent("Simulación Finalizada. Cerrando registro."); 
        try {
            if (fileWriter != null) {
                fileWriter.close();
            }
        } catch (IOException e) {
            System.err.println("Error al cerrar el Logger: " + e.getMessage());
        }
    }
}