package Model;

import java.time.LocalDate;

public class Admin extends User {

    private String accessLevel;

    public Admin(String userId, String name, String email, String passwordHash, LocalDate dateOfBirth, String accessLevel) {
        super(userId, name, email, passwordHash, dateOfBirth);
        this.accessLevel = accessLevel;
    }

    public String getAccessLevel() { return accessLevel; }
}
