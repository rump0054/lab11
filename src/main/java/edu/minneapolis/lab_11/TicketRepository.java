package edu.minneapolis.lab_11;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Integer> {

    List<Ticket> findByIsOpenIsTrueOrderByDateReportedAsc();

    List<Ticket> findByIsOpenIsFalseOrderByDateResolvedDesc();

    long countByIsOpenIsTrue();

    long countByIsOpenIsFalse();
}