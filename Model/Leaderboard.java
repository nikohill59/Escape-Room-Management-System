package Model;

import java.time.LocalDateTime;
import java.util.Arrays;
import Observers.SessionObserver;
import enums.SessionStatusEnum;

public class Leaderboard implements SessionObserver {

    private String leaderboardId;
    private String name;
    private LocalDateTime lastUpdated;
    private LeaderboardEntry[] ranking;

    public Leaderboard(String leaderboardId, String name) {
        this.leaderboardId = leaderboardId;
        this.name = name;
        this.lastUpdated = LocalDateTime.now();
        this.ranking = new LeaderboardEntry[0];
    }

    public void addTeam(Team team, int score) {
        if (team == null) throw new IllegalArgumentException("Team cannot be null");
        if (findTeam(team) != null) throw new IllegalArgumentException("Team already exists");
        ranking = Arrays.copyOf(ranking, ranking.length + 1);
        ranking[ranking.length - 1] = new LeaderboardEntry(team, score);
        sortRanking();
        lastUpdated = LocalDateTime.now();
    }

    public LeaderboardEntry findTeam(Team team) {
        if (team == null) return null;
        for (LeaderboardEntry entry : ranking) {
            if (entry.getTeam() == team || entry.getTeam().getTeamId().equals(team.getTeamId())) return entry;
        }
        return null;
    }

    public void updateScore(Team team, int score) {
        LeaderboardEntry entry = findTeam(team);
        if (entry == null) addTeam(team, score);
        else {
            if (score > entry.getScore()) entry.setScore(score);
            sortRanking();
            lastUpdated = LocalDateTime.now();
        }
    }

    public void removeTeam(Team team) {
        ranking = Arrays.stream(ranking)
                .filter(entry -> entry.getTeam() != team)
                .toArray(LeaderboardEntry[]::new);
        lastUpdated = LocalDateTime.now();
    }

    private void sortRanking() {
        Arrays.sort(ranking, (a, b) -> Integer.compare(b.getScore(), a.getScore()));
    }

    @Override
    public void update(Session session) {
        if (session == null || session.getReservation() == null) return;
        if (session.getStatus() != SessionStatusEnum.COMPLETED
                && session.getStatus() != SessionStatusEnum.TIMED_OUT) return;
        Team team = session.getReservation().getTeam();
        if (team != null) updateScore(team, session.getFinalScore());
    }

    public String getLeaderboardId() { return leaderboardId; }
    public String getName() { return name; }
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public LeaderboardEntry[] getRanking() { return ranking.clone(); }
}
