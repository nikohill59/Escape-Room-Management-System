package Model;

import java.time.LocalDateTime;
import java.util.Arrays;
import Observers.SessionObserver;
import Strategy.ScoringStrategy;
import enums.SessionStatusEnum;

public class Session {

    private String sessionId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private SessionStatusEnum status;
    private int finalScore;
    private double progress;

    private Reservation reservation;
    private PuzzleAttempt[] puzzleAttempts;
    private SessionObserver[] sessionObservers;
    private ScoringStrategy scoringStrategy;

    public Session(String sessionId, SessionStatusEnum status, LocalDateTime startTime,
                   Reservation reservation, ScoringStrategy scoringStrategy) {
        this.sessionId = sessionId;
        this.status = status;
        this.startTime = startTime;
        this.endTime = null;
        this.finalScore = 0;
        this.progress = 0.0;
        this.reservation = reservation;
        this.puzzleAttempts = new PuzzleAttempt[0];
        this.sessionObservers = new SessionObserver[0];
        this.scoringStrategy = scoringStrategy;
    }

    public PuzzleAttempt startPuzzleAttempt(Puzzle puzzle) {
        if (puzzle == null || status != SessionStatusEnum.ACTIVE) return null;
        for (PuzzleAttempt existing : puzzleAttempts) {
            if (existing.getPuzzle() == puzzle) return existing;
        }
        PuzzleAttempt attempt = new PuzzleAttempt(puzzle);
        puzzleAttempts = Arrays.copyOf(puzzleAttempts, puzzleAttempts.length + 1);
        puzzleAttempts[puzzleAttempts.length - 1] = attempt;
        return attempt;
    }

    private boolean ownsAttempt(PuzzleAttempt attempt) {
        for (PuzzleAttempt current : puzzleAttempts) if (current == attempt) return true;
        return false;
    }

    public boolean submitAnswer(PuzzleAttempt attempt, String answer) {
        if (status != SessionStatusEnum.ACTIVE || attempt == null || !ownsAttempt(attempt) || attempt.isCompleted()) {
            return false;
        }
        boolean correct = attempt.getPuzzle().checkAnswer(answer);
        attempt.increaseAttempts();
        if (correct) {
            attempt.complete();
            updateProgress();
            notifyObservers();
        }
        return correct;
    }

    public Hint useHint(PuzzleAttempt attempt) {
        if (status != SessionStatusEnum.ACTIVE || attempt == null || !ownsAttempt(attempt) || attempt.isCompleted()) {
            return null;
        }
        int index = attempt.getHintsUsed();
        Hint hint = attempt.getPuzzle().getHint(index);
        if (hint == null) return null;
        attempt.increaseHintsUsed();
        notifyObservers();
        return hint;
    }

    private void updateProgress() {
        int totalPuzzles = reservation != null && reservation.getRoom() != null
                ? reservation.getRoom().getPuzzles().length : 0;
        if (totalPuzzles == 0) {
            progress = 0.0;
            return;
        }
        int completed = 0;
        for (PuzzleAttempt attempt : puzzleAttempts) if (attempt.isCompleted()) completed++;
        progress = Math.min(100.0, (completed * 100.0) / totalPuzzles);
    }

    public boolean allPuzzlesCompleted() {
        return progress >= 100.0;
    }

    public void completeSession() {
        if (status != SessionStatusEnum.ACTIVE) return;
        if (scoringStrategy != null) finalScore = scoringStrategy.calculateScore(this);
        endTime = LocalDateTime.now();
        status = SessionStatusEnum.COMPLETED;
        updateProgress();
        notifyObservers();
    }

    public void timeoutSession() {
        if (status != SessionStatusEnum.ACTIVE) return;
        if (scoringStrategy != null) finalScore = scoringStrategy.calculateScore(this);
        endTime = LocalDateTime.now();
        status = SessionStatusEnum.TIMED_OUT;
        updateProgress();
        notifyObservers();
    }

    public void addObserver(SessionObserver observer) {
        if (observer == null) return;
        for (SessionObserver current : sessionObservers) if (current == observer) return;
        sessionObservers = Arrays.copyOf(sessionObservers, sessionObservers.length + 1);
        sessionObservers[sessionObservers.length - 1] = observer;
    }

    public void removeObserver(SessionObserver observer) {
        sessionObservers = Arrays.stream(sessionObservers)
                .filter(current -> current != observer)
                .toArray(SessionObserver[]::new);
    }

    public void notifyObservers() {
        for (SessionObserver observer : sessionObservers.clone()) observer.update(this);
    }

    public String getSessionId() { return sessionId; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getStartedAt() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public SessionStatusEnum getStatus() { return status; }
    public int getFinalScore() { return finalScore; }
    public int getScore() { return finalScore; }
    public double getProgress() { return progress; }
    public Reservation getReservation() { return reservation; }
    public PuzzleAttempt[] getPuzzleAttempts() { return puzzleAttempts.clone(); }
    public ScoringStrategy getScoringStrategy() { return scoringStrategy; }

    public void setScoringStrategy(ScoringStrategy strategy) {
        if (status != SessionStatusEnum.ACTIVE) {
            throw new IllegalStateException("Cannot change scoring strategy after the session ends");
        }
        if (strategy == null) throw new IllegalArgumentException("Scoring strategy cannot be null");
        scoringStrategy = strategy;
    }
}
