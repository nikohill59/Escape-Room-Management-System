package View;

import java.util.Scanner;
import Controller.AuthController;
import Model.User;

public class AuthView {

    private String emailInput;
    private String passwordInput;
    private String message;
    private final AuthController authController;
    private final Scanner scanner;

    public AuthView(AuthController authController, Scanner scanner) {
        this.authController = authController;
        this.scanner = scanner;
    }

    public User displayLoginForm() {
        System.out.println("\n========== LOGIN ==========");
        System.out.print("Enter email: ");
        emailInput = scanner.nextLine().trim();
        System.out.print("Enter password: ");
        passwordInput = scanner.nextLine();
        User user = authController.login(emailInput, passwordInput);
        message = user == null ? "Login failed. Invalid email or password." : "Login successful!";
        System.out.println("\n" + message);
        if (user != null) displayCurrentUser();
        return user;
    }

    public void displayCurrentUser() {
        User user = authController.getCurrentUser();
        if (user == null) {
            System.out.println("No user is currently logged in.");
            return;
        }
        System.out.println("\n========== USER ==========");
        System.out.println("Name:  " + user.getName());
        System.out.println("Email: " + user.getEmail());
        System.out.println("Type:  " + user.getClass().getSimpleName());
        System.out.println("==========================");
    }

    public void logout() {
        authController.logout();
        message = "Successfully logged out.";
        System.out.println(message);
    }

    public String getMessage() { return message; }
}
