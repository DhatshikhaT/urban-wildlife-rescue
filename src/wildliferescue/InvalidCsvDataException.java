package wildliferescue;

public class InvalidCsvDataException extends RescueException {
    private static final long serialVersionID = 1L;

    public InvalidCsvDataException (String message) {
        super(message);
    }
}