package Model;

import Strategy.ScoringStrategy;

public class Room {

    private String roomId;
    private String name;
    private String theme;
    private int capacity;
    private int minimumAge;
    private boolean active;

    private int timeLimitMinutes;
    private Puzzle[] puzzles;
    private ScoringStrategy scoringStrategy;
    private Leaderboard leaderboard;

    public Room(String roomId, String name, String theme, int capacity, int minimumAge, boolean active,
                int timeLimitMinutes, Puzzle[] puzzles, ScoringStrategy scoringStrategy) {
        this.roomId = roomId;
        this.name = name;
        this.theme = theme;
        this.capacity = capacity;
        this.minimumAge = minimumAge;
        this.active = active;
        this.timeLimitMinutes = timeLimitMinutes;
        this.puzzles = puzzles != null ? puzzles.clone() : new Puzzle[0];
        this.scoringStrategy = scoringStrategy;
        this.leaderboard = new Leaderboard("LB-" + roomId, name + " Leaderboard");
    }

    public int calculateScore(Session session) {
        if (scoringStrategy == null) return 0;
        return scoringStrategy.calculateScore(session);
    }

    public boolean containsPuzzle(Puzzle target) {
        if (target == null) return false;
        for (Puzzle current : puzzles) if (current == target) return true;
        return false;
    }

    public String getRoomId() { return roomId; }
    public String getName() { return name; }
    public String getRoomName() { return name; }
    public String getTheme() { return theme; }
    public int getCapacity() { return capacity; }
    public int getMinimumAge() { return minimumAge; }
    public boolean isActive() { return active; }
    public int getTimeLimitMinutes() { return timeLimitMinutes; }
    public Puzzle[] getPuzzles() { return puzzles.clone(); }
    public ScoringStrategy getScoringStrategy() { return scoringStrategy; }
    public void setScoringStrategy(ScoringStrategy scoringStrategy) {
        if (scoringStrategy == null) throw new IllegalArgumentException("Scoring strategy cannot be null");
        this.scoringStrategy = scoringStrategy;
    }
    public Leaderboard getLeaderboard() { return leaderboard; }
}
