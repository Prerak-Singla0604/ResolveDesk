package com.resolvedesk;

import com.resolvedesk.ticket.Ticket;
import com.resolvedesk.ticket.TicketCategory;
import com.resolvedesk.ticket.TicketComment;
import com.resolvedesk.ticket.TicketCommentRepository;
import com.resolvedesk.ticket.TicketPriority;
import com.resolvedesk.ticket.TicketRepository;
import com.resolvedesk.ai.AiSource;
import com.resolvedesk.security.JwtService;
import com.resolvedesk.security.SecurityUser;
import com.resolvedesk.user.Role;
import com.resolvedesk.user.User;
import com.resolvedesk.user.UserRepository;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Fails if listing tickets or comments goes back to running one query per related user. */
@SpringBootTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@AutoConfigureMockMvc
class QueryCountIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private TicketCommentRepository commentRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    void ticketListDoesNotQueryEachUserSeparately() throws Exception {
        User agent = createUser(Role.AGENT);
        for (int i = 0; i < 5; i++) {
            createTicket(createUser(Role.CUSTOMER), createUser(Role.AGENT));
        }

        // Authentication lookup, ticket page, and an optional count query.
        assertThat(countStatements("/api/tickets?size=100", agent)).isLessThanOrEqualTo(3);
    }

    @Test
    void ticketDetailDoesNotQueryEachCommentAuthorSeparately() throws Exception {
        User agent = createUser(Role.AGENT);
        Ticket ticket = createTicket(createUser(Role.CUSTOMER), null);
        for (int i = 0; i < 5; i++) {
            commentRepository.save(new TicketComment(ticket, createUser(Role.AGENT), "Note " + i, false, false));
        }

        // Authentication lookup, ticket, comments with authors, and the ticket creator.
        assertThat(countStatements("/api/tickets/" + ticket.getId(), agent)).isLessThanOrEqualTo(4);
    }

    private long countStatements(String url, User user) throws Exception {
        String token = jwtService.generateToken(new SecurityUser(user));
        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();
        mockMvc.perform(get(url).header("Authorization", "Bearer " + token)).andExpect(status().isOk());
        return statistics.getPrepareStatementCount();
    }

    private User createUser(Role role) {
        return userRepository.save(new User("Query Test", "q-" + UUID.randomUUID() + "@test.com", "unused", role));
    }

    private Ticket createTicket(User creator, User assignee) {
        Ticket ticket = new Ticket("Query count ticket", "Used to count SQL statements", creator);
        ticket.applyAiTriage(TicketCategory.GENERAL, TicketPriority.LOW, "reply", "reason", AiSource.RULES);
        ticket.setAssignedTo(assignee);
        return ticketRepository.save(ticket);
    }
}
