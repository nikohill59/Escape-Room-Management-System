
package Model;

public class PuzzleStats {

    private double avgSolveTime;
    private double avgAttempts;
    private double avgHintsUsed;

    public PuzzleStats(Puzzle puzzle, PuzzleAttempt[] attempts) {

        int completedAttempts = 0;
        int totalAttempts = 0;
        int totalHints = 0;
        long totalSolveTime = 0;

        for (PuzzleAttempt attempt : attempts) {

            if (attempt.getPuzzle() != puzzle) {
                continue;
            }

            totalAttempts += attempt.getAttemptsCount();
            totalHints += attempt.getHintsUsed();

            if (attempt.isCompleted()) {
                totalSolveTime += attempt.getSolveTime();
                completedAttempts++;
            }
        }

        int puzzleAttempts = 0;

        for (PuzzleAttempt attempt : attempts) {
            if (attempt.getPuzzle() == puzzle) {
                puzzleAttempts++;
            }
        }

        if (puzzleAttempts > 0) {
            avgAttempts = (double) totalAttempts / puzzleAttempts;
            avgHintsUsed = (double) totalHints / puzzleAttempts;
        }

        if (completedAttempts > 0) {
            avgSolveTime = (double) totalSolveTime / completedAttempts;
        }
    }

    public double getAvgSolveTime() {
        return avgSolveTime;
    }

    public double getAvgAttempts() {
        return avgAttempts;
    }

    public double getAvgHintsUsed() {
        return avgHintsUsed;
    }
}