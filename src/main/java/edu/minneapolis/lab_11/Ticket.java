package edu.minneapolis.lab_11;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private boolean isOpen = true;

    @NotNull
    @NotBlank(message = "Reporter must be entered")
    private String reporter;

    @NotNull
    @NotBlank(message = "Description must be entered")
    private String description;

    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @PastOrPresent(message = "Date reported must be now or in the past")
    private LocalDate dateReported = LocalDate.now();

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @PastOrPresent(message = "Date resolved must be now or in the past")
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
