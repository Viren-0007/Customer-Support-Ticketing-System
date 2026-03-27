// ============================================================
//  Ticket.java
//  Core domain entity representing a single support ticket.
//
//  All fields are exposed as JavaFX Observable Properties so
//  the TableView in SupportTicketApp can observe changes and
//  refresh cells automatically — no manual table.refresh().
// ============================================================

import javafx.beans.property.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * A support ticket raised by a {@link Customer}.
 *
 * <p>Lifecycle: OPEN → IN_PROGRESS → RESOLVED via
 * {@link #advanceStatus()} or {@link #setStatus(TicketStatus)}.</p>
 *
 * <p>JavaFX property accessors follow the standard naming convention
 * required by {@code PropertyValueFactory}:
 * {@code getXxx()}, {@code xxxProperty()}.</p>
 */
public class Ticket {

    // ── Auto-incrementing ticket ID (shared across all instances) ────────
    private static final AtomicInteger ID_GEN = new AtomicInteger(1000);

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd MMM yyyy  HH:mm");

    // ── JavaFX observable properties (TableView binds to these) ─────────
    private final IntegerProperty  ticketId         = new SimpleIntegerProperty();
    private final StringProperty   customerName      = new SimpleStringProperty();
    private final StringProperty   issueDescription  = new SimpleStringProperty();
    private final ObjectProperty<TicketStatus> status =
            new SimpleObjectProperty<>();
    private final StringProperty   createdAt         = new SimpleStringProperty();
    private final StringProperty   assignedAgent     = new SimpleStringProperty();

    // ── Raw back-references (used for logic, not UI binding) ─────────────
    private final Customer customer;
    private SupportAgent   agent;          // null until assigned

    // ────────────────────────────────────────────────────────────────────
    //  Constructor
    // ────────────────────────────────────────────────────────────────────

    /**
     * Create a new ticket. Status starts as OPEN; agent is unassigned.
     *
     * @param customer    The customer raising the ticket.
     * @param description Free-text description of the issue.
     */
    public Ticket(Customer customer, String description) {
        this.customer = customer;

        ticketId        .set(ID_GEN.getAndIncrement());
        customerName    .set(customer.getName());
        issueDescription.set(description);
        status          .set(TicketStatus.OPEN);
        createdAt       .set(LocalDateTime.now().format(FMT));
        assignedAgent   .set("Unassigned");
    }

    // ────────────────────────────────────────────────────────────────────
    //  Plain getters  (required by PropertyValueFactory reflection)
    // ────────────────────────────────────────────────────────────────────

    public int          getTicketId()         { return ticketId.get(); }
    public String       getCustomerName()     { return customerName.get(); }
    public String       getIssueDescription() { return issueDescription.get(); }
    public TicketStatus getStatus()           { return status.get(); }
    public String       getCreatedAt()        { return createdAt.get(); }
    public String       getAssignedAgent()    { return assignedAgent.get(); }

    // ────────────────────────────────────────────────────────────────────
    //  Property accessors  (required by PropertyValueFactory for binding)
    // ────────────────────────────────────────────────────────────────────

    public IntegerProperty                ticketIdProperty()        { return ticketId; }
    public StringProperty                 customerNameProperty()    { return customerName; }
    public StringProperty                 issueDescriptionProperty(){ return issueDescription; }
    public ObjectProperty<TicketStatus>   statusProperty()          { return status; }
    public StringProperty                 createdAtProperty()       { return createdAt; }
    public StringProperty                 assignedAgentProperty()   { return assignedAgent; }

    // ────────────────────────────────────────────────────────────────────
    //  Business methods
    // ────────────────────────────────────────────────────────────────────

    /**
     * Move the ticket to the next state in the lifecycle.
     * Calling this on a RESOLVED ticket is a no-op.
     */
    public void advanceStatus() {
        switch (status.get()) {
            case OPEN        -> status.set(TicketStatus.IN_PROGRESS);
            case IN_PROGRESS -> status.set(TicketStatus.RESOLVED);
            case RESOLVED    -> { /* terminal — do nothing */ }
        }
    }

    /**
     * Directly set the ticket status (used by the agent dropdown).
     *
     * @param s The new {@link TicketStatus}.
     */
    public void setStatus(TicketStatus s) {
        status.set(s);
    }

    /**
     * Assign a support agent to this ticket.
     * Updates the observable {@code assignedAgent} string so the
     * TableView column refreshes automatically.
     *
     * @param a The agent to assign.
     */
    public void assignAgent(SupportAgent a) {
        this.agent = a;
        assignedAgent.set(a.getName());
    }

    // ── Raw object accessors ─────────────────────────────────────────────
    public Customer     getCustomer() { return customer; }
    public SupportAgent getAgent()    { return agent; }    // may be null
}
