package scr;

public class Airplane {
    private final String id;
    private final Logger logger;
    private long startTime;
    private ControlTower tower; // Almacenamos la torre para facilitar las llamadas
    
    // ... (Atributos de estado y recursos) ...
    private enum State {
        IN_FLIGHT, REQUESTING_LANDING, LANDED, AT_GATE, REQUESTING_TAKEOFF, TAKING_OFF
    }
    private State currentState;
    
    private Runway assignedRunway;
    private Gate assignedGate;

    public Airplane(String id, Logger logger) {
        this.id = id;
        this.logger = logger;
        this.currentState = State.IN_FLIGHT;
    }

    public String getId() {
        return id;
    }

    /**
     * Inicia el ciclo de operaciones: aterrizaje, puerta, y despegue.
     * @param tower La torre de control para solicitar permisos.
     */
    public void startCycle(ControlTower tower) {
        this.tower = tower; // Guardamos la referencia
        this.startTime = System.currentTimeMillis();
        logger.logEvent(String.format("Avión [%s] INICIA ciclo", id));

        // --- 1. SOLICITUD Y ATERRIZAJE ---
        currentState = State.REQUESTING_LANDING;
        requestLanding();
        
        if (assignedRunway != null) {
            land();
            
            // LÓGICA CLAVE: Liberar Pista de Aterrizaje
            tower.releaseRunway(assignedRunway); // <--- ¡Ajuste! La pista se libera tras aterrizar.
            
            // --- 2. MOVIMIENTO A PUERTA Y EMBARQUE ---
            if (assignedGate != null) {
                moveToGate();
                assignedGate.passengerBoarding(this.id);
                finishAtGate(); // Registra fin en puerta
                
                // --- 3. SOLICITUD Y DESPEGUE ---
                currentState = State.REQUESTING_TAKEOFF;
                requestTakeOff(); // Aquí la torre libera la Puerta asignada

                if (assignedRunway != null) { // Si obtiene permiso de despegue (y pista)
                    takeOff();
                    
                    // LÓGICA CLAVE: Liberar Pista de Despegue
                    tower.releaseRunway(assignedRunway); // <--- ¡Ajuste! La pista se libera tras despegar.
                    
                    inFlight();
                }
            }
        } else {
            // Si no obtuvo recursos para aterrizar, termina el ciclo abruptamente (como pasó con IBE-004)
        }
        
        long duration = System.currentTimeMillis() - startTime;
        logger.logEvent(String.format("Avión [%s] COMPLETÓ ciclo en %d ms", id, duration));
    }

    // Métodos de acción (simplificados)
    
    private void requestLanding() {
        logger.logEvent(String.format("Avión [%s] solicita aterrizaje", id));
        tower.requestLandingAuthorization(this); 
    }
    
    public void setAuthorization(Runway runway, Gate gate) {
        this.assignedRunway = runway;
        this.assignedGate = gate;
    }

    private void land() {
        // Usa assignedRunway. En este punto, la pista está ocupada
        logger.logEvent(String.format("Avión [%s] aterrizó en Pista [%s]", id, assignedRunway.getId())); 
    }

    private void moveToGate() {
        currentState = State.AT_GATE;
        logger.logEvent(String.format("Avión [%s] se desplaza a Puerta [%s]", id, assignedGate.getId()));
    }
    
    private void finishAtGate() {
         logger.logEvent(String.format("Avión [%s] finalizó en Puerta [%s]", id, assignedGate.getId()));
    }

    private void requestTakeOff() {
        logger.logEvent(String.format("Avión [%s] solicita despegue", id));
        tower.requestTakeOffAuthorization(this); // Aquí la torre libera la puerta
    }

    private void takeOff() {
        // Usa assignedRunway. En este punto, la pista está ocupada
        logger.logEvent(String.format("Avión [%s] despegó de Pista [%s]", id, assignedRunway.getId()));
    }

    private void inFlight() {
        currentState = State.IN_FLIGHT;
        logger.logEvent(String.format("Avión [%s] ahora está en vuelo", id));
    }

    public Gate getAssignedGate() {
        return assignedGate;
    }
    
    public Runway getAssignedRunway() {
        return assignedRunway;
    }
}