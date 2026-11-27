package View;

public class ConsoleView {

    private String currentView;
    private String message;

    public void showView(String viewName) {
        currentView = viewName;
        message = "Opening " + viewName;
        System.out.println("\n--- " + message + " ---");
    }

    public String getCurrentView() { return currentView; }
    public String getMessage() { return message; }
}
