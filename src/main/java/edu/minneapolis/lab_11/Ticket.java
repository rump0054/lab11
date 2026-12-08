package edu.minneapolis.lab_11;

import java.time.LocalDate;


public class Ticket {

    private long id;

    private boolean isOpen = true;

    private String reporter;

    private String description;

    private LocalDate dateReported = LocalDate.now();

    private LocalDate dateResolved;


    // Constructors

    public Ticket() {}

    //    This constructor is used by the tests
    public Ticket(boolean isOpen, String reporter, String description, LocalDate dateReported, LocalDate dateResolved) {
        this.isOpen = isOpen;
        this.reporter = reporter;
        this.description = description;
        this.dateReported = dateReported;
        this.dateResolved = dateResolved;
    }

    // Getters and setters

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public boolean isOpen() {
        return isOpen;
    }

    public void setIsOpen(boolean openStatus) {
        isOpen = openStatus;
    }

    public String getReporter() {
        return reporter;
    }

    public void setReporter(String reporter) {
        this.reporter = reporter;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDateReported() {
        return dateReported;
    }

    public void setDateReported(LocalDate dateReported) {
        this.dateReported = dateReported;
    }

    public LocalDate getDateResolved() {
        return dateResolved;
    }

    public void setDateResolved(LocalDate dateResolved) {
        this.dateResolved = dateResolved;
    }

    // toString, for debugging

    @Override
    public String toString() {
        return "Ticket{" +
                "id=" + id +
                ", isOpen=" + isOpen +
                ", reporter='" + reporter + '\'' +
                ", description='" + description + '\'' +
                ", dateReported=" + dateReported +
                ", dateResolved=" + dateResolved +
                '}';
    }
}
