import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Scanner;

import Controller.AuthController;
import Controller.GameController;
import Controller.ManagementController;
import Controller.ReportController;
import Model.Admin;
import Model.Customer;
import Model.GameMaster;
import Model.Hint;
import Model.Puzzle;
import Model.Reservation;
import Model.Room;
import Model.Session;
import Model.Team;
import Model.User;
import Strategy.StandardScoring;
import Strategy.TimeWeightedScoring;
import View.AuthView;
import View.ConsoleView;
import View.GameSessionView;
import View.ManagementDashboardView;
import enums.ReservationStatusEnum;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        User admin = new Admin("U001", "Alice Administrator", "alice@example.com", "admin123",
                LocalDate.of(1985, 2, 10), "Full");
        User gameMaster = new GameMaster("U002", "Bob GameMaster", "bob@example.com", "gm123",
                LocalDate.of(1990, 7, 22), "GM001");
        Customer customer1 = new Customer("U003", "Charlie Customer", "charlie@example.com", "customer123",
                LocalDate.of(2000, 5, 15));
        Customer customer2 = new Customer("U004", "Diana Customer", "diana@example.com", "customer456",
                LocalDate.of(1999, 8, 20));
        User[] users = { admin, gameMaster, customer1, customer2 };

        Hint[] libraryHints = {
                new Hint("H001", "Think about the number of months in a year.", 1, 5),
                new Hint("H002", "The answer is a number.", 2, 5),
                new Hint("H003", "There are twelve months in a year.", 3, 10)
        };
        Puzzle libraryPuzzle = new Puzzle("P001", "Calendar Puzzle", "How many months are there in a year?",
                new String[] { "12", "twelve" }, "Easy", 100, libraryHints);

        Hint[] logicHints = {
                new Hint("H004", "Think about the days of the week.", 1, 5),
                new Hint("H005", "A week has seven days.", 2, 10)
        };
        Puzzle logicPuzzle = new Puzzle("P002", "Week Puzzle", "How many days are there in a week?",
                new String[] { "7", "seven" }, "Easy", 100, logicHints);

        Hint[] mathHints = {
                new Hint("H006", "Try multiplying the two numbers.", 1, 5),
                new Hint("H007", "6 multiplied by 7 gives the answer.", 2, 10)
        };
        Puzzle mathPuzzle = new Puzzle("P003", "Multiplication Puzzle", "What is 6 multiplied by 7?",
                new String[] { "42", "forty two", "forty-two" }, "Medium", 125, mathHints);

        Room libraryRoom = new Room("RM001", "The Library", "Mystery", 8, 12, true, 30,
                new Puzzle[] { libraryPuzzle, logicPuzzle }, new StandardScoring());
        Room laboratoryRoom = new Room("RM002", "The Laboratory", "Science", 6, 14, true, 45,
                new Puzzle[] { mathPuzzle }, new TimeWeightedScoring());
        Room[] rooms = { libraryRoom, laboratoryRoom };

        Team team = new Team("T001", "The Brainy Bunch", LocalDate.now(), new Customer[] { customer1, customer2 });

        AuthController authController = new AuthController(users);
        GameController gameController = new GameController();
        ManagementController managementController = new ManagementController();
        ReportController reportController = new ReportController(null);

        Reservation reservation = managementController.createReservation(
                LocalDateTime.now(), LocalDateTime.now().plusHours(1), ReservationStatusEnum.CONFIRMED,
                2, team, libraryRoom);

        AuthView authView = new AuthView(authController, scanner);
        GameSessionView gameView = new GameSessionView(gameController, scanner);
        ManagementDashboardView managementView = new ManagementDashboardView(managementController, reportController, scanner);
        ConsoleView consoleView = new ConsoleView();

        System.out.println("=================================");
        System.out.println("   ESCAPE ROOM MANAGEMENT SYSTEM");
        System.out.println("=================================");
        System.out.println("Demo customer: charlie@example.com / customer123");

        consoleView.showView("Authentication");
        User loggedIn = authView.displayLoginForm();
        if (loggedIn == null) {
            scanner.close();
            return;
        }

        consoleView.showView("Management Dashboard");
        managementView.displayReservations();

        consoleView.showView("Game Session");
        Session completedSession = gameView.playSession(reservation, libraryRoom.getPuzzles());
        if (completedSession != null) reportController.addSession(completedSession);

        consoleView.showView("Leaderboard");
        managementView.displayLeaderboard(libraryRoom);

        scanner.close();
    }
}
