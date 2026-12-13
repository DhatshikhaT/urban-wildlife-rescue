package wildliferescue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class FileManager {
    private static final Logger LOG = Logger.getLogger(FileManager.class.getName());
    private static final String INCIDENT_HEADER = "incidentId,location,immediateDanger,"
            + "specialRequirements,reporterType,reporterName,reporterContact,staffId,animalType,"
            + "condition,count,priorityScore,priorityLevel,status,reportedTime,assignedTeamId";
    private static final String TEAM_HEADER = "teamId,members,animalCategories,rescueSkills,"
            + "equipment,status,maximumIncidents,currentWorkload";

    public FileManager() { }

    public List<RescueTeam> loadTeams(String filePath) throws IOException {
        List<RescueTeam> teams = new ArrayList<>();
        for (String line : readDataLines(filePath)) {
            try {
                teams.add(parseTeam(line));
            } catch (InvalidCsvDataException | InvalidTeamException e) {
                LOG.warning("Skipping bad team row [" + line + "]: " + e.getMessage());
            }
        }
        return teams;
    }

    public void saveTeams(String filePath, List<RescueTeam> teams) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(TEAM_HEADER);
        for (RescueTeam team : teams) {
            lines.add(team.toCsvLine());
        }
        writeSafely(filePath, lines);
    }

    private RescueTeam parseTeam(String line) throws InvalidCsvDataException, InvalidTeamException {
        String[] p = line.split(",", -1);
        if (p.length != 8) {
            throw new InvalidCsvDataException("Expected 8 columns but found " + p.length);
        }
        try {
            Set<AnimalType> types = new HashSet<>();
            for (String t : splitList(p[2])) {
                types.add(AnimalType.valueOf(t.toUpperCase()));
            }
            List<Equipment> gear = new ArrayList<>();
            for (String item : splitList(p[4])) {
                String[] parts = item.split(":", 2);
                if (parts.length != 2) {
                    throw new InvalidCsvDataException("Equipment must look like ID:name");
                }
                gear.add(new Equipment(parts[0].trim(), parts[1].trim()));
            }
            RescueTeam team = new RescueTeam(p[0], splitList(p[1]), types,
                    new HashSet<>(splitList(p[3])), gear, Integer.parseInt(p[6].trim()));
            int workload = Integer.parseInt(p[7].trim());
            for (int i = 0; i < workload; i++) {
                team.incrementWorkload();
            }
            team.setStatus(TeamStatus.valueOf(p[5].trim().toUpperCase()));
            return team;
        } catch (IllegalArgumentException e) {
            throw new InvalidCsvDataException("Invalid value: " + e.getMessage());
        }
    }

    public List<RescueIncident> loadIncidents(String filePath, List<RescueTeam> teams)
            throws IOException {
        List<RescueIncident> incidents = new ArrayList<>();
        for (String line : readDataLines(filePath)) {
            try {
                incidents.add(parseIncident(line, teams));
            } catch (InvalidCsvDataException e) {
                LOG.warning("Skipping bad incident row [" + line + "]: " + e.getMessage());
            }
        }
        return incidents;
    }

    public void saveIncidents(String filePath, List<RescueIncident> incidents) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(INCIDENT_HEADER);
        for (RescueIncident incident : incidents) {
            lines.add(incident.toCsvLine());
        }
        writeSafely(filePath, lines);
    }

    private RescueIncident parseIncident(String line, List<RescueTeam> teams)
            throws InvalidCsvDataException {
        String[] p = line.split(",", -1);
        if (p.length != 16) {
            throw new InvalidCsvDataException("Expected 16 columns but found " + p.length);
        }
        try {
            if (p[1].isBlank()) {
                throw new InvalidCsvDataException("Location is missing");
            }
            if (!p[2].equals("true") && !p[2].equals("false")) {
                throw new InvalidCsvDataException("immediateDanger must be true or false");
            }
            Reporter reporter;
            if (p[4].equalsIgnoreCase("STAFF")) {
                reporter = new StaffReporter(p[5], p[6], p[7]);
            } else if (p[4].equalsIgnoreCase("PUBLIC")) {
                reporter = new PublicReporter(p[5], p[6]);
            } else {
                throw new InvalidCsvDataException("Unknown reporter type " + p[4]);
            }
            Animal animal = new Animal(AnimalType.valueOf(p[8].trim().toUpperCase()),
                    Condition.valueOf(p[9].trim().toUpperCase()), Integer.parseInt(p[10].trim()));
            RescueIncident incident = new RescueIncident(p[0], p[1], Boolean.parseBoolean(p[2]),
                    splitList(p[3]), reporter, animal, LocalDateTime.parse(p[14].trim()));
            incident.setPriority(Integer.parseInt(p[11].trim()),
                    PriorityLevel.valueOf(p[12].trim().toUpperCase()));
            incident.updateStatus(IncidentStatus.valueOf(p[13].trim().toUpperCase()));
            if (!p[15].isBlank()) {
                incident.assignTeam(findTeam(teams, p[15].trim()));
            }
            return incident;
        } catch (IllegalArgumentException | DateTimeException e) {
            throw new InvalidCsvDataException("Invalid value: " + e.getMessage());
        }
    }

    private RescueTeam findTeam(List<RescueTeam> teams, String teamId) throws InvalidCsvDataException {
        for (RescueTeam team : teams) {
            if (team.getTeamId().equals(teamId)) {
                return team;
            }
        }
        throw new InvalidCsvDataException("Unknown team " + teamId);
    }


    public void generateReport(String filePath, List<RescueIncident> incidents) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("URBAN WILDLIFE RESCUE REPORT - " + LocalDateTime.now().withNano(0));
        addSection(lines, "COMPLETED INCIDENTS", incidents, IncidentStatus.COMPLETED);
        addSection(lines, "PENDING INCIDENTS", incidents, IncidentStatus.PENDING_ASSIGNMENT);
        writeSafely(filePath, lines);
    }

    private void addSection(List<String> lines, String title, List<RescueIncident> all,
                            IncidentStatus wanted) {
        lines.add("");
        lines.add(title);
        int count = 0;
        for (RescueIncident i : all) {
            if (i.getStatus() == wanted) {
                String team;
                if(i.getAssignedTeam() == null) {
                    team = "-";
                } else {
                    team = i.getAssignedTeam().getTeamId();
                }
                lines.add(i.getIncidentId() + " | " + i.getLocation() + " | "
                        + i.getPriorityLevel() + " | team " + team);
                count++;
            }
        }
        lines.add("Total: " + count);
    }
    private List<String> readDataLines(String filePath) throws IOException {
        List<String> all = Files.readAllLines(Paths.get(filePath));
        List<String> data = new ArrayList<>();
        for (int i = 1; i < all.size(); i++) {          // line 0 is the header
            if (!all.get(i).isBlank()) {
                data.add(all.get(i));
            }
        }
        return data;
    }

    private void writeSafely(String filePath, List<String> lines) throws IOException {
        Path target = Paths.get(filePath);
        if (target.toAbsolutePath().getParent() != null) {
            Files.createDirectories(target.toAbsolutePath().getParent());
        }
        Path temp = Paths.get(filePath + ".tmp");
        Files.write(temp, lines);
        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
    }

    private List<String> splitList(String text) {
        if (text == null || text.isBlank()) {
            return new ArrayList<>();
        }
        return Arrays.stream(text.split(";")).map(String::trim)
                .filter(s -> !s.isEmpty()).collect(Collectors.toList());
    }
}
