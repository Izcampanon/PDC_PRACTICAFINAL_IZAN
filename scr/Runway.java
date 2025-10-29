package scr;

public class Runway {
    private final String id;
    private boolean isAvailable;

    public Runway(String id) {
        this.id = id;
        this.isAvailable = true; // Inicialmente disponible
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
}
