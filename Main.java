import java.io.*;
import java.util.*;

public class Main {
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            banner("MAIN MENU");

            printLine("  [1]  New Investigation");
            printLine("  [2]  How to Play");
            printLine("  [3]  Completed Cases");
            printLine("  [4]  Exit");

            int ch = input("  Enter your choice: ");

            switch (ch) {
                case 1: startGame(); break;
                case 2: rules(); break;
                case 3: viewCases(); break;
                case 4:
                    printLine("Thank you for playing CLUEX!");
                    return;
                default:
                    error("Invalid choice! Please try again.");
            }
        }
    }

    // ---------- OUTPUT FORMATTING ----------

    static void printLine(String message) {
        System.out.println(message);
        System.out.println();
    }

    static void banner(String title) {
        System.out.println();
        printLine("==================================================");
        printLine("                       CLUEX");
        printLine("              MYSTERY INVESTIGATION");
        printLine("==================================================");
        printLine("                  " + title);
    }

    static void section(String title) {
        System.out.println();
        printLine("--------------------------------------------------");
        printLine("  " + title);
    }

    static void line() {
        printLine("--------------------------------------------------");
    }

    static void success(String message) {
        printLine("  [SUCCESS] " + message);
    }

    static void error(String message) {
        printLine("  [ERROR] " + message);
    }

    static void info(String message) {
        printLine("  [INFO] " + message);
    }

    static int input(String msg) {
        System.out.print(msg);

        try {
            int value = Integer.parseInt(sc.nextLine());
            System.out.println();
            return value;
        } catch (Exception e) {
            System.out.println("\n");
            return -1;
        }
    }

    static String readLine(String msg) {
        System.out.print(msg);
        String value = sc.nextLine();
        System.out.println();
        return value;
    }

    // ---------- GAME FLOW ----------

    static void startGame() {
        ArrayList<Player> players = new ArrayList<>();

        section("PLAYER SETUP");
        printLine("  [1]  Single Player");
        printLine("  [2]  Multiplayer");

        int mode = input("  Select game mode: ");

        if (mode != 1 && mode != 2) {
            error("Invalid choice!");
            return;
        }

        int count = mode == 1 ? 1 : 2;

        for (int i = 0; i < count; i++) {
            String name = readLine(
                "  Enter Player " + (i + 1) + " Name: "
            );

            players.add(new Player(name));
        }

        ArrayList<MysteryCase> cases = createCases();

        section("SELECT YOUR MYSTERY");

        for (int i = 0; i < cases.size(); i++) {
            printLine("  [" + (i + 1) + "]  " +
                      cases.get(i).title);
        }

        int choice = input("  Select a case: ");

        if (choice < 1 || choice > cases.size()) {
            error("Invalid case selection!");
            return;
        }

        MysteryCase c = cases.get(choice - 1);

        banner("CASE FILE");

        printLine("  CASE      : " + c.title);
        printLine("  LOCATION  : " + c.location);

        section("CASE DESCRIPTION");
        printLine("  " + c.story);

        info("Your investigation begins now...");

        HashSet<String> investigated = new HashSet<>();

        investigate(c, investigated);
        collectEvidence(c, players, investigated);
        notebook(c);

        if (graphSearch(c)) {
            accuse(c, players);
        } else {
            banner("INVESTIGATION FAILED");

            error("All 3 clue-connection attempts used!");

            printLine("  CASE UNSOLVED!");

            revealSolution(c);
            saveCase(c, players, false);
        }
    }

    // ---------- CASE DATA ----------

    static ArrayList<MysteryCase> createCases() {
        ArrayList<MysteryCase> list = new ArrayList<>();

        MysteryCase a = new MysteryCase(
            "The Midnight Murder",
            "Blackwood Mansion",
            "Richard Blackwood was found dead in his study."
        );

        a.addSuspect("Alex Morgan", "Business partner",
                     "Had a financial dispute with Richard.");

        a.addSuspect("James Wilson", "Caretaker",
                     "Had access to the study.");

        a.addSuspect("Emily Blackwood", "Daughter",
                     "Had an inheritance dispute.");

        a.addEvidence("E1", "Torn Contract", "Alex Morgan");
        a.addEvidence("E2", "Threatening Letter", "Alex Morgan");
        a.addEvidence("E3", "Broken Watch", "James Wilson");
        a.addEvidence("E4", "Missing Key", "James Wilson");
        a.addEvidence("E5", "Old Photograph", "Emily Blackwood");
        a.addEvidence("E6", "Unsent Letter", "Emily Blackwood");

        a.required.addAll(Arrays.asList("E3", "E4"));
        a.connect("Broken Watch", "Missing Key");

        list.add(a);

        MysteryCase b = new MysteryCase(
            "The Missing Diamond",
            "Royal Heritage Museum",
            "The famous Royal Blue Diamond has disappeared."
        );

        b.addSuspect("Daniel Reed", "Security Guard",
                     "Was responsible for museum security.");

        b.addSuspect("Sophia Carter", "Curator",
                     "Had access to the diamond collection.");

        b.addSuspect("Oliver Smith", "Visitor",
                     "Was seen near the display.");

        b.addEvidence("E1", "Security Log", "Daniel Reed");
        b.addEvidence("E2", "Patrol Report", "Daniel Reed");
        b.addEvidence("E3", "Duplicate Key", "Sophia Carter");
        b.addEvidence("E4", "Cleaning Cloth", "Sophia Carter");
        b.addEvidence("E5", "Event Ticket", "Oliver Smith");
        b.addEvidence("E6", "Photograph", "Oliver Smith");

        b.required.addAll(Arrays.asList("E3", "E4"));
        b.connect("Duplicate Key", "Cleaning Cloth");

        list.add(b);

        return list;
    }

    // ---------- SUSPECT INVESTIGATION ----------

    static void investigate(MysteryCase c,
                            HashSet<String> investigated) {

        while (true) {
            section("SUSPECT INVESTIGATION");

            for (int i = 0; i < c.suspects.size(); i++) {
                printLine("  [" + (i + 1) + "]  " +
                          c.suspects.get(i).name);
            }

            printLine("  [0]  Continue to Evidence Collection");

            int ch = input("  Select a suspect to investigate: ");

            if (ch == 0)
                break;

            if (ch < 1 || ch > c.suspects.size()) {
                error("Invalid choice!");
                continue;
            }

            Suspect s = c.suspects.get(ch - 1);

            section("SUSPECT PROFILE");

            printLine("  Name    : " + s.name);
            printLine("  Role    : " + s.role);
            printLine("  History : " + s.history);

            if (investigated.add(s.name)) {
                success("Suspect investigated!");
            } else {
                info("This suspect has already been investigated.");
            }
        }
    }

    // ---------- EVIDENCE COLLECTION ----------

    static void collectEvidence(MysteryCase c,
                                ArrayList<Player> players,
                                HashSet<String> investigated) {

        section("EVIDENCE COLLECTION");

        if (investigated.isEmpty()) {
            info("Investigate a suspect first!");
            return;
        }

        int turn = 0;

        while (true) {
            section("AVAILABLE EVIDENCE");

            boolean available = false;

            for (Evidence e : c.evidence) {
                if (!e.collected && investigated.contains(e.owner)) {
                    printLine(String.format("  %-5s | %s",
                                             e.id, e.name));
                    available = true;
                }
            }

            if (!available) {
                info("No more evidence available.");
            }

            printLine("  [0]  Finish collecting");
            printLine("  Current Turn: " + players.get(turn).name);

            String id = readLine(
                "  Enter Evidence ID: "
            ).toUpperCase();

            if (id.equals("0"))
                break;

            Evidence found = null;

            for (Evidence e : c.evidence) {
                if (e.id.equals(id))
                    found = e;
            }

            if (found == null || found.collected ||
                !investigated.contains(found.owner)) {

                error("Invalid, locked or already collected!");
                continue;
            }

            found.collected = true;

            success("Evidence collected: " + found.name);

            turn = (turn + 1) % players.size();
        }
    }

    // ---------- EVIDENCE NOTEBOOK ----------

    static void notebook(MysteryCase c) {
        banner("EVIDENCE NOTEBOOK");

        boolean found = false;

        for (Evidence e : c.evidence) {
            if (e.collected) {
                printLine(String.format("  %-5s | %s",
                                        e.id, e.name));
                found = true;
            }
        }

        if (!found) {
            info("No evidence collected.");
        }
    }

    // ---------- GRAPH SEARCH USING BFS ----------

    static boolean graphSearch(MysteryCase c) {
        banner("CLUE CONNECTION - BFS");

        int chances = 3;

        while (chances > 0) {
            printLine("  Remaining Attempts: " + chances);

            section("SELECT SUSPECT");

            for (int i = 0; i < c.suspects.size(); i++) {
                printLine("  [" + (i + 1) + "]  " +
                          c.suspects.get(i).name);
            }

            int ch = input("  Choose suspect: ");

            String id = readLine(
                "  Enter collected evidence ID: "
            ).toUpperCase();

            if (ch < 1 || ch > c.suspects.size()) {
                error("Invalid suspect!");
                chances--;
                continue;
            }

            Evidence target = null;

            for (Evidence e : c.evidence) {
                if (e.id.equals(id) && e.collected)
                    target = e;
            }

            if (target == null) {
                error("Evidence not collected or invalid!");
                chances--;
                continue;
            }

            String suspect = c.suspects.get(ch - 1).name;

            boolean path = bfs(c.graph, suspect, target.name);

            if (path && suspect.equals(c.culprit)
                    && c.required.contains(id)) {

                success("Correct clue connection!");
                return true;

            } else {
                error("Incorrect connection! Try again.");
                chances--;
            }
        }

        return false;
    }

    // ---------- BREADTH FIRST SEARCH ----------

    static boolean bfs(HashMap<String, ArrayList<String>> graph,
                       String start, String end) {

        Queue<String> q = new LinkedList<>();

        HashSet<String> visited = new HashSet<>();

        HashMap<String, String> parent = new HashMap<>();

        q.add(start);
        visited.add(start);

        while (!q.isEmpty()) {
            String current = q.poll();

            if (current.equals(end))
                break;

            for (String next :
                 graph.getOrDefault(current, new ArrayList<>())) {

                if (!visited.contains(next)) {
                    visited.add(next);
                    parent.put(next, current);
                    q.add(next);
                }
            }
        }

        if (!visited.contains(end)) {
            info("No connection found!");
            return false;
        }

        ArrayList<String> path = new ArrayList<>();

        String node = end;

        while (node != null) {
            path.add(node);
            node = parent.get(node);
        }

        Collections.reverse(path);

        section("CLUE CONNECTION");

        printLine("  " + String.join(" -> ", path));

        return true;
    }

    // ---------- FINAL ACCUSATION ----------

    static void accuse(MysteryCase c, ArrayList<Player> players) {
        banner("FINAL ACCUSATION");

        section("WHO IS THE CULPRIT?");

        for (int i = 0; i < c.suspects.size(); i++) {
            printLine("  [" + (i + 1) + "]  " +
                      c.suspects.get(i).name);
        }

        int ch = input("  Enter suspect number: ");

        if (ch < 1 || ch > c.suspects.size()) {
            error("Invalid choice! Case unsolved.");

            revealSolution(c);
            saveCase(c, players, false);
            return;
        }

        String[] ids = readLine(
            "  Enter two evidence IDs (Example: E3 E4): "
        ).toUpperCase().trim().split("\\s+");

        HashSet<String> selected =
            new HashSet<>(Arrays.asList(ids));

        HashSet<String> collected = new HashSet<>();

        for (Evidence e : c.evidence) {
            if (e.collected)
                collected.add(e.id);
        }

        boolean solved =
            c.suspects.get(ch - 1).name.equals(c.culprit)
            && selected.containsAll(c.required)
            && collected.containsAll(c.required);

        if (solved) {
            banner("INVESTIGATION SUCCESSFUL");

            success("CASE SOLVED!");
            success("Your accusation was correct.");

            for (Player p : players) {
                p.score += 100;
            }

        } else {
            banner("INVESTIGATION FAILED");

            error("Incorrect accusation!");
            info("The case remains unsolved.");

            revealSolution(c);
        }

        section("PLAYER SCORES");

        for (Player p : players) {
            printLine("  " + p.name + " : " +
                      p.score + " points");
        }

        saveCase(c, players, solved);
    }

    // ---------- REVEAL CASE SOLUTION ----------

    static void revealSolution(MysteryCase c) {
        banner("OFFICIAL CASE SOLUTION");

        section("ACTUAL CULPRIT");

        printLine("  " + c.culprit);

        section("CORRECT EVIDENCE");

        for (Evidence e : c.evidence) {
            if (c.required.contains(e.id)) {
                printLine(String.format("  %-5s | %s",
                                        e.id, e.name));
            }
        }

        printLine("  CASE CLOSED.");
    }

    // ---------- FILE HANDLING ----------

    static void saveCase(MysteryCase c,
                         ArrayList<Player> players,
                         boolean solved) {

        try (FileWriter fw =
             new FileWriter("cluex_completed.txt", true)) {

            fw.write("Case: " + c.title + "\n");

            fw.write("Result: " +
                     (solved ? "SOLVED" : "UNSOLVED") + "\n");

            for (Player p : players) {
                fw.write(p.name + " - Score: " +
                         p.score + "\n");
            }

            fw.write("----------------------------------------\n");

            success("Investigation saved!");

        } catch (IOException e) {
            error("Unable to save file.");
        }
    }

    static void viewCases() {
        banner("COMPLETED INVESTIGATIONS");

        try (Scanner file =
             new Scanner(new File("cluex_completed.txt"))) {

            boolean found = false;

            while (file.hasNextLine()) {
                printLine("  " + file.nextLine());
                found = true;
            }

            if (!found) {
                info("No completed cases yet.");
            }

        } catch (FileNotFoundException e) {
            info("No completed cases yet.");
        }
    }

    // ---------- HOW TO PLAY ----------

    static void rules() {
        banner("HOW TO PLAY");

        printLine("  1. Choose single player or multiplayer.");
        printLine("  2. Select a mystery case.");
        printLine("  3. Investigate the available suspects.");
        printLine("  4. Investigating a suspect unlocks their evidence.");
        printLine("  5. Collect evidence and check your notebook.");
        printLine("  6. Connect clues using Breadth First Search.");
        printLine("  7. You have 3 chances for clue connection.");
        printLine("  8. Make the final accusation.");
        printLine("  9. Correct suspect and evidence earn 100 points.");
    }

    // ---------- SUPPORTING CLASSES ----------

    static class Player {
        String name;
        int score = 0;

        Player(String name) {
            this.name = name;
        }
    }

    static class Suspect {
        String name, role, history;

        Suspect(String n, String r, String h) {
            name = n;
            role = r;
            history = h;
        }
    }

    static class Evidence {
        String id, name, owner;
        boolean collected = false;

        Evidence(String i, String n, String o) {
            id = i;
            name = n;
            owner = o;
        }
    }

    static class MysteryCase {
        String title, location, story, culprit;

        ArrayList<Suspect> suspects = new ArrayList<>();
        ArrayList<Evidence> evidence = new ArrayList<>();

        HashMap<String, ArrayList<String>> graph = new HashMap<>();

        HashSet<String> required = new HashSet<>();

        MysteryCase(String t, String l, String s) {
            title = t;
            location = l;
            story = s;

            culprit = t.equals("The Midnight Murder")
                    ? "James Wilson" : "Sophia Carter";
        }

        void addSuspect(String n, String r, String h) {
            suspects.add(new Suspect(n, r, h));
            graph.put(n, new ArrayList<>());
        }

        void addEvidence(String id, String name, String owner) {
            evidence.add(new Evidence(id, name, owner));
            connect(owner, name);
        }

        void connect(String a, String b) {
            graph.putIfAbsent(a, new ArrayList<>());
            graph.putIfAbsent(b, new ArrayList<>());

            graph.get(a).add(b);
            graph.get(b).add(a);
        }
    }
}


edited code
