package Controller;

import Model.Admin;
import Model.Customer;
import Model.GameMaster;
import Model.User;
import enums.UserActionsEnum;

public class AuthController {

    private User[] users;
    private User currentUser;
    private String currentUserId;
    private boolean authenticated;

    public AuthController(User[] users) {
        this.users = users != null ? users.clone() : new User[0];
        this.authenticated = false;
    }

    public User login(String email, String password) {
        if (email == null || password == null) return null;
        for (User user : users) {
            if (user != null
                    && user.getEmail().equalsIgnoreCase(email.trim())
                    && user.getPasswordHash().equals(password)) {
                currentUser = user;
                currentUserId = user.getUserId();
                authenticated = true;
                return user;
            }
        }
        logout();
        return null;
    }

    public void logout() {
        currentUser = null;
        currentUserId = null;
        authenticated = false;
    }

    public boolean canAccess(User user, UserActionsEnum action) {
        if (user == null || action == null) return false;
        if (user instanceof Admin) return true;
        if (user instanceof GameMaster) {
            return action == UserActionsEnum.MANAGE_RESERVATIONS
                    || action == UserActionsEnum.START_SESSION
                    || action == UserActionsEnum.VIEW_REPORTS;
        }
        if (user instanceof Customer) return action == UserActionsEnum.PLAY_SESSION;
        return false;
    }

    public User getCurrentUser() { return currentUser; }
    public String getCurrentUserId() { return currentUserId; }
    public boolean isAuthenticated() { return authenticated; }
}
