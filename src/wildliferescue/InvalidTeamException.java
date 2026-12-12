package wildliferescue;

public class InvalidTeamException extends RescueException {
    private static final long serialVersionID = 1L;

    public InvalidTeamException (String message) {
        super(message);
    }
}

