package Model;

public class LeaderboardEntry {

    private Team team;
    private int score;

    public LeaderboardEntry(Team t, int s) {
        team = t;
        score = s;
    }

    public Team getTeam() {
        return team;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int s) {
        score = s;
    }
}