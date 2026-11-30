import java.io.*;
import java.util.*;

// ===================================================
// ===================================================
// RNGDLE CLASS
// ===================================================
// ===================================================
// Roll a 7-digit number, optionally shrink it (keep the first N digits), and earn medals
// for special patterns. Medal points are added up and the total decides the roll's rarity.
public class RNGdle extends DailyGame {

    private static final int MAX_DIGITS = 7;

    // A medal is just a name and a point value
    private static class Medal implements Serializable {
        final String name;
        final int points;

        Medal(String name, int points) {
            this.name = name;
            this.points = points;
        }
    } // end Medal

    private String currentRoll = "";
    private ArrayList<Medal> medals = new ArrayList<>();

    public RNGdle() {
        super();
    } // end RNGdle constructor

    public static void main(String[] args) { // standalone testing
        new RNGdle().start();
    } // end main

    String gameName() {
        return "RNGdle";
    } // end gameName

    String rules() {
        return "RNGdle rules:\n"
                + " - You roll a " + MAX_DIGITS + "-digit number.\n"
                + " - You may shrink it by keeping only the first N digits (1-" + MAX_DIGITS + ").\n"
                + " - Patterns in the final number earn medals worth bonus points:\n"
                + "     Compact (4 digits or fewer) +250   Minimalist (1 digit) +150\n"
                + "     Consecutive Run (e.g. 345, 987) +500\n"
                + "     Double +100   Triple +300   Uniform (all same, 3+ digits) +2000\n"
                + "     Lucky Seven +77   Triple Sevens +777\n"
                + "     Palindrome (3+ digits) +400   Round Number (ends in 000) +300\n"
                + "     All Evens (3+ digits) +150\n"
                + " - Every digit is also worth 10 base points.\n"
                + " - Total score sets the rarity: Common, Uncommon, Rare, Epic, Legendary.";
    } // end rules

    int play() {
        currentRoll = rollNumber();
        checkMedals();
        System.out.println("\nYou rolled: " + currentRoll);
        showMedals();

        // let the player shrink the roll once
        while (true) {
            System.out.print("Keep how many digits (1-" + currentRoll.length() + ")? Press Enter to keep all: ");
            String answer = getInput();
            if (answer.isEmpty()) {
                break;
            }
            try {
                int digits = Integer.parseInt(answer);
                if (digits >= 1 && digits <= currentRoll.length()) {
                    shrinkRoll(digits);
                    break;
                }
            } catch (NumberFormatException e) {
                // fall through to the invalid message
            }
            System.out.println("Invalid number of digits.");
        }

        checkMedals();
        int score = calcScore();
        System.out.println("\nFinal roll: " + currentRoll);
        showMedals();
        System.out.println("Total score: " + score + "  [" + getRarity(score).toUpperCase() + "]");
        return score;
    } // end play

    private String rollNumber() {
        String roll = "";
        for (int i = 0; i < MAX_DIGITS; i++) {
            roll += rng.nextInt(10);
        }
        return roll;
    } // end rollNumber

    private void shrinkRoll(int digits) {
        String shrunk = "";
        for (int i = 0; i < digits; i++) { // copy only the first N digits
            shrunk += currentRoll.charAt(i);
        }
        currentRoll = shrunk;
    } // end shrinkRoll

    private void addMedal(String name, int points) {
        medals.add(new Medal(name, points));
    } // end addMedal

    private void checkMedals() {
        medals.clear();
        String s = currentRoll;
        int n = s.length();

        if (n <= 4) addMedal("Compact", 250);
        if (n == 1) addMedal("Minimalist", 150);
        if (hasConsecutive()) addMedal("Consecutive Run", 500);

        int run = longestRepeat();
        if (run >= 3) addMedal("Triple", 300);
        else if (run == 2) addMedal("Double", 100);

        if (s.contains("777")) addMedal("Triple Sevens", 777);
        else if (s.indexOf('7') >= 0) addMedal("Lucky Seven", 77);

        if (n >= 3 && isPalindrome()) addMedal("Palindrome", 400);
        if (n >= 4 && s.endsWith("000")) addMedal("Round Number", 300);

        if (n >= 3 && allSame()) addMedal("Uniform", 2000);
        else if (n >= 3 && allEven()) addMedal("All Evens", 150);
    } // end checkMedals

    private boolean hasConsecutive() { // 3 digits in a row going up or down by 1
        for (int i = 0; i + 2 < currentRoll.length(); i++) {
            int a = currentRoll.charAt(i) - '0';
            int b = currentRoll.charAt(i + 1) - '0';
            int c = currentRoll.charAt(i + 2) - '0';
            if ((b == a + 1 && c == b + 1) || (b == a - 1 && c == b - 1)) {
                return true;
            }
        }
        return false;
    } // end hasConsecutive

    private int longestRepeat() { // longest streak of the same digit side by side
        int best = 1, current = 1;
        for (int i = 1; i < currentRoll.length(); i++) {
            if (currentRoll.charAt(i) == currentRoll.charAt(i - 1)) {
                current++;
                best = Math.max(best, current);
            } else {
                current = 1;
            }
        }
        return best;
    } // end longestRepeat

    private boolean isPalindrome() {
        int last = currentRoll.length() - 1;
        for (int i = 0; i < currentRoll.length() / 2; i++) { // compare mirrored digits
            if (currentRoll.charAt(i) != currentRoll.charAt(last - i)) {
                return false;
            }
        }
        return true;
    } // end isPalindrome

    private boolean allSame() {
        for (int i = 1; i < currentRoll.length(); i++) {
            if (currentRoll.charAt(i) != currentRoll.charAt(0)) return false;
        }
        return true;
    } // end allSame

    private boolean allEven() {
        for (int i = 0; i < currentRoll.length(); i++) {
            if ((currentRoll.charAt(i) - '0') % 2 != 0) return false;
        }
        return true;
    } // end allEven

    private void showMedals() {
        if (medals.isEmpty()) {
            System.out.println("  Medals: none");
            return;
        }
        for (Medal medal : medals) {
            System.out.println("  Medal: " + medal.name + " (+" + medal.points + ")");
        }
    } // end showMedals

    private String getRarity(int score) {
        if (score < 150) return "Common";
        if (score < 400) return "Uncommon";
        if (score < 800) return "Rare";
        if (score < 1500) return "Epic";
        return "Legendary";
    } // end getRarity

    protected int calcScore() {
        int total = currentRoll.length() * 10; // base points
        for (Medal medal : medals) {
            total += medal.points;
        }
        return total;
    } // end calcScore
} // end RNGdle class