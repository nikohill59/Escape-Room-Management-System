package Model;

import java.time.LocalDate;

public class Customer extends User {

    public Customer(String userId, String name, String email, String passwordHash, LocalDate dateOfBirth) {
        super(userId, name, email, passwordHash, dateOfBirth);
    }
}
