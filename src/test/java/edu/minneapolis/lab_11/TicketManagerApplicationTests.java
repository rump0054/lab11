package edu.minneapolis.lab_11;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.transaction.TestTransaction;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;


import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
class TicketManagerApplicationTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private TicketRepository ticketRepository;

    final static int TIMEOUT = 60;  // seconds


    // This method runs after every single @Test method
    @AfterEach
    public void tearDown() {
        jdbcTemplate.execute("TRUNCATE TABLE TICKET");
    }


    @Test
    @Timeout(value = TIMEOUT, unit = TimeUnit.SECONDS)
    public void testEntityValidation() throws Exception {
        LocalDate today   = LocalDate.now();
        LocalDate yesterday = LocalDate.now().minusDays(1);
        LocalDate tomorrow = LocalDate.now().plusDays(1);

        List<Ticket> invalidTickets = List.of(
            new Ticket(false, "bob", "server down", yesterday, tomorrow),   // resolved tomorrow
            new Ticket(false, "bob", "server down", tomorrow, tomorrow),  // reported tomorrow
            new Ticket(false, "bob", "server down", null, today),  // null reported
            new Ticket(false, "bob", "server down", tomorrow, null),  // resolved null
            new Ticket(false, "", "server down", yesterday, today),  // empty reporter
            new Ticket(false, "    ", "server down", yesterday, today),  // empty reporter
            new Ticket(false, null, "server down", yesterday, today),  // null reporter
            new Ticket(false, "bob", "    ", yesterday, today),  // empty description
            new Ticket(false, "bob", "", yesterday, today),  // empty description
            new Ticket(false, "bob", null, yesterday, today),  // null description
            new Ticket(false, null, null, null, null)  // everything missing
        );

        for (Ticket ticket : invalidTickets) {
            assertThrows(jakarta.validation.ConstraintViolationException.class, () ->  ticketRepository.save(ticket));
        }


    }

    @Test
    @Timeout(value = TIMEOUT, unit = TimeUnit.SECONDS)
    public void homepageContentsTest() throws Exception {

        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("new_ticket_form"))
                .andExpect(model().attributeExists("ticket"));

        // this does not check if the correct form elements, navigation ect. are there
    }

    @Test
    @Timeout(value = TIMEOUT, unit = TimeUnit.SECONDS)
    public void homepageContentsFormValidTicketAddedAndRedirectsToOpenTickets() throws Exception {

        String redirectUrl = mvc.perform(post("/")
                        .param("reporter", "bob")
                        .param("description", "server down"))
                .andExpect(status().isFound())
                .andExpect(view().name("redirect:/openTicketList"))
                .andExpect(redirectedUrl("/openTicketList"))
                .andReturn()
                .getResponse()
                .getHeader("Location");

        LocalDate now = LocalDate.now();

        String sql = "select count(*) from ticket where reporter = 'bob' and description = 'server down'";

        Integer count = jdbcTemplate.queryForObject(
                sql,
                Integer.class);

        assertThat(count).isEqualTo(1);

        String sqlOb = "select * from ticket where reporter = 'bob' and description = 'server down'";

        Ticket t = jdbcTemplate.queryForObject(sqlOb, new BeanPropertyRowMapper<>(Ticket.class));
        assertThat(t.getDescription()).isEqualTo("server down");
        assertThat(t.getReporter()).isEqualTo("bob");
        assertThat(t.getDateReported()).isEqualTo(now);
        assertThat(t.isOpen()).isTrue();
        assertThat(t.getDateResolved()).isNull();

        // TODO assert ticket shown on result page

        Map<String, Object> model = mvc.perform(get(redirectUrl))
                .andExpect(status().isOk())
                .andExpect(view().name("open_ticket_list"))
                .andExpect(model().attributeExists("ticketList"))
                .andExpect(model().attribute("ticketCount", 1L))
                .andReturn()
                .getModelAndView()
                .getModel();

        List<Ticket> tickets = (List<Ticket>) model.get("ticketList");
        assertThat(tickets.size()).isEqualTo(1);
        Ticket ticket = tickets.get(0);
        assertThat(ticket.getDescription()).isEqualTo("server down");
        assertThat(ticket.getReporter()).isEqualTo("bob");
        assertThat(ticket.getDateReported()).isEqualTo(now);
        assertThat(ticket.isOpen()).isTrue();
        assertThat(ticket.getDateResolved()).isNull();


    }




    @Test
    @Timeout(value = TIMEOUT, unit = TimeUnit.SECONDS)
    public void homepageContentsFormInvalidDataRejected() throws Exception {

        String[][] invalids = {
                new String[] {"", ""},
                new String[] {"   ", ""},
                new String[] {"", "   "},
                new String[] {"bob", ""},
                new String[] {"bob", "   "},
                new String[] {"", "server down"},
                new String[] {"   ", "server down"},
        };

        for (String[] invalid: invalids) {
            mvc.perform(post("/")
                            .param("reporter", invalid[0])
                            .param("description", invalid[1]))
                    .andExpect(status().isOk())
                    .andExpect(view().name("new_ticket_form"))
                    .andReturn();

            String sql = "select count(*) from ticket";

            Integer count = jdbcTemplate.queryForObject(
                    sql,
                    Integer.class);

            assertThat(count).isEqualTo(0);
        }
    }


    @Test
    @Timeout(value = TIMEOUT, unit = TimeUnit.SECONDS)
    public void openTicketList() throws Exception {

        String now_less_two = LocalDate.now().minusDays(2).toString();
        String now_less_three = LocalDate.now().minusDays(3).toString();

        Ticket ticket1 = new Ticket(true, "bob", "server down", LocalDate.now().minusDays(2), null);
        Ticket ticket2 = new Ticket(true, "miriam", "wifi not working", LocalDate.now().minusDays(3), null);

        ticketRepository.saveAll(List.of(ticket1, ticket2));

        TestTransaction.flagForCommit();
        TestTransaction.end();

        TestTransaction.start();

        ModelAndView mav = mvc.perform(get("/openTicketList"))
                .andExpect(status().isOk())
                .andExpect(view().name("open_ticket_list"))
                .andExpect(model().attributeExists("ticketCount"))
                .andExpect(model().attribute("ticketCount", 2L))
                .andExpect(model().attributeExists("ticketList"))
                .andExpect(content().string(containsString("bob")))
                .andExpect(content().string(containsString("miriam")))
                .andExpect(content().string(containsString("server down")))
                .andExpect(content().string(containsString("wifi not working")))
                .andExpect(content().string(containsString(now_less_two)))
                .andExpect(content().string(containsString(now_less_three)))
                .andReturn().getModelAndView();

        Map<String, Object> model = mav.getModel();
        List<Ticket> ticketList = (List<Ticket>) model.get("ticketList");
        assertThat(ticketList.size()).isEqualTo(2);

        assertThat(ticketList.get(0).getId()).isEqualTo(ticket2.getId());  // oldest ticket first
        assertThat(ticketList.get(1).getId()).isEqualTo(ticket1.getId());  // oldest ticket first

    }


    @Test
    @Timeout(value = TIMEOUT, unit = TimeUnit.SECONDS)
    @Transactional
    public void ticketResolvedTestRedirectsToResolvedPage() throws Exception {

        LocalDate now_less_four = LocalDate.now().minusDays(4);
        LocalDate now_less_two = LocalDate.now().minusDays(2);
        LocalDate now = LocalDate.now();

        Ticket ticket1 = new Ticket(true, "bob", "server down", LocalDate.now().minusDays(4), null);
        Ticket ticket2 = new Ticket(true, "miriam", "wifi not working", LocalDate.now().minusDays(2), null);

        ticketRepository.saveAll(List.of(ticket1, ticket2));

        System.out.println(ticket1);

        String redirectUrl = mvc.perform(post("/resolve/" + ticket1.getId()))
                .andExpect(status().isFound())
                .andExpect(view().name("redirect:/resolvedTicketList"))
                .andReturn()
                .getResponse()
                .getHeader("Location");  // the redirect URL


        TestTransaction.flagForCommit();
        TestTransaction.end();

        TestTransaction.start();

        String sqlOb = "select * from ticket where reporter = 'bob' and description = 'server down'";

        Ticket t = jdbcTemplate.queryForObject(sqlOb, new BeanPropertyRowMapper<>(Ticket.class));
        System.out.println(t);
        assertThat(t.getDateReported()).isEqualTo(now_less_four);
        assertThat(t.isOpen()).isFalse();
        assertThat(t.getDateResolved()).isEqualTo(now);

        // Open ticket is still open with no resolved date
        sqlOb = "select * from ticket where reporter = 'miriam' and description = 'wifi not working'";

        t = jdbcTemplate.queryForObject(sqlOb, new BeanPropertyRowMapper<>(Ticket.class));
        assertThat(t.getDateReported()).isEqualTo(now_less_two);
        assertThat(t.isOpen()).isTrue();
        assertThat(t.getDateResolved()).isNull();

        // new request to redirect URL
        mvc.perform(get(redirectUrl))
                .andExpect(status().isOk())
                .andExpect(view().name("resolved_ticket_list"))
                .andExpect(model().attributeExists("ticketCount"))
                .andExpect(model().attribute("ticketCount", 1L))
                .andExpect(model().attributeExists("ticketList"))
                .andExpect(model().attribute("ticketList", hasSize(1)))
                .andExpect(content().string(not(containsString("miriam"))))
                .andExpect(content().string(not(containsString("wifi not working"))))
                .andExpect(content().string(containsString("bob")))
                .andExpect(content().string(containsString("server down")));

    }


    @Test
    @Timeout(value = TIMEOUT, unit = TimeUnit.SECONDS)
    public void ticketResolvedTestNotFound() throws Exception {

        mvc.perform(post("/resolve/100"))
                .andExpect(status().isNotFound());

    }


    @Test
    @Timeout(value = TIMEOUT, unit = TimeUnit.SECONDS)
    public void resolvedTicketList() throws Exception {

        Ticket ticket1 = new Ticket(false, "bob", "server down", LocalDate.now().minusDays(3), LocalDate.now());
        Ticket ticket2 = new Ticket(false, "miriam", "wifi not working", LocalDate.now().minusDays(2), LocalDate.now().minusDays(1));

        ticketRepository.saveAll(List.of(ticket1, ticket2));

        String now = LocalDate.now().toString();
        String now_less_one = LocalDate.now().minusDays(1).toString();
        String now_less_two = LocalDate.now().minusDays(2).toString();
        String now_less_three = LocalDate.now().minusDays(3).toString();

        ModelAndView mav = mvc.perform(get("/resolvedTicketList"))
                .andExpect(status().isOk())
                .andExpect(view().name("resolved_ticket_list"))
                .andExpect(model().attributeExists("ticketCount"))
                .andExpect(model().attribute("ticketCount", 2L))
                .andExpect(model().attributeExists("ticketList"))
                .andExpect(content().string(containsString("bob")))
                .andExpect(content().string(containsString("miriam")))
                .andExpect(content().string(containsString("server down")))
                .andExpect(content().string(containsString("wifi not working")))
                .andExpect(content().string(containsString(now)))
                .andExpect(content().string(containsString(now_less_one)))
                .andExpect(content().string(containsString(now_less_two)))
                .andExpect(content().string(containsString(now_less_three)))
                .andReturn().getModelAndView();

        Map<String, Object> model = mav.getModel();
        List<Ticket> ticketList = (List<Ticket>) model.get("ticketList");
        assertThat(ticketList.size()).isEqualTo(2);
        assertThat(ticketList).isEqualTo(List.of(ticket1, ticket2));


    }



}
