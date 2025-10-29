package scr;

import java.util.List;
import java.util.ArrayList;
import java.util.Optional;


public class ControlTower {
    private final Logger logger;
    private final List<Runway> runways = new ArrayList<>();
    private final List<Gate> gates = new ArrayList<>();
    
    // ... (Constructor e initializeResources) ...

    public ControlTower(Logger logger) {
        this.logger = logger;
        initializeResources();
    }

    private void initializeResources() {
        // Crear las 3 Pistas (R1, R2, R3)
        runways.add(new Runway("R1"));
        runways.add(new Runway("R2"));
        runways.add(new Runway("R3"));

        // Crear las 5 Puertas (PUE1 a PUE5)
        gates.add(new Gate("PUE1", logger));
        gates.add(new Gate("PUE2", logger));
        gates.add(new Gate("PUE3", logger));
        gates.add(new Gate("PUE4", logger));
        gates.add(new Gate("PUE5", logger));
    }

    /**
     * Procesa la solicitud de aterrizaje: asigna Pista y Puerta si están disponibles.
     */
    public void requestLandingAuthorization(Airplane airplane) {
        Optional<Runway> runway = findAvailableRunway();
        Optional<Gate> gate = findAvailableGate();

        if (runway.isPresent() && gate.isPresent()) {
            // Marcar y asignar recursos
            Runway r = runway.get();
            Gate g = gate.get();
            
            r.setIsAvailable(false); // Pista ocupada para el aterrizaje
            g.setIsAvailable(false); // Puerta ocupada
            
            airplane.setAuthorization(r, g);
            
            logger.logEvent(String.format("Avión [%s] autorizado para aterrizar en Pista [%s]", airplane.getId(), r.getId()));
        } else {
            logger.logEvent(String.format("Avión [%s] NO autorizado para aterrizar: Recursos NO disponibles.", airplane.getId()));
            airplane.setAuthorization(null, null);
        }
    }
    
    /**
     * Procesa la solicitud de despegue: LIBERA LA PUERTA y asigna una Pista.
     */
    public void requestTakeOffAuthorization(Airplane airplane) {
        // 1. LÓGICA CLAVE: Liberar la puerta asignada antes de asignar la pista de despegue
        if (airplane.getAssignedGate() != null) {
            releaseGate(airplane.getAssignedGate()); // <--- ¡Ajuste! La puerta se libera.
        }
        
        // 2. Asignar Pista para el despegue
        Optional<Runway> runway = findAvailableRunway();

        if (runway.isPresent()) {
            Runway r = runway.get();
            r.setIsAvailable(false); // Pista ocupada para el despegue
            
            airplane.setAuthorization(r, null); // Solo se necesita la pista
            
            logger.logEvent(String.format("Avión [%s] autorizado para despegar en Pista [%s]", airplane.getId(), r.getId()));
        } else {
            logger.logEvent(String.format("Avión [%s] NO autorizado para despegar: Pista NO disponible.", airplane.getId()));
            airplane.setAuthorization(null, null);
        }
    }

    // Métodos Auxiliares
    private Optional<Runway> findAvailableRunway() {
        return runways.stream().filter(Runway::isAvailable).findFirst();
    }

    private Optional<Gate> findAvailableGate() {
        return gates.stream().filter(Gate::isAvailable).findFirst();
    }
    
    /**
     * Marca la pista como disponible.
     */
    public void releaseRunway(Runway runway) {
        if (runway != null) {
            runway.setIsAvailable(true);
        }
    }
    
    /**
     * Marca la puerta como disponible.
     */
    public void releaseGate(Gate gate) {
        if (gate != null) {
            gate.setIsAvailable(true);
        }
    }
}