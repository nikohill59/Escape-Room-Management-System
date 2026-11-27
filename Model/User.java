package Model;

import java.time.LocalDate;

public class User {

    private String userId;
    private String name;
    private String email;
    private String passwordHash;
    private LocalDate dateOfBirth;

    public User(String userId, String name, String email, String passwordHash, LocalDate dateOfBirth) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.dateOfBirth = dateOfBirth;
    }

    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
}
