package wildliferescue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;
import org.junit.jupiter.api.Test;

class RescueIncidentTest {

    private RescueIncident newIncident(String location) {
        return new RescueIncident("INC1001", location, true, List.of("Animal carrier"),
                new PublicReporter("Nimal", "0771234567"),
                new Animal(AnimalType.MAMMAL, Condition.INJURED, 1));
    }

    @Test
    void newIncidentStartsAsReportedWithLowPriority() {
        RescueIncident incident = newIncident("Galle Road");
        assertEquals(IncidentStatus.REPORTED, incident.getStatus());
        assertEquals(PriorityLevel.LOW, incident.getPriorityLevel());
        assertNotNull(incident.getReportedTime());
    }

    @Test
    void priorityAndStatusCanBeUpdated() {
        RescueIncident incident = newIncident("Galle Road");
        incident.setPriority(85, PriorityLevel.CRITICAL);
        incident.updateStatus(IncidentStatus.PENDING_ASSIGNMENT);
        assertEquals(85, incident.getPriorityScore());
        assertEquals(PriorityLevel.CRITICAL, incident.getPriorityLevel());
        assertEquals(IncidentStatus.PENDING_ASSIGNMENT, incident.getStatus());
    }

    @Test
    void csvLineAlwaysHasSixteenColumnsEvenWhenTextContainsCommas() {
        String line = newIncident("Galle, Road, Colombo").toCsvLine();
        String[] columns = line.split(",", -1);
        assertEquals(16, columns.length);
        assertEquals("INC1001", columns[0]);
        assertEquals("", columns[15]);                  // no team assigned yet
    }
}