import java.io.*;
import java.time.LocalDate;
import java.util.*;

// ===================================================
// ===================================================
// DAILY GAME CLASS (abstract)
// ===================================================
// ===================================================
// Shared behavior for RNGdle and Wordle-Lite: the game submenu, the once-per-day rule,
// and a "pending points" hand-off so the Player can collect winnings after the game menu closes.
abstract class DailyGame implements HasMenu, Serializable {

    static final Random rng = new Random(); // static, so it is never serialized

    protected int lastScore = 0;
    protected String lastPlayedDate = ""; // ISO date (yyyy-MM-dd) of the last completed game
    protected int pendingPoints = 0;      // points earned but not yet given to the Player
    protected boolean unclaimed = false;  // true when a finished game hasn't been collected yet

    DailyGame() {
    } // end DailyGame constructor

    // ---- what each game must provide ----
    abstract String gameName();
    abstract String rules();
    abstract int play();                 // plays one full round, returns points earned
    protected abstract int calcScore();  // scoring rules for the finished round

    // ---- shared menu ----
    public String menu() {
        System.out.println("\n" + gameName());
        System.out.println(hasPlayedToday()
                ? "(Already played today - last score: " + lastScore + ")"
                : "(Today's game is ready!)");
        System.out.println("1. Play");
        System.out.println("2. How to play");
        System.out.println("3. Back");
        System.out.print("Choice: ");
        return getInput();
    } // end menu

    public void start() {
        String choice = menu();
        while (!choice.equals("3")) {
            chooseOption(choice);
            choice = menu();
        }
    } // end startup

    protected void chooseOption(String choice) {
        if (choice.equals("1")) {
            if (hasPlayedToday()) {
                System.out.println("You already played " + gameName() + " today. Come back tomorrow!");
                return;
            }
            int points = play();
            lastScore = points;
            lastPlayedDate = LocalDate.now().toString();
            pendingPoints = points;
            unclaimed = true;
        } else if (choice.equals("2")) {
            System.out.println("\n" + rules());
        } else {
            System.out.println("Invalid choice.");
        }
    } // end chooseOption

    // ---- daily tracking ----
    boolean hasPlayedToday() {
        return LocalDate.now().toString().equals(lastPlayedDate);
    } // end hasPlayedToday

    void resetDaily() { // used by Admin so a game can be replayed (testing / support)
        lastPlayedDate = "";
    } // end resetDaily

    String getLastPlayedDate() {
        return lastPlayedDate.isEmpty() ? "never" : lastPlayedDate;
    } // end getLastPlayedDate

    // ---- hand-off to Player ----
    boolean hasUnclaimed() {
        return unclaimed;
    } // end hasUnclaimed

    int collectPoints() { // returns pending points once, then clears them
        int points = pendingPoints;
        pendingPoints = 0;
        unclaimed = false;
        return points;
    } // end collectPoints

    int getLastScore() {
        return lastScore;
    } // end getLastScore

    protected String getInput() {
        return Game.in.nextLine().trim();
    } // end getInput
} // end DailyGame class