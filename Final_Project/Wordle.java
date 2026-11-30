import java.util.*;

// ===================================================
// ===================================================
// WORDLE-LITE CLASS
// ===================================================
// ===================================================
// Guess the computer's 5-letter word in 5 tries. Fewer guesses means a bigger multiplier.
public class Wordle extends DailyGame {

    private static final int MAX_GUESSES = 5;
    private static final int WORD_LENGTH = 5;
    private static final int BASE_POINTS = 1000;

    // static, so the list isn't re-saved inside every player's file
    private static final ArrayList<String> wordList = new ArrayList<>(Arrays.asList(
            "apple", "brave", "crane", "drive", "eagle", "flame", "grape", "house", "input", "joker",
            "knife", "lemon", "magic", "night", "ocean", "piano", "queen", "river", "stone", "tiger",
            "uncle", "voice", "water", "youth", "zebra", "about", "beach", "chair", "dance", "earth",
            "field", "ghost", "heart", "image", "juice", "light", "money", "nurse", "order", "plant",
            "quiet", "radio", "smile", "table", "unity", "video", "whale", "young", "angel", "bread",
            "cloud", "dream", "empty", "fruit", "giant", "happy", "ivory", "jelly", "koala", "laugh",
            "mouse", "novel", "olive", "pearl", "quilt", "robot", "sugar", "train", "vivid", "world",
            "yacht", "zesty", "adult", "blade", "candy", "delta", "extra", "flute", "glass", "honey",
            "index", "jewel", "lunar", "mango", "noble", "orbit", "peach", "quest", "ranch", "shine",
            "torch", "urban", "vapor", "wheat", "pizza", "crown", "brick", "storm", "swing", "spice"));

    private String answer = "";
    private ArrayList<String> guesses = new ArrayList<>();
    private boolean lastWin = false;

    public Wordle() {
        super();
    } // end Wordle constructor

    public static void main(String[] args) { // standalone testing
        new Wordle().start();
    } // end main

    String gameName() {
        return "Wordle-Lite";
    } // end gameName

    String rules() {
        return "Wordle-Lite rules:\n"
                + " - The computer picks a secret " + WORD_LENGTH + "-letter word.\n"
                + " - You get " + MAX_GUESSES + " guesses; each guess must be " + WORD_LENGTH + " letters.\n"
                + " - [A] = right letter, right spot     (a) = letter is in the word, wrong spot\n"
                + " - Points: " + BASE_POINTS + " x multiplier (1 guess: 3x, 2: 2x, 3: 1.5x, 4: 1.25x, 5: 1x)\n"
                + " - Winning extends your win streak (and earns a streak bonus); losing resets it.";
    } // end rules

    int play() {
        pickWord();
        guesses.clear();
        lastWin = false;
        System.out.println("\nGuess the " + WORD_LENGTH + "-letter word! You have " + MAX_GUESSES + " guesses.");

        while (guesses.size() < MAX_GUESSES && !lastWin) {
            String guess = getGuess();
            guesses.add(guess);
            displayBoard();
            if (guess.equals(answer)) {
                lastWin = true;
            }
        }

        if (lastWin) {
            int score = calcScore();
            System.out.println("\nYou got it in " + guesses.size() + " guess(es)! Score: " + score
                    + " (" + getMultiplier() + "x)");
            return score;
        }
        System.out.println("\nOut of guesses! The word was: " + answer.toUpperCase());
        return 0;
    } // end play

    private void pickWord() {
        answer = wordList.get(rng.nextInt(wordList.size()));
    } // end pickWord

    private String getGuess() {
        while (true) {
            System.out.print("Guess " + (guesses.size() + 1) + "/" + MAX_GUESSES + ": ");
            String guess = getInput().toLowerCase();
            if (guess.length() == WORD_LENGTH && guess.matches("[a-z]+")) {
                return guess;
            }
            System.out.println("Please enter exactly " + WORD_LENGTH + " letters.");
        }
    } // end getGuess

    // Handles repeated letters without any helper arrays: a letter is marked "in word"
    // only if the answer still has an unmatched copy of it left over.
    private String checkGuess(String guess) {
        String result = "";
        for (int i = 0; i < WORD_LENGTH; i++) {
            char c = guess.charAt(i);
            if (c == answer.charAt(i)) {
                result += "[" + Character.toUpperCase(c) + "] "; // right letter, right spot
            } else {
                int spare = countLetter(answer, c) - countExact(guess, c); // copies not matched exactly
                int alreadyMarked = 0; // earlier wrong-spot copies of c in the guess
                for (int j = 0; j < i; j++) {
                    if (guess.charAt(j) == c && answer.charAt(j) != c) {
                        alreadyMarked++;
                    }
                }
                if (alreadyMarked < spare) {
                    result += "(" + c + ") "; // in the word, wrong spot
                } else {
                    result += " " + c + "  "; // not in the word (or no copies left)
                }
            }
        }
        return result.trim();
    } // end checkGuess

    private int countLetter(String word, char c) { // how many times c appears in word
        int count = 0;
        for (int i = 0; i < word.length(); i++) {
            if (word.charAt(i) == c) {
                count++;
            }
        }
        return count;
    } // end countLetter

    private int countExact(String guess, char c) { // how many c's in the guess are in the right spot
        int count = 0;
        for (int i = 0; i < WORD_LENGTH; i++) {
            if (guess.charAt(i) == c && answer.charAt(i) == c) {
                count++;
            }
        }
        return count;
    } // end countExact

    private void displayBoard() {
        System.out.println();
        for (String guess : guesses) {
            System.out.println("  " + checkGuess(guess));
        }
        System.out.println();
    } // end displayBoard

    private double getMultiplier() {
        int count = guesses.size();
        if (count == 1) {
            return 3.0;
        } else if (count == 2) {
            return 2.0;
        } else if (count == 3) {
            return 1.5;
        } else if (count == 4) {
            return 1.25;
        } else {
            return 1.0;
        }
    } // end getMultiplier

    boolean wasWin() {
        return lastWin;
    } // end wasWin

    protected int calcScore() {
        return (int) Math.round(BASE_POINTS * getMultiplier());
    } // end calcScore
} // end Wordle class