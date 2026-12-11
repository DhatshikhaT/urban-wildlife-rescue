package wildliferescue;

public abstract class Reporter {
    private final String name;
    private String contactNumber;

    protected Reporter (String name, String contactNumber) {
        this.name = name;
        this.contactNumber = contactNumber;
    }

    public String getName() {
        return name;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public abstract String getReporterType();
}
