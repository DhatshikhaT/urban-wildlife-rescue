package wildliferescue;

public class DuplicateTeamIdException extends RescueException {
    private static final long serialVersionID = 1L;

    public DuplicateTeamIdException (String message) {
        super(message);
    }
}
