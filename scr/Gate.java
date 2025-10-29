package scr;

public class Gate {
    private final String id;
    private boolean isAvailable;
    private final Logger logger;

    public Gate(String id, Logger logger) {
        this.id = id;
        this.isAvailable = true; // Inicialmente disponible
        this.logger = logger;
    }

    public String getId() {
        return id;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setIsAvailable(boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    /**
     * Simula el proceso de embarque de pasajeros y lo registra.
     * @param airplaneId El ID del avión en la puerta.
     */
    public void passengerBoarding(String airplaneId) {
        // En una simulación real, esto tomaría tiempo (sleep)
        logger.logEvent(String.format("Pasajeros se montan en Avión [%s]", airplaneId)); // [cite: 53]
    }
}
