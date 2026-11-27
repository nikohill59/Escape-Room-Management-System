package Strategy;

import Model.PuzzleAttempt;
import Model.Session;

public class StandardScoring implements ScoringStrategy {

    private static final int ATTEMPT_PENALTY = 10;

    @Override
    public int calculateScore(Session session) {
        int score = 0;
        for (PuzzleAttempt attempt : session.getPuzzleAttempts()) {
            if (attempt.isCompleted()) score += attempt.getPuzzle().getPoints();
            int incorrectAttempts = attempt.getAttemptsCount() - (attempt.isCompleted() ? 1 : 0);
            score -= Math.max(0, incorrectAttempts) * ATTEMPT_PENALTY;
            score -= attempt.getPuzzle().getHintPenaltyForCount(attempt.getHintsUsed());
        }
        return Math.max(0, score);
    }
}
