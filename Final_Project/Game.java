import java.io.*;
import java.util.*;

// ===================================================
// ===================================================
// GAME CLASS - The program's starting screen
// ===================================================
// ===================================================
// Holds the players and the admin (aggregation), loads/saves them separately,
// and branches into player login, admin login, or exiting the program.
public class Game implements HasMenu {

    static final Scanner in = new Scanner(System.in); // shared by every class

    private static final String PLAYER_FILE = "players.ser";
    private static final String ADMIN_FILE = "admin.ser";
    private static final String CSV_FILE = "scores.csv";

    ArrayList<Player> players = new ArrayList<>();
    Admin admin = new Admin();

    Game() {
    } // end Game constructor

    public static void main(String[] args) {
        Game game = new Game();
        game.loadAdmin();
        game.loadPlayers(game.players);
        game.start();
        game.savePlayers(game.players);
        game.saveAdmin();
    } // end Game main

    static Integer readInt(String prompt) { // returns null if the input isn't a whole number
        System.out.print(prompt);
        try {
            return Integer.parseInt(in.nextLine().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    } // end readInt

    public String menu() {
        System.out.println("\n=== DAILY GAMES ===");
        System.out.println("1. Log in");
        System.out.println("2. Create new user");
        System.out.println("3. Admin login");
        System.out.println("4. Leaderboard");
        System.out.println("5. Exit");
        System.out.print("Choice: ");
        return in.nextLine();
    } // end Game menu

    public void start() {
        String choice = menu();
        while (!choice.equals("5")) {
            chooseOption(choice);
            choice = menu();
        }
        System.out.println("Exiting...");
    } // end Game startup

    private void chooseOption(String choice) {
        if (choice.equals("1")) loginAsPlayer();
        else if (choice.equals("2")) createPlayer();
        else if (choice.equals("3")) loginAsAdmin();
        else if (choice.equals("4")) leaderboardReport();
        else System.out.println("Invalid choice.");
    } // end chooseOption

    private void createPlayer() {
        System.out.print("New username: ");
        String name = in.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Username cannot be empty.");
            return;
        }
        if (name.equalsIgnoreCase(admin.getUserName())) {
            System.out.println("That username is reserved.");
            return;
        }
        for (Player player : players) {
            if (player.getUserName().equalsIgnoreCase(name)) {
                System.out.println("That username is already taken.");
                return;
            }
        }
        System.out.print("New PIN: ");
        String pin = in.nextLine();
        if (pin.isEmpty()) {
            System.out.println("PIN cannot be empty.");
            return;
        }
        Player player = new Player(name, pin);
        players.add(player);
        System.out.println("Account created!");
        player.start();
    } // end createPlayer

    private void loginAsPlayer() {
        System.out.print("Username: ");
        String name = in.nextLine();
        System.out.print("PIN: ");
        String pin = in.nextLine();
        for (Player player : players) {
            if (player.login(name, pin)) {
                player.start();
                return;
            }
        }
        System.out.println("Login failed.");
    } // end loginAsPlayer

    private void loginAsAdmin() {
        System.out.print("Admin username: ");
        String name = in.nextLine();
        System.out.print("PIN: ");
        String pin = in.nextLine();
        if (admin.login(name, pin)) {
            admin.start(players);
        } else {
            System.out.println("Administrator login failed.");
        }
    } // end loginAsAdmin

    // ---- loading and saving (players and admin are separate files) ----
    public void loadPlayers(ArrayList<Player> players) {
        if (!new File(PLAYER_FILE).exists()) {
            loadSamplePlayers();
            System.out.println("No saved player data found. Loaded sample players.");
            return;
        }
        try (ObjectInputStream input = new ObjectInputStream(new FileInputStream(PLAYER_FILE))) {
            for (Object obj : (ArrayList<?>) input.readObject()) {
                players.add((Player) obj);
            }
        } catch (Exception e) {
            System.out.println("Error reading " + PLAYER_FILE + ": " + e.getMessage());
        }
    } // end loadPlayers

    public void savePlayers(ArrayList<Player> players) {
        try (ObjectOutputStream output = new ObjectOutputStream(new FileOutputStream(PLAYER_FILE))) {
            output.writeObject(players);
            System.out.println("Player data saved to " + PLAYER_FILE);
        } catch (IOException e) {
            System.out.println("Error saving player data: " + e.getMessage());
        }
        exportCsv(players);
    } // end savePlayers

    private void exportCsv(ArrayList<Player> players) { // score sheet
        try (PrintWriter out = new PrintWriter(new FileWriter(CSV_FILE))) {
            out.println("username,lifetimeScore,winStreak,lastRngdle,lastWordle");
            for (Player p : players) {
                out.println(p.getUserName() + "," + p.getLifetimeScore() + "," + p.getWinStreak()
                        + "," + p.rngdle.getLastScore() + "," + p.wordle.getLastScore());
            }
        } catch (IOException e) {
            System.out.println("Error writing " + CSV_FILE + ": " + e.getMessage());
        }
    } // end exportCsv

    private void loadAdmin() {
        if (!new File(ADMIN_FILE).exists()) {
            return; // keep the default admin
        }
        try (ObjectInputStream input = new ObjectInputStream(new FileInputStream(ADMIN_FILE))) {
            admin = (Admin) input.readObject();
        } catch (Exception e) {
            System.out.println("Error reading " + ADMIN_FILE + ": " + e.getMessage());
        }
    } // end loadAdmin

    private void saveAdmin() {
        try (ObjectOutputStream output = new ObjectOutputStream(new FileOutputStream(ADMIN_FILE))) {
            output.writeObject(admin);
        } catch (IOException e) {
            System.out.println("Error saving admin data: " + e.getMessage());
        }
    } // end saveAdmin

        public void leaderboardReport() {
        if (players.isEmpty()) {
            System.out.println("\nNo players yet.");
            return;
        }

        ArrayList<Player> sorted = new ArrayList<>(players);

        // Sort players from highest score to lowest score
        for (int i = 0; i < sorted.size() - 1; i++) {
            for (int j = 0; j < sorted.size() - 1 - i; j++) {
                if (sorted.get(j).getLifetimeScore() < sorted.get(j + 1).getLifetimeScore()) {
                    Player temp = sorted.get(j);
                    sorted.set(j, sorted.get(j + 1));
                    sorted.set(j + 1, temp);
                }
            }
        }

        System.out.println("\nLeaderboard:");
        int rank = 1;

        for (Player player : sorted) {
            System.out.println(rank + ". " + player.getUserName() + " - "
                    + player.getLifetimeScore() + " pts (streak "
                    + player.getWinStreak() + ")");
            rank++;
        }
    } // end leaderboardReport

    public void loadSamplePlayers() { // example players, loaded when no save file exists
        Player p1 = new Player("alice", "1234");
        p1.setLifetimeScore(5000);
        p1.setWinStreak(3);

        Player p2 = new Player("bob", "5678");
        p2.setLifetimeScore(2500);

        players.add(p1);
        players.add(p2);
    } // end loadSamplePlayers
} // end Game class