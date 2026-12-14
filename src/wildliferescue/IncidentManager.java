package wildliferescue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;
import java.util.LinkedHashMap;
import java.util.Map;

public class IncidentManager {
    private static final Logger LOG = Logger.getLogger(IncidentManager.class.getName());
    private static final String INCIDENT_FILE = "data/incidents.csv";
    private static final String TEAM_FILE = "data/teams.csv";
    private static final AtomicInteger idCounter = new AtomicInteger(1000);

    private final List<RescueIncident> incidents = new ArrayList<>();
    private final List<RescueTeam> teams = new ArrayList<>();
    private final PriorityCalculator calculator;
    private final TeamMatcher matcher;
    private final FileManager fileManager;

    public IncidentManager(PriorityCalculator calculator, TeamMatcher matcher, FileManager fileManager) {
        this.calculator = calculator;
        this.matcher = matcher;
        this.fileManager = fileManager;
    }
    public synchronized void loadData() throws IOException {
        teams.clear();
        teams.addAll(fileManager.loadTeams(TEAM_FILE));
        incidents.clear();
        incidents.addAll(fileManager.loadIncidents(INCIDENT_FILE, teams));
        for (RescueIncident incident : incidents) {
            try {
                int number = Integer.parseInt(incident.getIncidentId().replace("INC", ""));
                idCounter.accumulateAndGet(number, Math::max);
            } catch (NumberFormatException e) {
            }
        }
    }

    public synchronized List<RescueIncident> getIncidents() {
        List<RescueIncident> copy = new ArrayList<>(incidents);
        copy.sort(Comparator.comparing(RescueIncident::getPriorityLevel)
                .thenComparing(RescueIncident::getReportedTime));
        return copy;
    }

    public synchronized List<RescueTeam> getTeams() {
        return new ArrayList<>(teams);
    }

    public synchronized List<RescueIncident> getIncidentsByStatus(IncidentStatus status) {
        List<RescueIncident> result = new ArrayList<>();
        for (RescueIncident incident : getIncidents()) {
            if (incident.getStatus() == status) {
                result.add(incident);
            }
        }
        return result;
    }

    public synchronized RescueIncident findIncident(String incidentId) throws IncidentNotFoundException {
        for (RescueIncident incident : incidents) {
            if (incident.getIncidentId().equalsIgnoreCase(incidentId.trim())) {
                return incident;
            }
        }
        throw new IncidentNotFoundException("No incident found with ID " + incidentId);
    }
    public synchronized RescueIncident reportIncident(String location, boolean immediateDanger,
                                                      List<String> specialRequirements, Reporter reporter, Animal animal)
            throws InvalidAnimalException, MissingLocationException, IOException {
        validateDetails(location, animal, reporter);
        String id = generateIncidentId();
        int score = calculator.calculate(animal, immediateDanger, location);
        PriorityLevel level = calculator.classify(score);
        RescueIncident incident = new RescueIncident(id, location.trim(), immediateDanger,
                specialRequirements, reporter, animal);
        incident.setPriority(score, level);
        incidents.add(incident);
        try {
            fileManager.saveIncidents(INCIDENT_FILE, incidents);
        } catch (IOException e) {
            incidents.remove(incident);
            throw e;
        }
        return incident;
    }

    public synchronized void registerTeam(RescueTeam team) throws DuplicateTeamIdException, IOException {
        for (RescueTeam existing : teams) {
            if (existing.getTeamId().equalsIgnoreCase(team.getTeamId())) {
                throw new DuplicateTeamIdException("Team ID " + team.getTeamId() + " is already in use");
            }
        }
        teams.add(team);
        try {
            fileManager.saveTeams(TEAM_FILE, teams);
        } catch (IOException e) {
            teams.remove(team);
            throw e;
        }
    }


    public synchronized List<RescueTeam> searchAvailableTeams(RescueIncident incident) throws IOException {
        List<RescueTeam> matches = matcher.findSuitableTeams(incident, teams);
        if (matches.isEmpty()) {
            markPending(incident);
        }
        return matches;
    }

    public synchronized void markPending(RescueIncident incident) throws IOException {
        incident.updateStatus(IncidentStatus.PENDING_ASSIGNMENT);
        fileManager.saveIncidents(INCIDENT_FILE, incidents);
    }

    public synchronized void assignTeam(RescueIncident incident, RescueTeam team)
            throws TeamUnavailableException, IOException {
        if (!team.isAvailable()) {
            throw new TeamUnavailableException("Team " + team.getTeamId() + " is no longer available");
        }
        for (String required : incident.getSpecialRequirements()) {
            if (!team.hasEquipment(required)) {
                throw new TeamUnavailableException("Team " + team.getTeamId()
                        + " does not have the required equipment: " + required);
            }
        }
        IncidentStatus oldStatus = incident.getStatus();
        RescueTeam oldTeam = incident.getAssignedTeam();
        TeamStatus oldTeamStatus = team.getStatus();
        incident.assignTeam(team);
        incident.updateStatus(IncidentStatus.ASSIGNED);
        team.incrementWorkload();
        try {
            fileManager.saveIncidents(INCIDENT_FILE, incidents);
            fileManager.saveTeams(TEAM_FILE, teams);
        } catch (IOException e) {
            incident.assignTeam(oldTeam);
            incident.updateStatus(oldStatus);
            team.decrementWorkload();
            team.setStatus(oldTeamStatus);
            throw e;
        }
    }


    public synchronized void updateStatus(String incidentId, IncidentStatus status)
            throws IncidentNotFoundException, IOException {
        RescueIncident incident = findIncident(incidentId);
        if (status == IncidentStatus.COMPLETED && incident.getStatus() != IncidentStatus.ASSIGNED) {
            throw new IncidentNotFoundException("Incident " + incidentId + " is not assigned yet");
        }
        incident.updateStatus(status);
        RescueTeam team = incident.getAssignedTeam();
        if (status == IncidentStatus.COMPLETED && team != null) {
            team.decrementWorkload();
            team.setStatus(TeamStatus.AVAILABLE);
        }
        fileManager.saveIncidents(INCIDENT_FILE, incidents);
        fileManager.saveTeams(TEAM_FILE, teams);
    }

    public synchronized void generateReport(String filePath) throws IOException {
        List<RescueIncident> forReport = new ArrayList<>(getIncidentsByStatus(IncidentStatus.COMPLETED));
        forReport.addAll(getIncidentsByStatus(IncidentStatus.PENDING_ASSIGNMENT));
        fileManager.generateReport(filePath, forReport);
    }


    public void processReportsConcurrently(List<RescueIncident> reports)
            throws IOException, InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(4);
        List<Future<?>> tasks = new ArrayList<>();
        for (RescueIncident report : reports) {
            tasks.add(pool.submit(() -> {
                int score = calculator.calculate(report.getAnimal(), report.isImmediateDanger(),
                        report.getLocation());
                report.setPriority(score, calculator.classify(score));
            }));
        }
        for (Future<?> task : tasks) {
            try {
                task.get();
            } catch (ExecutionException e) {
                LOG.warning("A priority calculation failed: " + e.getMessage());
            }
        }
        pool.shutdown();
        synchronized (this) {
            for (RescueIncident report : reports) {
                try {
                    findIncident(report.getIncidentId());
                    LOG.warning("Duplicate incident ID skipped: " + report.getIncidentId());
                } catch (IncidentNotFoundException e) {
                    incidents.add(report);
                }
            }
            fileManager.saveIncidents(INCIDENT_FILE, incidents);
        }
    }

    private void validateDetails(String location, Animal animal, Reporter reporter)
            throws InvalidAnimalException, MissingLocationException {
        if (location == null || location.isBlank()) {
            throw new MissingLocationException("Location is required");
        }
        if (animal == null || animal.getAnimalType() == null) {
            throw new InvalidAnimalException("Animal type is invalid");
        }
        if (reporter == null || reporter.getContactNumber() == null
                || reporter.getContactNumber().isBlank()) {
            throw new IllegalArgumentException("Reporter contact details are required");
        }
    }

    private String generateIncidentId() {
        return "INC" + idCounter.incrementAndGet();
    }

    public synchronized Map<String, List<RescueTeam>> searchPendingIncidentsConcurrently()
            throws InterruptedException {
        List<RescueIncident> pending = getIncidentsByStatus(IncidentStatus.PENDING_ASSIGNMENT);
        ExecutorService pool = Executors.newFixedThreadPool(4);
        Map<String, Future<List<RescueTeam>>> searches = new LinkedHashMap<>();
        for (RescueIncident incident : pending) {
            searches.put(incident.getIncidentId(),
                    pool.submit(() -> matcher.findSuitableTeams(incident, teams)));
        }
        Map<String, List<RescueTeam>> results = new LinkedHashMap<>();
        for (Map.Entry<String, Future<List<RescueTeam>>> entry : searches.entrySet()) {
            try {
                results.put(entry.getKey(), entry.getValue().get());
            } catch (ExecutionException e) {
                LOG.warning("Team search failed for " + entry.getKey() + ": " + e.getMessage());
            }
        }
        pool.shutdown();
        return results;
    }
}

