package wildliferescue;

public class TeamUnavailableException extends RescueException {
    private static final long serialVersionID = 1L;

    public TeamUnavailableException (String message) {
        super(message);
    }
}
