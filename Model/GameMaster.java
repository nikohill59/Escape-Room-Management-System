package Model;

import java.time.LocalDate;

public class GameMaster extends User {

    private String employeeId;

    public GameMaster(String userId, String name, String email, String passwordHash, LocalDate dateOfBirth, String employeeId) {
        super(userId, name, email, passwordHash, dateOfBirth);
        this.employeeId = employeeId;
    }

    public String getEmployeeId() { return employeeId; }
}
