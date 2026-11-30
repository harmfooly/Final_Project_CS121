import java.io.*;
import java.util.*;

// ===================================================
// ===================================================
// ADMIN CLASS
// ===================================================
// ===================================================
// Manual editor for player information. Serializable so the admin PIN persists
// (saved separately from the players). Default login is admin / admin.
class Admin extends User implements Serializable {

    private ArrayList<Player> players = new ArrayList<>();

    Admin() {
        this.userName = "admin";
        setPIN("admin");
    } // end Admin constructor

    String getReport() {
        return "Administrator: " + getUserName();
    } // end getReport

    public String menu() {
        System.out.println("\nAdministrator Menu");
        System.out.println("1. View players");
        System.out.println("2. Edit player score");
        System.out.println("3. Edit player win streak");
        System.out.println("4. Add player");
        System.out.println("5. Remove player");
        System.out.println("6. Reset player PIN");
        System.out.println("7. Reset player's daily games");
        System.out.println("8. Change admin PIN");
        System.out.println("9. Exit");
        System.out.print("Choice: ");
        return Game.in.nextLine();
    } // end Admin menu

    public void start() {
        start(players);
    } // end startup

    public void start(ArrayList<Player> players) {
        this.players = (players == null) ? new ArrayList<>() : players;
        String choice = menu();
        while (!choice.equals("9")) {
            if (choice.equals("1")) viewPlayers();
            else if (choice.equals("2")) editScore();
            else if (choice.equals("3")) editStreak();
            else if (choice.equals("4")) addPlayer();
            else if (choice.equals("5")) removePlayer();
            else if (choice.equals("6")) resetPIN();
            else if (choice.equals("7")) resetDaily();
            else if (choice.equals("8")) changeAdminPIN();
            else System.out.println("Invalid choice.");
            choice = menu();
        }
        System.out.println("Exiting admin menu...");
    } // end Admin startup

    private Player findPlayer(String name) { // case-insensitive lookup, null if missing
        for (Player player : players) {
            if (player.getUserName().equalsIgnoreCase(name)) {
                return player;
            }
        }
        return null;
    } // end findPlayer

    private Player askForPlayer() {
        System.out.print("Username of player: ");
        Player player = findPlayer(Game.in.nextLine().trim());
        if (player == null) {
            System.out.println("No player found with that username.");
        }
        return player;
    } // end askForPlayer

    private void viewPlayers() {
        if (players.isEmpty()) {
            System.out.println("No players yet.");
            return;
        }
        System.out.println("Getting player list...\n");
        for (Player player : players) {
            System.out.println(player.getReport());
            System.out.println("-------------------------");
        }
    } // end viewPlayers

    private void editScore() {
        Player player = askForPlayer();
        if (player == null) return;
        Integer score = Game.readInt("New lifetime score (current " + player.getLifetimeScore() + "): ");
        if (score == null || score < 0) {
            System.out.println("Score must be a whole number of 0 or more. Score not changed.");
            return;
        }
        player.setLifetimeScore(score);
        System.out.println("Score for " + player.getUserName() + " set to " + score + ".");
    } // end editScore

    private void editStreak() {
        Player player = askForPlayer();
        if (player == null) return;
        Integer streak = Game.readInt("New win streak (current " + player.getWinStreak() + "): ");
        if (streak == null || streak < 0) {
            System.out.println("Streak must be a whole number of 0 or more. Streak not changed.");
            return;
        }
        player.setWinStreak(streak);
        System.out.println("Win streak for " + player.getUserName() + " set to " + streak + ".");
    } // end editStreak

    private void addPlayer() {
        System.out.print("New player username: ");
        String name = Game.in.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Username cannot be empty. Player not added.");
            return;
        }
        if (findPlayer(name) != null) {
            System.out.println("That username is already taken. Player not added.");
            return;
        }
        System.out.print("New player PIN: ");
        String pin = Game.in.nextLine();
        if (pin.isEmpty()) {
            System.out.println("PIN cannot be empty. Player not added.");
            return;
        }
        players.add(new Player(name, pin));
        System.out.println("Player '" + name + "' added.");
    } // end addPlayer

    private void removePlayer() {
        Player player = askForPlayer();
        if (player == null) return;
        System.out.print("Remove " + player.getUserName() + " and all their progress? (y/n): ");
        if (Game.in.nextLine().equalsIgnoreCase("y")) {
            players.remove(player);
            System.out.println("Player '" + player.getUserName() + "' removed.");
        } else {
            System.out.println("Removal cancelled.");
        }
    } // end removePlayer

    private void resetPIN() {
        Player player = askForPlayer();
        if (player == null) return;
        System.out.print("New PIN for " + player.getUserName() + ": ");
        String pin = Game.in.nextLine();
        if (pin.isEmpty()) {
            System.out.println("PIN cannot be empty. PIN not changed.");
            return;
        }
        player.setPIN(pin);
        System.out.println("PIN updated.");
    } // end resetPIN

    private void resetDaily() {
        Player player = askForPlayer();
        if (player == null) return;
        player.rngdle.resetDaily();
        player.wordle.resetDaily();
        System.out.println("Daily games reset for " + player.getUserName() + ".");
    } // end resetDaily

    private void changeAdminPIN() {
        System.out.print("New admin PIN: ");
        String pin = Game.in.nextLine();
        if (pin.isEmpty()) {
            System.out.println("PIN cannot be empty. PIN not changed.");
            return;
        }
        setPIN(pin);
        System.out.println("Admin PIN updated.");
    } // end changeAdminPIN
} // end Admin class