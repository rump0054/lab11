package edu.minneapolis.lab_11;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Integer> {

    // TODO create repository methods for database operations

}