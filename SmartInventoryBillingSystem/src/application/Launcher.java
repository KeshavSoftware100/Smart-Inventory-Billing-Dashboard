package application;

public class Launcher {
    public static void main(String[] args) {
        // This tricks Java into loading JavaFX completely without VM arguments!
        Main.main(args);
    }
}