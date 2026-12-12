package wildliferescue;

public class MissingLocationException extends RescueException {
    private static final long serialVersionID = 1L;

    public MissingLocationException (String message) {
        super(message);
    }
}

