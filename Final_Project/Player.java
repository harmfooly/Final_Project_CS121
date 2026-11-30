import java.io.*;

// ===================================================
// ===================================================
// PLAYER CLASS - A player owns one RNGdle and one Wordle-Lite
// ===================================================
// ===================================================
// Tracks lifetime score and win streak, and hands play off to the two daily games.
public class Player extends User implements Serializable {

    private int lifetimeScore = 0;
    private int winStreak = 0;

    RNGdle rngdle;
    Wordle wordle;

    Player() {
        this("player", "0000");
    } // end Player constructor

    Player(String userName, String PIN) {
        this.userName = userName;
        setPIN(PIN);
        rngdle = new RNGdle();
        wordle = new Wordle();
    } // end Player sensitive info handling

    public static void main(String[] args) { // standalone testing
        Player p = new Player("tester", "1111");
        p.start();
    } // end Player main

    public String menu() {
        System.out.println("\nWelcome, " + userName.toUpperCase() + "!");
        System.out.println("Lifetime score: " + lifetimeScore + "   Win streak: " + winStreak);
        System.out.println("1. Play RNGdle" + (rngdle.hasPlayedToday() ? " (played today)" : ""));
        System.out.println("2. Play Wordle-Lite" + (wordle.hasPlayedToday() ? " (played today)" : ""));
        System.out.println("3. Change PIN");
        System.out.println("4. Player report");
        System.out.println("5. Log out");
        System.out.print("Choice: ");
        return Game.in.nextLine();
    } // end Player menu

    public void start() {
        String choice = menu();
        while (!choice.equals("5")) {
            chooseOption(choice);
            choice = menu();
        }
        System.out.println("Logging out...");
    } // end Player startup

    private void chooseOption(String choice) {
        if (choice.equals("1")) {
            rngdle.start();
            if (rngdle.hasUnclaimed()) {
                int points = rngdle.collectPoints();
                addScore(points);
                System.out.println("+" + points + " points added to your lifetime score!");
            }
        } else if (choice.equals("2")) {
            wordle.start();
            if (wordle.hasUnclaimed()) {
                boolean won = wordle.wasWin();
                int points = wordle.collectPoints();
                if (won) {
                    winStreak++;
                    int bonus = winStreak * 10;
                    points += bonus;
                    System.out.println("Win streak: " + winStreak + " (+" + bonus + " streak bonus)");
                } else {
                    winStreak = 0;
                    System.out.println("Win streak reset.");
                }
                addScore(points);
                System.out.println("+" + points + " points added to your lifetime score!");
            }
        } else if (choice.equals("3")) {
            setPin();
        } else if (choice.equals("4")) {
            System.out.println(getReport());
        } else {
            System.out.println("Invalid choice.");
        }
    } // end chooseOption

    void setPin() { // prompts for a new pin
        System.out.print("New PIN: ");
        String pin = Game.in.nextLine();
        if (pin.isEmpty()) { // empty pins are a security issue
            System.out.println("PIN cannot be empty. PIN not changed.");
            return;
        }
        setPIN(pin);
        System.out.println("PIN updated successfully.");
    } // end setPin

    void addScore(int points) {
        lifetimeScore += points;
    } // end addScore

    int getLifetimeScore() {
        return lifetimeScore;
    } // end getLifetimeScore

    void setLifetimeScore(int score) { // used by Admin
        lifetimeScore = Math.max(0, score);
    } // end setLifetimeScore

    int getWinStreak() {
        return winStreak;
    } // end getWinStreak

    void setWinStreak(int streak) { // used by Admin
        winStreak = Math.max(0, streak);
    } // end setWinStreak

    String getReport() {
        return "Report for " + userName.toUpperCase()
                + "\nLifetime score: " + lifetimeScore
                + "\nWin streak:     " + winStreak
                + "\nRNGdle:         last score " + rngdle.getLastScore() + " (last played " + rngdle.getLastPlayedDate() + ")"
                + "\nWordle-Lite:    last score " + wordle.getLastScore() + " (last played " + wordle.getLastPlayedDate() + ")";
    } // end getReport
} // end Player class