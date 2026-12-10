package wildliferescue;

public interface CsvRecord {
    String toCsvLine();

    static String clean(String text) {
        if (text == null) {
            return "";
        } else {
            return text.replace(",", " "). replace("\n", " ").trim();
        }
    }
}
