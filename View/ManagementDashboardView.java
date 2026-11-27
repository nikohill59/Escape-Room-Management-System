package View;

import java.util.Scanner;
import Controller.ManagementController;
import Controller.ReportController;
import Model.Leaderboard;
import Model.LeaderboardEntry;
import Model.Reservation;
import Model.Room;
import Model.Team;

public class ManagementDashboardView {

    private int selectedMenuOption;
    private String message;
    private final ManagementController managementController;
    private final ReportController reportController;
    private final Scanner scanner;

    public ManagementDashboardView(ManagementController managementController, ReportController reportController,
                                   Scanner scanner) {
        this.managementController = managementController;
        this.reportController = reportController;
        this.scanner = scanner;
    }

    public void displayRoomManagementPanel(Room[] rooms) {
        boolean running = true;
        while (running) {
            System.out.println("\n========== MANAGEMENT DASHBOARD ==========");
            System.out.println("1. View Reservations");
            System.out.println("2. View Room Leaderboard");
            System.out.println("3. Exit");
            System.out.print("Select an option: ");
            String input = scanner.nextLine().trim();
            try { selectedMenuOption = Integer.parseInt(input); } catch (NumberFormatException e) { selectedMenuOption = -1; }
            switch (selectedMenuOption) {
                case 1 -> displayReservations();
                case 2 -> {
                    if (rooms == null || rooms.length == 0) {
                        message = "No rooms are available.";
                        System.out.println(message);
                        break;
                    }
                    System.out.print("Enter room name: ");
                    String roomName = scanner.nextLine().trim();
                    Room found = null;
                    for (Room room : rooms) if (room != null && room.getRoomName().equalsIgnoreCase(roomName)) found = room;
                    if (found == null) System.out.println("Room not found: " + roomName);
                    else displayLeaderboard(found);
                }
                case 3 -> running = false;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    public void displayReservations() {
        Reservation[] reservations = managementController.getReservations();
        System.out.println("\n========== RESERVATIONS ==========");
        if (reservations.length == 0) {
            System.out.println("No reservations found.");
            return;
        }
        for (Reservation reservation : reservations) {
            Team team = reservation.getTeam();
            Room room = reservation.getRoom();
            System.out.println("\nReservation: " + reservation.getReservationId());
            System.out.println("Team: " + (team != null ? team.getName() : "Unknown"));
            System.out.println("Room: " + (room != null ? room.getRoomName() : "Unknown"));
            System.out.println("Start: " + reservation.getStartDateTime());
            System.out.println("Status: " + reservation.getStatus());
        }
    }

    public void displayLeaderboard(Room room) {
        Leaderboard leaderboard = reportController.getLeaderboard(room);
        if (leaderboard == null) return;
        LeaderboardEntry[] ranking = leaderboard.getRanking();
        System.out.println("\n========== LEADERBOARD ==========");
        for (int i = 0; i < ranking.length; i++) {
            System.out.println((i + 1) + ". " + ranking[i].getTeam().getName() + " - " + ranking[i].getScore() + " points");
        }
    }

    public String getMessage() { return message; }
}
