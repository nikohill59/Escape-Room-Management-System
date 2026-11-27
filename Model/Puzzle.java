package Model;

public class Puzzle {

    private String puzzleId;
    private String name;
    private String prompt;
    private String[] answers;
    private String difficulty;
    private int points;
    private Hint[] hints;

    public Puzzle(String puzzleId, String name, String prompt, String[] answers, String difficulty, int points, Hint[] hints) {
        this.puzzleId = puzzleId;
        this.name = name;
        this.prompt = prompt;
        this.answers = answers != null ? answers.clone() : new String[0];
        this.difficulty = difficulty;
        this.points = points;
        this.hints = hints != null ? hints.clone() : new Hint[0];
    }

    public boolean checkAnswer(String answer) {
        if (answer == null) return false;
        String trimmed = answer.trim();
        for (String correctAnswer : answers) {
            if (correctAnswer != null && correctAnswer.equalsIgnoreCase(trimmed)) return true;
        }
        return false;
    }

    public Hint getHint(int index) {
        if (index < 0 || index >= hints.length) return null;
        return hints[index];
    }

    public int getHintPenaltyForCount(int count) {
        int penalty = 0;
        int limit = Math.min(count, hints.length);
        for (int i = 0; i < limit; i++) penalty += hints[i].getPointPenalty();
        return penalty;
    }

    public String getPuzzleId() { return puzzleId; }
    public String getName() { return name; }
    public String getPrompt() { return prompt; }
    public String getAnswer() { return answers.length > 0 ? answers[0] : null; }
    public String[] getAnswers() { return answers.clone(); }
    public String getDifficulty() { return difficulty; }
    public int getPoints() { return points; }
    public int getHintCount() { return hints.length; }
    public Hint[] getHints() { return hints.clone(); }
}
