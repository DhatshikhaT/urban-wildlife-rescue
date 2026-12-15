# Urban Wildlife Rescue Coordination System

A Java console application that helps a wildlife rescue organization receive reports of injured, trapped, displaced or abandoned animals, decide which incident is most urgent, and assign the most suitable rescue team.

## What the system does

- Report an incident with animal type, condition, location, number of animals, immediate danger, special requirements and reporter contact details. A unique incident ID is generated and a priority is calculated automatically.
- View incidents ordered by priority (Critical first), with status and assigned team.
- Register rescue teams with members, animal categories, skills, equipment and a maximum number of simultaneous incidents.
- Assign a team: the system lists suitable teams (lightest workload first). If none is suitable, the incident is marked Pending Assignment.
- Complete an incident: the assigned team is released for new work.
- Generate a report of completed and pending incidents.
- Concurrency: priorities of many reports are calculated in parallel, and teams for all pending incidents are searched in parallel.
- File handling: all data is stored in CSV files, loaded at start-up and saved after every change. Invalid rows are skipped and logged.

## Requirements
- Java JDK 17 or later (developed and tested with JDK 26.0.1).
- IntelliJ IDEA (recommended) or any terminal with `javac` and `java`.
- JUnit 5 is needed only to run the unit tests (IntelliJ adds it for you).

## Project structure
```
urban-wildlife-rescue/
├── src/wildliferescue/      Java source code (package wildliferescue)
├── test/wildliferescue/     JUnit 5 unit tests
├── data/
│   ├── teams.csv            rescue teams (input and output)
│   ├── incidents.csv        incidents (input and output)
│   └── report.txt           created when a report is generated
├── test-data/               deliberately broken CSV files for testing
└── README.md
```
## Classes
| Class	                                                                     | Purpose                                                                              |
|----------------------------------------------------------------------------|--------------------------------------------------------------------------------------|
| `Main`                                                                     | 	Console menu and input validation                                                   |
| `RescueCoordinator`                                                        | Coordinator actions, working through the manager                                     |
| `IncidentManager`                                                          | Central class: holds the data, applies the rules, uses the helpers. Thread-safe.     |
| `PriorityCalculator`                                                       | Calculates the priority score and level                                              |
| `TeamMatcher`	                                                             | Finds suitable teams for an incident                                                 |
| `FileManager`	                                                             | Reads and writes the CSV files and the report                                        |
| `RescueIncident`, `RescueTeam`, `Animal`, `Equipment`	                     | Data classes                                                                         |                                                                                       
| `Reporter` (abstract), `PublicReporter`, `StaffReporter`	                  | Reporter hierarchy                                                                   |                                                                              
| `CsvRecord` (interface)                                                    | 	Implemented by incidents and teams so they can be saved as CSV lines                |                           
| `AnimalType`, `Condition`, `PriorityLevel`, `IncidentStatus`, `TeamStatus` | 	Enumerations                                                                        |                                                                                  
| `RescueException` and subclasses                                           | 	Custom exceptions (invalid team, duplicate team ID, incident not found, and others) | 
## How to run
### In IntelliJ IDEA
1. Open the project folder (`urban-wildlife-rescue`).
2. Make sure `src` is marked as Sources Root and a JDK 17 or later is selected (File → Project Structure).
3. Right-click `Main` and choose Run 'Main.main()'.
4.The program must start from the project root so it finds the `data/` folder.

## Using the program
```
=== Urban Wildlife Rescue ===
1 Report incident   
2 View incidents   
3 Register team
4 Assign team       
5 Complete incident  
6 Generate report
7 Concurrency 
8 Search pending incidents  
0 for Exit
```
|Option	| What it does                                                                                                                   |
|---|--------------------------------------------------------------------------------------------------------------------------------|
|1	| Asks for the incident details and reporter, then shows the new ID and priority                                                 |
|2	| Lists all incidents: ID, priority, status, team, location                                                                      |
|3	| Registers a new team (team ID must be unique)                                                                                  |
|4	| Shows the incidents, asks for an incident ID, lists suitable teams, and assigns the one you choose                             |                            | 
|5	| Marks an assigned incident as Completed and frees its team                                                                     |
|6	| Writes `data/report.txt` with completed and pending incidents                                                                  |
|7	| Creates five demo reports and calculates their priorities in parallel threads (the demo incidents are saved in `incidents.csv`) |
|8	| Searches teams for every pending incident in parallel and shows how many teams suit each                                       | 
|0	| Saves nothing extra and exits (data is already saved after each change)                                                        | 

Every question is validated. An empty answer or an out-of-range number is rejected and the question is repeated.

**Example session**
```
Choose: 1
Location: Galle Road Colombo 03
Immediate danger? 1 Yes  2 No: 1
Animal 1 Bird 2 Reptile 3 Mammal: 3
Condition 1 Injured 2 Trapped 3 Displaced 4 Abandoned: 1
Number of animals: 1
Special requirements (comma separated, or - for none): Animal carrier
Your name: Test User
Contact number: 0771234567
Reporter 1 Public  2 Staff: 1
Incident saved. ID INC1006, priority CRITICAL (score 85)
```
## Business rules
### Priority score (maximum 100)
|Factor| Points                                                      |
|---|-------------------------------------------------------------|
|Condition | Injured 30, Trapped 25, Abandoned 15, Displaced 10          |
|Immediate danger | +30                                                         |
|Number of animals | +5 per animal, maximum +20                                  |
|Risky location (the text contains road, highway, river, rooftop or construction)| +20                                                         |

|Score| 	Priority |
|---|-----------|
|75 and above	| Critical  |
|50 to 74	| High      |
|30 to 49	| Medium    |
|Below 30	| Low       |
### Team matching
A team is suggested only if it is available (status Available and workload below its maximum), handles the animal type, and has every special requirement as equipment (names are matched ignoring case). Suitable teams are listed with the lightest workload first. When a team's workload reaches its maximum it becomes Assigned and is not offered again until an incident is completed.

## Data files
Files are in the `data/` folder. The first line of each file is a header and must stay.

**teams.csv**
```
teamId,members,animalCategories,rescueSkills,equipment,status,maximumIncidents,currentWorkload
T001,Amal;Kasun,BIRD;MAMMAL,Climbing;First aid,E1:Climbing rope;E2:Animal carrier,AVAILABLE,2,0
```
**incidents.csv**
```
incidentId,location,immediateDanger,specialRequirements,reporterType,reporterName,reporterContact,staffId,animalType,condition,count,priorityScore,priorityLevel,status,reportedTime,assignedTeamId
INC1001,Galle Road Colombo 03,true,Animal carrier,PUBLIC,Nimal Perera,0771234567,,MAMMAL,INJURED,1,85,CRITICAL,REPORTED,2026-12-08T10:15:00,
```
Rules for editing by hand:
- Never put a comma inside a value. Use `;` between list items (members, skills, equipment, special requirements).
- Equipment is written as `ID:name`, for example `E2:Animal carrier`.
- Allowed values: animal type `BIRD, REPTILE, MAMMAL`; condition `INJURED, TRAPPED, DISPLACED, ABANDONED`; team status `AVAILABLE, ASSIGNED, UNAVAILABLE`; incident status `REPORTED, PENDING_ASSIGNMENT, ASSIGNED, COMPLETED`.
- Dates use the format `2026-12-08T10:15:00`.
- The program rewrites both files after every change and drops rows it cannot read. Keep a backup before editing by hand.

### Error handling
- A bad row is skipped and a `WARNING: Skipping bad ... row` message names the reason. The remaining rows still load.
- A missing data file stops the program with "Could not read the data files".
- Files are saved by writing a temporary file first and then replacing the original, so a failed save cannot destroy existing data.

### Testing
Unit tests (JUnit 5)
37 automated tests in seven classes (`AnimalTest`, `ReporterTest`, `PriorityCalculatorTest`, `RescueTeamTest`, `TeamMatcherTest`, `RescueIncidentTest`, `FileManagerTest`). The file tests use a temporary folder, so your `data/` files are never changed.
In IntelliJ:
1. Mark the `test` folder as Test Sources Root.
2. If `@Test` is underlined, press Alt+Enter → Add 'JUnit5.x' to classpath.
3. Right-click the `test` folder and choose Run 'All Tests'.

### Manual tests
Use the clean files in `data/` and follow the test cases in the project report. The folder `test-data/` holds `incidents_with_errors.csv` and `teams_with_errors.csv` for the file integrity tests. Copy one over the matching file in `data/` (after making a backup), run the program, and read the warnings.

## Troubleshooting
|Problem|	Cause and fix|
|---|---|
|"Could not read the data files"|	Run from the project root, and check that `data/teams.csv` and `data/incidents.csv` exist|
|Many `Skipping bad row` warnings|	The CSV contains invalid rows. Restore the clean files, or fix the rows named in the warnings|
|`@Test` is red in IntelliJ	|Press Alt+Enter and add JUnit 5 to the classpath|
|"package wildliferescue does not exist"|	`src` is not marked as Sources Root|
|Class file version error on another computer|	Build with a target of Java 17 or 21 (Settings → Build → Compiler → Java Compiler)|

## Known limitations
- Console interface only.
- Priority uses simple fixed rules, and teams are not matched on rescue skills or distance.
- Data is stored in CSV files rather than a database, and there is no login.
- One lock protects the shared data, which is safe but limits true parallelism.

## Technologies
Java, IntelliJ IDEA, JUnit 5, Git and GitHub, Visual Paradigm (UML diagrams).