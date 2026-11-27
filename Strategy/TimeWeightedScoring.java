package Strategy;

import Model.PuzzleAttempt;
import Model.Session;

public class TimeWeightedScoring implements ScoringStrategy {

    private static final int ATTEMPT_PENALTY = 10;
    private static final int MAX_TIME_BONUS = 50;
    private static final int SECONDS_PER_POINT = 10;

    @Override
    public int calculateScore(Session session) {
        int score = 0;
        for (PuzzleAttempt attempt : session.getPuzzleAttempts()) {
            if (attempt.isCompleted()) {
                score += attempt.getPuzzle().getPoints();
                int timeBonus = Math.max(0, MAX_TIME_BONUS - (int) (attempt.getSolveTime() / SECONDS_PER_POINT));
                score += timeBonus;
            }
            int incorrectAttempts = attempt.getAttemptsCount() - (attempt.isCompleted() ? 1 : 0);
            score -= Math.max(0, incorrectAttempts) * ATTEMPT_PENALTY;
            score -= attempt.getPuzzle().getHintPenaltyForCount(attempt.getHintsUsed());
        }
        return Math.max(0, score);
    }
}
