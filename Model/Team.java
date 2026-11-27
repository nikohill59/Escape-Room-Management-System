package Model;

import java.time.LocalDate;

public class Team {

    private String teamId;
    private String name;
    private LocalDate createdDate;
    private Customer[] customers;

    public Team(String teamId, String name, LocalDate createdDate, Customer[] customers) {
        this.teamId = teamId;
        this.name = name;
        this.createdDate = createdDate;
        this.customers = customers != null ? customers.clone() : new Customer[0];
    }

    public String getTeamId() { return teamId; }
    public String getName() { return name; }
    public LocalDate getCreatedDate() { return createdDate; }
    public Customer[] getCustomers() { return customers.clone(); }
}
