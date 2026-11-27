package Model;

public class Hint {

    private String hintId;
    private String text;
    private int orderNumber;
    private int pointPenalty;

    public Hint(String hintId, String text, int orderNumber, int pointPenalty) {
        this.hintId = hintId;
        this.text = text;
        this.orderNumber = orderNumber;
        this.pointPenalty = pointPenalty;
    }

    public String getHintId() { return hintId; }
    public String getText() { return text; }
    public String getHint() { return text; }
    public int getOrderNumber() { return orderNumber; }
    public int getPointPenalty() { return pointPenalty; }
}
