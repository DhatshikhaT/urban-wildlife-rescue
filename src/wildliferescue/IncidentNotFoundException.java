package wildliferescue;

public class IncidentNotFoundException extends RescueException {
    private static final long serialVersionID = 1L;

    public IncidentNotFoundException (String message) {
        super(message);
    }
}
