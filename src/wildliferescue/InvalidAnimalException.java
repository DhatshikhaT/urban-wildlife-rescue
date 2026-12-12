package wildliferescue;

public class InvalidAnimalException extends RescueException {
    private static final long serialVersionID = 1L;

    public InvalidAnimalException (String message) {
        super(message);
    }
}
