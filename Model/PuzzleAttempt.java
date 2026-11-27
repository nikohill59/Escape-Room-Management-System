package Model;

import java.time.Duration;
import java.time.LocalDateTime;

public class PuzzleAttempt {

    private int attemptsCount;
    private int hintsUsed;

    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    private Puzzle puzzle;

    public PuzzleAttempt(Puzzle p) {
        puzzle = p;
        attemptsCount = 0;
        hintsUsed = 0;
        startedAt = LocalDateTime.now();
        completedAt = null;
    }

    public void increaseAttempts() {
        attemptsCount++;
    }

    public void increaseHintsUsed() {
        hintsUsed++;
    }

    public void complete() {
        completedAt = LocalDateTime.now();
    }

    public int getAttemptsCount() {
        return attemptsCount;
    }

    public int getHintsUsed() {
        return hintsUsed;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public Puzzle getPuzzle() {
        return puzzle;
    }

    public boolean isCompleted() {
        return completedAt != null;
    }

    public long getSolveTime() {
        if (!isCompleted()) {
            return 0;
        }

        return Duration.between(startedAt, completedAt).getSeconds();
    }
}