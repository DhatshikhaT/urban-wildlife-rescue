package wildliferescue;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ReporterTest {

    @Test
    void publicReporterReportsItsType() {
        Reporter reporter = new PublicReporter("Nimal", "0771234567");
        assertEquals("PUBLIC", reporter.getReporterType());
        assertEquals("Nimal", reporter.getName());
    }

    @Test
    void staffReporterReportsItsTypeAndStaffId() {
        StaffReporter reporter = new StaffReporter("Kamal", "0712345678", "S014");
        assertEquals("STAFF", reporter.getReporterType());
        assertEquals("S014", reporter.getStaffId());
    }

    @Test
    void polymorphismCallsTheSubclassVersion() {
        Reporter[] reporters = {new PublicReporter("A", "1"), new StaffReporter("B", "2", "S1")};
        assertEquals("PUBLIC", reporters[0].getReporterType());
        assertEquals("STAFF", reporters[1].getReporterType());
    }

    @Test
    void contactNumberCanBeChanged() {
        Reporter reporter = new PublicReporter("Nimal", "0771234567");
        reporter.setContactNumber("0700000000");
        assertEquals("0700000000", reporter.getContactNumber());
    }

    @Test
    void cleanRemovesCommasAndLineBreaks() {
        assertEquals("Galle  Road", CsvRecord.clean("Galle, Road"));
        assertEquals("two lines", CsvRecord.clean("two\nlines"));
        assertEquals("", CsvRecord.clean(null));
    }
}