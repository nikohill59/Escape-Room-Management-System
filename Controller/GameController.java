package Controller;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;
import Model.Hint;
import Model.Puzzle;
import Model.PuzzleAttempt;
import Model.Reservation;
import Model.Room;
import Model.Session;
import Observers.SessionObserver;
import enums.SessionStatusEnum;

public class GameController {

    private String currentSessionId;
    private int remainingTime;
    private Session session;
    private PuzzleAttempt currentAttempt;

    public Session startSession(Reservation reservation, SessionObserver... observers) {
        if (reservation == null || !reservation.canStartSession() || reservation.getRoom() == null) return null;
        Room room = reservation.getRoom();
        if (!room.isActive()) return null;

        currentSessionId = "S-" + UUID.randomUUID().toString().substring(0, 8);
        remainingTime = room.getTimeLimitMinutes() * 60;
        session = new Session(currentSessionId, SessionStatusEnum.ACTIVE, LocalDateTime.now(), reservation,
                room.getScoringStrategy());

        session.addObserver(room.getLeaderboard());
        if (observers != null) for (SessionObserver observer : observers) session.addObserver(observer);
        return session;
    }

    public PuzzleAttempt startPuzzle(Puzzle puzzle) {
        if (!isSessionActive() || puzzle == null || !updateTimer()) return null;
        Room room = session.getReservation().getRoom();
        if (!room.containsPuzzle(puzzle)) return null;
        currentAttempt = session.startPuzzleAttempt(puzzle);
        return currentAttempt;
    }

    public boolean submitAnswer(String answer) {
        if (!isSessionActive() || currentAttempt == null || !updateTimer()) return false;
        boolean correct = session.submitAnswer(currentAttempt, answer);
        if (correct && session.allPuzzlesCompleted()) completeSession();
        return correct;
    }

    public Hint requestHint() {
        if (!isSessionActive() || currentAttempt == null || !updateTimer()) return null;
        return session.useHint(currentAttempt);
    }

    public boolean updateTimer() {
        if (!isSessionActive()) return false;
        Room room = session.getReservation().getRoom();
        long elapsed = Duration.between(session.getStartTime(), LocalDateTime.now()).getSeconds();
        remainingTime = Math.max(0, room.getTimeLimitMinutes() * 60 - (int) elapsed);
        if (remainingTime == 0) {
            session.timeoutSession();
            return false;
        }
        return true;
    }

    public Session completeSession() {
        if (session == null) return null;
        if (session.getStatus() == SessionStatusEnum.ACTIVE) session.completeSession();
        return session;
    }

    private boolean isSessionActive() {
        return session != null && session.getStatus() == SessionStatusEnum.ACTIVE;
    }

    public Session getSession() { return session; }
    public String getCurrentSessionId() { return currentSessionId; }
    public int getRemainingTime() { updateTimer(); return remainingTime; }
}
