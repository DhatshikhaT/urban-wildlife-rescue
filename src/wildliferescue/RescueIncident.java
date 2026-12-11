package wildliferescue;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RescueIncident implements CsvRecord {
    private final String incidentId;
    private final String location;
    private final boolean immediateDanger;
    private final List<String> specialRequirements;
    private int priorityScore;
    private PriorityLevel priorityLevel;
    private IncidentStatus status;
    private final LocalDateTime reportedTime;
    private final Reporter reporter;
    private final Animal animal;
    private RescueTeam assignedTeam;

    public RescueIncident(String incidentId, String location, boolean immediateDanger,
                          List<String> specialRequirements, Reporter reporter, Animal animal){
        this(incidentId, location, immediateDanger, specialRequirements, reporter, animal, LocalDateTime.now());
    }

    public RescueIncident(String incidentId, String location, boolean immediateDanger,
                          List<String> specialRequirements, Reporter reporter, Animal animal,
                          LocalDateTime reportedTime) {
        this.incidentId = incidentId;
        this.location = location;
        this.immediateDanger = immediateDanger;

        if (specialRequirements == null) {
            this. specialRequirements = new ArrayList<>();
        } else {
            this.specialRequirements = new ArrayList<>(specialRequirements);
        }

        this.reporter = reporter;
        this.animal = animal;
        this.reportedTime = reportedTime;
        this.status = IncidentStatus.REPORTED;
        this.priorityLevel = PriorityLevel.LOW;
    }

    public String getIncidentId() {
        return incidentId;
    }

    public String getLocation() {
        return location;
    }

    public boolean isImmediateDanger() {
        return immediateDanger;
    }

    public List<String> getSpecialRequirements() {
        return new ArrayList<>(specialRequirements);
    }

    public int getPriorityScore() {
        return priorityScore;
    }

    public PriorityLevel getPriorityLevel() {
        return priorityLevel;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public LocalDateTime getReportedTime() {
        return reportedTime;
    }

    public Reporter getReporter() {
        return reporter;
    }

    public Animal getAnimal() {
        return animal;
    }

    public RescueTeam getAssignedTeam() {
        return assignedTeam;
    }

    public void setPriority(int score, PriorityLevel level) {
        this.priorityScore = score;
        this.priorityLevel = level;
    }

    public void assignTeam (RescueTeam team) {
        this. assignedTeam = team;
    }

    public void updateStatus (IncidentStatus status) {
        this. status = status;
    }

    @Override
    public String toCsvLine() {
        String staffId;
        if (reporter instanceof StaffReporter) {
            staffId = ((StaffReporter) reporter).getStaffId();
        } else {
            staffId = "";
        }

        String teamId;
        if (assignedTeam == null) {
            teamId = "";
        } else {
            teamId = assignedTeam.getTeamId();
        }

        return String.join(",",
                incidentId,
                CsvRecord.clean(location),
                String.valueOf(immediateDanger),
                CsvRecord.clean(String.join(";", specialRequirements)),
                reporter.getReporterType(),
                CsvRecord.clean(reporter.getName()),
                CsvRecord.clean(reporter.getContactNumber()),
                CsvRecord.clean(staffId),
                animal.getAnimalType().name(),
                animal.getCondition().name(),
                String.valueOf(animal.getCount()),
                String.valueOf(priorityScore),
                priorityLevel.name(),
                status.name(),
                reportedTime.toString(),
                teamId);
    }
}
