package edu.minneapolis.lab_11;

import jakarta.validation.Valid;
import org.springframework.boot.Banner;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Controller
public class TicketController {

    private TicketRepository ticketRepository;

    public TicketController(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @GetMapping("/")
    public String addTicket(Model model) {
        model.addAttribute("ticket", new Ticket());
        return "new_ticket_form";
    }

    @PostMapping("/")
    public String addTicket(@Valid Ticket ticket, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("errors", ErrorUtils.createErrorMap(bindingResult.getFieldErrors()));
            return "new_ticket_form";
        } else {
            ticket.setDateReported(LocalDate.now());
            ticketRepository.save(ticket);
            return "redirect:/openTicketList";
        }

    }

    // TODO Create controller method for getting the list of open tickets, sorted by oldest created
    @GetMapping("/openTicketList")
    public String openTicketList(Model model) {

        List<Ticket> openTickets = ticketRepository.findByIsOpenIsTrueOrderByDateReportedAsc();
        model.addAttribute("ticketList", openTickets);
        long ticketCount = ticketRepository.countByIsOpenIsTrue();
        model.addAttribute("ticketCount", ticketCount);
        return "open_ticket_list";
    }

    // TODO Create controller method for post request to resolve ticket
    @PostMapping("/resolve/{id}")
    public String resolveTicket(@PathVariable int id) {
        Ticket ticketFromDB = ticketRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        ticketFromDB.setIsOpen(false);
        ticketFromDB.setDateResolved(LocalDate.now());
        ticketRepository.save(ticketFromDB);
        return "redirect:/resolvedTicketList";
    }

    // TODO Create controller method for getting the list of resolved tickets, sorted by most recently resolved
    @GetMapping("/resolvedTicketList")
    public String resolvedTicketList(Model model) {

        List<Ticket> resolvedTickets = ticketRepository.findByIsOpenIsFalseOrderByDateResolvedDesc();
        model.addAttribute("ticketList", resolvedTickets);
        long ticketCount = ticketRepository.countByIsOpenIsFalse();
        model.addAttribute("ticketCount", ticketCount);
        return "resolved_ticket_list";
    }
}
