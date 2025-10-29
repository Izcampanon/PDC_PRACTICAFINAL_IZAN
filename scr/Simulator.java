package scr;



import java.util.ArrayList;
import java.util.List;
// Importar las clases desde el directorio src
// Nota: Si usas packages, ajusta los imports (ej. import com.aeron.Window;)

public class Simulator {

    // 1. Recursos Principales
    private final Logger logger;
    private final Window window;
    private final ControlTower tower;
    private final List<Airplane> airplanes = new ArrayList<>();
    
    // Total de aviones activos según la especificación
    private static final int ACTIVE_AIRPLANES = 20;

    public Simulator() {
        // Inicializar la ventana y el logger primero
        this.window = new Window("AERON Airport Simulator - Modo Secuencial");
        this.logger = new Logger();
        
        // Vincular el Logger con la Window
        this.logger.setWindow(this.window);
        
        // Inicializar la Torre de Control, pasándole el Logger
        this.tower = new ControlTower(this.logger);

        // Inicializar las 20 instancias de Airplane (20 AVIONES ACTIVOS) [cite: 44]
        for (int i = 1; i <= ACTIVE_AIRPLANES; i++) {
            // Generar IDs de avión (ej. IBE-001 a IBE-020)
            String id = String.format("IBE-%03d", i); 
            airplanes.add(new Airplane(id, this.logger));
        }
    }

    /**
     * Ejecuta la simulación completa en modo secuencial.
     */
    public void run() {
        // 1. Inicializar el Logger en modo SEQUENTIAL
        logger.initialize(Mode.SEQUENTIAL);
        
        // 2. Ejecutar el ciclo COMPLETO de cada avión de forma secuencial
        // Cada avión inicia, aterriza, usa puerta, despega, y finaliza, antes de que el siguiente empiece.
        for (Airplane plane : airplanes) {
            System.out.println("\n--- INICIANDO CICLO DE " + plane.getId() + " ---");
            plane.startCycle(tower);
            System.out.println("--- CICLO DE " + plane.getId() + " COMPLETADO ---\n");
            
            // Pausa opcional para una mejor visualización en modo secuencial
            try {
                Thread.sleep(500); // 500ms de pausa entre aviones
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        // 3. Finalizar la simulación
        logger.close();
        System.out.println("\n--- SIMULACIÓN SECUENCIAL FINALIZADA ---");
    }

    public static void main(String[] args) {
        // Ejecutar la inicialización y la simulación
        Simulator simulator = new Simulator();
        simulator.run();
    }
}
