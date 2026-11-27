package View;

import java.util.Scanner;
import Controller.GameController;
import Model.Hint;
import Model.Puzzle;
import Model.PuzzleAttempt;
import Model.Reservation;
import Model.Session;
import Observers.SessionObserver;
import enums.SessionStatusEnum;

public class GameSessionView implements SessionObserver {

    private int displayedTime;
    private String message;
    private final GameController gameController;
    private final Scanner scanner;

    public GameSessionView(GameController gameController, Scanner scanner) {
        this.gameController = gameController;
        this.scanner = scanner;
    }

    public Session playSession(Reservation reservation, Puzzle[] puzzles) {
        if (reservation == null || puzzles == null || puzzles.length == 0) {
            message = "Unable to start game session.";
            System.out.println(message);
            return null;
        }

        Session session = gameController.startSession(reservation, this);
        if (session == null) {
            message = "Failed to start session. Check reservation status and room availability.";
            System.out.println(message);
            return null;
        }

        System.out.println("\n========== GAME SESSION ==========");
        System.out.println("Room: " + reservation.getRoom().getRoomName());
        System.out.println("==================================");

        for (Puzzle puzzle : puzzles) {
            if (!gameController.updateTimer()) break;
            PuzzleAttempt attempt = gameController.startPuzzle(puzzle);
            if (attempt == null) continue;
            displayPuzzlePrompt(puzzle);

            while (!attempt.isCompleted() && gameController.updateTimer()) {
                displayTimer();
                System.out.print("\nEnter answer (or type /hint): ");
                String answer = scanner.nextLine().trim();
                if (answer.equalsIgnoreCase("/hint")) {
                    requestHint();
                    continue;
                }
                boolean solved = gameController.submitAnswer(answer);
                System.out.println(solved ? "\nCorrect! Puzzle completed." : "Incorrect answer. Try again.");
            }
        }

        if (session.getStatus() == SessionStatusEnum.ACTIVE) gameController.completeSession();
        return session;
    }

    public void displayPuzzlePrompt(Puzzle puzzle) {
        System.out.println("\n========== PUZZLE ==========");
        System.out.println(puzzle.getName());
        System.out.println(puzzle.getPrompt());
        System.out.println("============================");
    }

    public void requestHint() {
        Hint hint = gameController.requestHint();
        System.out.println(hint == null ? "No more hints available." : "\nHINT: " + hint.getText());
    }

    public void displayTimer() {
        displayedTime = gameController.getRemainingTime();
        System.out.printf("Time remaining: %02d:%02d%n", displayedTime / 60, displayedTime % 60);
    }

    @Override
    public void update(Session session) {
        if (session == null) return;
        message = "Session status: " + session.getStatus() + " | Progress: " + String.format("%.0f%%", session.getProgress());
        System.out.println("\n" + message);
        if (session.getStatus() == SessionStatusEnum.COMPLETED || session.getStatus() == SessionStatusEnum.TIMED_OUT) {
            System.out.println("Final score: " + session.getFinalScore());
        }
    }

    public String getMessage() { return message; }
}
