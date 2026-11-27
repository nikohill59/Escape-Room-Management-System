package Controller;

import java.util.Arrays;
import Model.Leaderboard;
import Model.Puzzle;
import Model.PuzzleAttempt;
import Model.PuzzleStats;
import Model.Room;
import Model.Session;

public class ReportController {

    private String selectedReportType;
    private String selectedTeamId;
    private Session[] sessions;

    public ReportController(Session[] sessions) {
        this.sessions = sessions != null ? sessions.clone() : new Session[0];
    }

    public void addSession(Session session) {
        if (session == null) return;
        sessions = Arrays.copyOf(sessions, sessions.length + 1);
        sessions[sessions.length - 1] = session;
    }

    public Leaderboard getLeaderboard(Room room) {
        selectedReportType = "LEADERBOARD";
        return room != null ? room.getLeaderboard() : null;
    }

    public PuzzleStats getPuzzleStats(Puzzle puzzle) {
        if (puzzle == null) return null;
        selectedReportType = "PUZZLE_STATS";
        PuzzleAttempt[] allAttempts = Arrays.stream(sessions)
                .filter(session -> session != null)
                .flatMap(session -> Arrays.stream(session.getPuzzleAttempts()))
                .filter(attempt -> attempt.getPuzzle() == puzzle)
                .toArray(PuzzleAttempt[]::new);
        return new PuzzleStats(puzzle, allAttempts);
    }

    public String getSelectedReportType() { return selectedReportType; }
    public String getSelectedTeamId() { return selectedTeamId; }
    public void setSelectedTeamId(String selectedTeamId) { this.selectedTeamId = selectedTeamId; }
}
