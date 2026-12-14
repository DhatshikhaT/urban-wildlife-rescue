package wildliferescue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FileManagerTest {
    private final FileManager fileManager = new FileManager();
    private Path folder;

    @BeforeEach
    void createTemporaryFolder() throws IOException {
        folder = Files.createTempDirectory("wildlife-test");   // a fresh folder for each test
    }

    private String path(String name) {
        return folder.resolve(name).toString();
    }

    private RescueTeam team(String id) throws InvalidTeamException {
        return new RescueTeam(id, List.of("Amal", "Kasun"),
                Set.of(AnimalType.BIRD, AnimalType.MAMMAL), Set.of("Climbing"),
                List.of(new Equipment("E1", "Climbing rope")), 2);
    }

    @Test
    void teamsSurviveSaveAndLoad() throws Exception {
        RescueTeam original = team("T001");
        original.incrementWorkload();
        fileManager.saveTeams(path("teams.csv"), List.of(original));

        List<RescueTeam> loaded = fileManager.loadTeams(path("teams.csv"));

        assertEquals(1, loaded.size());
        RescueTeam copy = loaded.get(0);
        assertEquals("T001", copy.getTeamId());
        assertEquals("T001", copy.getTeamId());
        assertEquals(1, copy.getCurrentWorkload());
        assertEquals(Set.of(AnimalType.BIRD, AnimalType.MAMMAL), copy.getAnimalCategoreies());
        assertTrue(copy.hasEquipment("Climbing rope"));
        assertEquals(TeamStatus.AVAILABLE, copy.getStatus());
    }

    @Test
    void incidentsSurviveSaveAndLoadAndRelinkTheirTeam() throws Exception {
        RescueTeam team = team("T001");
        RescueIncident original = new RescueIncident("INC1001", "Galle Road", true,
                List.of("Animal carrier"), new StaffReporter("Kamal", "0712345678", "S014"),
                new Animal(AnimalType.MAMMAL, Condition.INJURED, 2));
        original.setPriority(85, PriorityLevel.CRITICAL);
        original.assignTeam(team);
        original.updateStatus(IncidentStatus.ASSIGNED);
        fileManager.saveIncidents(path("incidents.csv"), List.of(original));

        List<RescueIncident> loaded = fileManager.loadIncidents(path("incidents.csv"), List.of(team));

        assertEquals(1, loaded.size());
        RescueIncident copy = loaded.get(0);
        assertEquals("INC1001", copy.getIncidentId());
        assertEquals("Galle Road", copy.getLocation());
        assertTrue(copy.isImmediateDanger());
        assertEquals(List.of("Animal carrier"), copy.getSpecialRequirements());
        assertEquals(85, copy.getPriorityScore());
        assertEquals(PriorityLevel.CRITICAL, copy.getPriorityLevel());
        assertEquals(IncidentStatus.ASSIGNED, copy.getStatus());
        assertEquals(original.getReportedTime(), copy.getReportedTime());
        assertEquals("T001", copy.getAssignedTeam().getTeamId());
        assertEquals("STAFF", copy.getReporter().getReporterType());
        assertEquals("S014", ((StaffReporter) copy.getReporter()).getStaffId());
        assertEquals(AnimalType.MAMMAL, copy.getAnimal().getAnimalType());
        assertEquals(2, copy.getAnimal().getCount());
    }

    @Test
    void badIncidentRowsAreSkippedAndGoodRowsAreKept() throws Exception {
        Files.write(folder.resolve("incidents.csv"), List.of(
                "header line is ignored",
                "INC1001,Galle Road,true,Animal carrier,PUBLIC,Nimal,0771234567,,MAMMAL,INJURED,1,85,CRITICAL,REPORTED,2026-12-08T10:15:00,",
                "INC2002,Park Street,maybe,",
                "INC2005,Main Street,false,,PUBLIC,Unknown Animal,0773333333,,FISH,INJURED,1,40,MEDIUM,REPORTED,2026-12-08T10:30:00,",
                "INC2007,,false,,PUBLIC,No Location,0775555555,,BIRD,INJURED,1,40,MEDIUM,REPORTED,2026-12-08T10:40:00,"));

        List<RescueIncident> loaded = fileManager.loadIncidents(path("incidents.csv"), List.of());

        assertEquals(1, loaded.size());
        assertEquals("INC1001", loaded.get(0).getIncidentId());
    }

    @Test
    void badTeamRowsAreSkippedAndGoodRowsAreKept() throws Exception {
        Files.write(folder.resolve("teams.csv"), List.of(
                "header line is ignored",
                "T101,Amal;Kasun,BIRD;MAMMAL,Climbing,E1:Climbing rope,AVAILABLE,2,0",
                "T102,Nadee,REPTILE,Handling,E3:Snake tongs,AVAILABLE,0,0",
                ",Ruwan,MAMMAL,Capture,E4:Animal carrier,AVAILABLE,2,0",
                "T104,Sam,DRAGON,Capture,E4:Animal carrier,AVAILABLE,2,0"));

        List<RescueTeam> loaded = fileManager.loadTeams(path("teams.csv"));

        assertEquals(1, loaded.size());
        assertEquals("T101", loaded.get(0).getTeamId());
    }

    @Test
    void missingFileThrowsIOException() {
        assertThrows(IOException.class, () -> fileManager.loadTeams(path("nothing.csv")));
        assertThrows(IOException.class, () -> fileManager.loadIncidents(path("nothing.csv"), List.of()));
    }

    @Test
    void savingLeavesNoTemporaryFileBehind() throws Exception {
        fileManager.saveTeams(path("teams.csv"), List.of(team("T001")));
        assertTrue(Files.exists(folder.resolve("teams.csv")));
        assertFalse(Files.exists(folder.resolve("teams.csv.tmp")));
    }

    @Test
    void reportListsCompletedAndPendingIncidentsInTheirOwnSections() throws Exception {
        RescueIncident done = new RescueIncident("INC1", "Galle Road", false, List.of(),
                new PublicReporter("A", "1"), new Animal(AnimalType.BIRD, Condition.INJURED, 1));
        done.updateStatus(IncidentStatus.COMPLETED);
        RescueIncident waiting = new RescueIncident("INC2", "Marina", false, List.of(),
                new PublicReporter("B", "2"), new Animal(AnimalType.MAMMAL, Condition.TRAPPED, 1));
        waiting.updateStatus(IncidentStatus.PENDING_ASSIGNMENT);

        fileManager.generateReport(path("report.txt"), List.of(done, waiting));
        String text = Files.readString(folder.resolve("report.txt"));

        int completedSection = text.indexOf("COMPLETED INCIDENTS");
        int pendingSection = text.indexOf("PENDING INCIDENTS");
        assertTrue(completedSection >= 0 && pendingSection > completedSection);
        assertTrue(text.indexOf("INC1") > completedSection && text.indexOf("INC1") < pendingSection);
        assertTrue(text.indexOf("INC2") > pendingSection);
    }
}