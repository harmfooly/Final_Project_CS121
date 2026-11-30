import java.io.*;

// ===================================================
// ===================================================
// USER CLASS
// ===================================================
// ===================================================
// Abstract base for anything that can log in (Player, Admin). Serializable so logins persist.
abstract class User implements HasMenu, Serializable {

    String userName;
    String PIN;

    boolean login() { // prompts for credentials, then validates them
        System.out.print("Username: ");
        String name = Game.in.nextLine();
        System.out.print("PIN: ");
        String pin = Game.in.nextLine();
        return login(name, pin);
    } // end login prompt

    boolean login(String userName, String PIN) { // ensures the userName and PIN are valid
        return this.userName.equalsIgnoreCase(userName) && this.PIN.equals(PIN);
    } // end login validation

    void setUserName(String userName) {
        this.userName = userName;
    } // end setUserName

    String getUserName() {
        return userName;
    } // end getUserName

    void setPIN(String PIN) {
        this.PIN = PIN;
    } // end setPIN

    String getPIN() {
        return PIN;
    } // end getPIN

    abstract String getReport(); // every kind of user can summarize itself
} // end User class