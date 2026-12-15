package wildliferescue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class Main {
    private static final Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        IncidentManager manager = new IncidentManager(new PriorityCalculator(), new TeamMatcher(),
                new FileManager());
        RescueCoordinator coordinator = new RescueCoordinator("S001", "Coordinator", manager);
        try {
            manager.loadData();
        } catch (IOException e) {
            System.out.println("Could not read the data files: " + e.getMessage());
            return;
        }
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("=== Urban Wildlife Rescue ===");
            System.out.println();
            System.out.println("1. Report Incident");
            System.out.println("2. View Incidents");
            System.out.println("3. Register Rescue Team");
            System.out.println("4. Assign Rescue Team");
            System.out.println("5. Update Incident Status");
            System.out.println("6. Generate Rescue Report");
            System.out.println("7. Concurrency");
            System.out.println("8. Search Pending Incidents");
            System.out.println("Press 0 to Exit");
            System.out.println();
            int choice = askInt("Choose: ", 0, 8);
            try {
                switch (choice) {
                    case 1 -> reportIncident(manager);
                    case 2 -> viewIncidents(coordinator);
                    case 3 -> registerTeam(coordinator);
                    case 4 -> assignTeam(manager, coordinator);
                    case 5 -> completeIncident(manager);
                    case 6 -> {
                        System.out.println();
                        System.out.println("***** 6. Generate Rescue Report *****");
                        System.out.println();
                        coordinator.generateReport("data/report.txt");
                        System.out.println("Report saved to data/report.txt");
                    }
                    case 7 -> concurrencyDemo(manager);
                    case 8 -> searchPending(manager);
                    default -> running = false;
                }
            } catch (RescueException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("File problem: " + e.getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        System.out.println("Thank you for visiting! We appreiate your time. Have a great day!");
    }

    private static void reportIncident(IncidentManager manager)
            throws RescueException, IOException {
        System.out.println();
        System.out.println("***** 1. Report Incident *****");
        System.out.println();
        String location = ask("Location: ");
        boolean danger = askInt("Immediate danger? " + "Press 1 - Yes | Press 2 - No \n" +
                "Choose Number: ", 1, 2) == 1;
        AnimalType type = AnimalType.values()[askInt("... Animal ...\n " +
                "Press 1 - Bird | Press 2 - Reptile | Press 3 - Mammal \n" +
                "Choose Number: ", 1, 3) - 1];
        Condition condition = Condition.values()[askInt("... Condition ...\n " +
                "Press 1 - Injured | Press 2 - Trapped | Press 3 - Displaced | Press 4 - Abandoned \n" +
                "Choose Number: ", 1, 4) - 1];
        int count = askInt("Number of animals: ", 1, 500);
        String requirements = ask("Special requirements: ");
        List<String> special = requirements.equals("-") ? new ArrayList<>() : splitComma(requirements);
        String name = ask("Your name: ");
        String contact = ask("Contact number: ");
        Reporter reporter;
        if (askInt("... Reporter ...\n " +
                "Press 1 - Public | Press 2 - Staff \n" +
                "Choose Number: ", 1, 2) == 2) {
            reporter = new StaffReporter(name, contact, ask("Staff ID: "));
        } else {
            reporter = new PublicReporter(name, contact);
        }
        RescueIncident incident = manager.reportIncident(location, danger, special, reporter,
                new Animal(type, condition, count));
        System.out.println("Incident Saved Successfully. ID " + incident.getIncidentId() + ", Priority "
                + incident.getPriorityLevel() + " (Score " + incident.getPriorityScore() + ")");
    }

    private static void viewIncidents(RescueCoordinator coordinator) {
        System.out.println();
        System.out.println("***** View Incident *****");
        System.out.println();
        List<RescueIncident> list = coordinator.viewIncidents();
        if (list.isEmpty()) {
            System.out.println("No Incidents Recorded Yet");
            return;
        }
        for (RescueIncident i : list) {
            String team = i.getAssignedTeam() == null ? "-" : i.getAssignedTeam().getTeamId();
            System.out.println(i.getIncidentId() + " | " + i.getPriorityLevel() + " | "
                    + i.getStatus() + " | team " + team + " | " + i.getLocation());
        }
    }

    private static void registerTeam(RescueCoordinator coordinator)
            throws RescueException, IOException {
        System.out.println();
        System.out.println("***** 3. Register rescue Team *****");
        System.out.println();
        String id = ask("Team ID: ");
        List<String> members = splitComma(ask("Members: "));
        Set<AnimalType> types = new HashSet<>();
        for (String t : splitComma(ask("Animal categories (BIRD, REPTILE, MAMMAL): "))) {
            types.add(AnimalType.valueOf(t.toUpperCase()));
        }
        Set<String> skills = new HashSet<>(splitComma(ask("Rescue skills: ")));
        List<Equipment> gear = new ArrayList<>();
        int number = 1;
        for (String item : splitComma(ask("Equipment names: "))) {
            gear.add(new Equipment(id + "-E" + number++, item));
        }
        int max = askInt("Maximum simultaneous incidents: ", 1, 50);
        coordinator.registerTeam(id, members, types, skills, gear, max);
        System.out.println("Team Registered Successfully");
    }

    private static void assignTeam(IncidentManager manager, RescueCoordinator coordinator)
            throws RescueException, IOException {
        System.out.println();
        System.out.println("***** 4. Assign Rescue Team *****");
        System.out.println();
        viewIncidents(coordinator);
        System.out.println();
        RescueIncident incident = manager.findIncident(ask("Incident ID to Assign: "));
        if (incident.getStatus() != IncidentStatus.REPORTED
                && incident.getStatus() != IncidentStatus.PENDING_ASSIGNMENT) {
            System.out.println("This Incident is already " + incident.getStatus());
            return;
        }
        List<RescueTeam> matches = coordinator.searchTeams(incident);
        if (matches.isEmpty()) {
            System.out.println("No suitable team found. Incident Marked Pending Assignment.");
            return;
        }
        for (int i = 0; i < matches.size(); i++) {
            RescueTeam t = matches.get(i);
            System.out.println((i + 1) + " " + t.getTeamId() + " workload " + t.getCurrentWorkload()
                    + "/" + t.getMaximumIncidents());
        }
        RescueTeam chosen = matches.get(askInt("Select a Team: ", 1, matches.size()) - 1);
        coordinator.assignTeam(incident, chosen);
        System.out.println("Team " + chosen.getTeamId() + " assigned to " + incident.getIncidentId());
    }

    private static void completeIncident(IncidentManager manager) throws RescueException, IOException {
        System.out.println();
        System.out.println("***** 5. Update Incident Status *****");
        System.out.println();
        String id = ask("Incident ID: ");
        manager.updateStatus(id, IncidentStatus.COMPLETED);
        System.out.println("Incident Marked Completed and Team Released");
    }

    private static void concurrencyDemo(IncidentManager manager) throws IOException, InterruptedException {
        System.out.println();
        System.out.println("***** 7. Concurrency *****");
        System.out.println();
        List<RescueIncident> reports = new ArrayList<>();
        long stamp = System.currentTimeMillis() % 100000;
        for (int i = 1; i <= 5; i++) {
            reports.add(new RescueIncident("DEMO" + stamp + i, "Demo road " + i, i % 2 == 0,
                    new ArrayList<>(), new PublicReporter("Demo", "0770000000"),
                    new Animal(AnimalType.values()[i % 3], Condition.values()[i % 4], i)));
        }
        manager.processReportsConcurrently(reports);
        for (RescueIncident r : reports) {
            System.out.println(r.getIncidentId() + " -> " + r.getPriorityLevel() + " ("
                    + r.getPriorityScore() + ")");
        }
    }

    private static void searchPending(IncidentManager manager) throws InterruptedException {
        System.out.println();
        System.out.println("***** 8. Search Teams for Pending Incidents *****");
        System.out.println();
        var results = manager.searchPendingIncidentsConcurrently();
        if (results.isEmpty()) {
            System.out.println("No Pending Incidents");
        }
        results.forEach((id, teams) -> System.out.println(id + " -> " + teams.size()
                + " suitable team(s)"));
    }

    private static String ask(String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = in.nextLine().trim();
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("This Value cannot be Empty.");
        }
    }

    private static int askInt(String prompt, int min, int max) {
        while (true) {
            try {
                int value = Integer.parseInt(ask(prompt));
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException e) {

            }
            System.out.println("Please enter a number from " + min + " to " + max + ".");
        }
    }

    private static List<String> splitComma(String text) {
        List<String> result = new ArrayList<>();
        for (String part : Arrays.asList(text.split(","))) {
            if (!part.trim().isEmpty()) {
                result.add(part.trim());
            }
        }
        return result;
    }
}
