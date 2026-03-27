// ============================================================
//  TicketRepository.java
//  In-memory data store for tickets and agents.
//
//  Acts as the application's "database".  The ticket list is
//  an ObservableList so the JavaFX TableView refreshes
//  automatically whenever tickets are added or removed.
// ============================================================

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Singleton-style repository (one instance shared by the whole app)
 * that holds:
 * <ul>
 *   <li>An {@link ObservableList} of {@link Ticket} objects — the
 *       TableView binds directly to this list.</li>
 *   <li>A plain {@link List} of {@link SupportAgent} objects —
 *       used to populate the "Assign To" dropdown.</li>
 * </ul>
 *
 * <p>No persistence layer is used; all data lives in RAM for
 * the duration of the application session.</p>
 */
public class TicketRepository {

    // Observable so the TableView auto-updates on add / remove
    private final ObservableList<Ticket> tickets =
            FXCollections.observableArrayList();

    // Agents are static for this demo; extend here for a real system
    private final List<SupportAgent> agents = new ArrayList<>();

    // ────────────────────────────────────────────────────────────────────
    //  Constructor — seed demo agents
    // ────────────────────────────────────────────────────────────────────

    public TicketRepository() {
        agents.add(new SupportAgent("A01", "Alice Chen"));
        agents.add(new SupportAgent("A02", "Bob Martinez"));
        agents.add(new SupportAgent("A03", "Carol Singh"));
    }

    // ────────────────────────────────────────────────────────────────────
    //  Ticket operations
    // ────────────────────────────────────────────────────────────────────

    /**
     * Persist a newly created ticket.
     * The ObservableList notifies the bound TableView immediately.
     *
     * @param ticket The ticket to add.
     */
    public void addTicket(Ticket ticket) {
        tickets.add(ticket);
    }

    /**
     * Return the live observable ticket list.
     * The TableView should call {@code setItems(repo.getTickets())}
     * once; after that it updates itself automatically.
     *
     * @return Mutable observable list of all tickets.
     */
    public ObservableList<Ticket> getTickets() {
        return tickets;
    }

    // ────────────────────────────────────────────────────────────────────
    //  Agent operations
    // ────────────────────────────────────────────────────────────────────

    /**
     * Return an unmodifiable view of all support agents.
     * Used to populate the "Assign To" ComboBox.
     *
     * @return Read-only list of agents.
     */
    public List<SupportAgent> getAgents() {
        return Collections.unmodifiableList(agents);
    }

    // ────────────────────────────────────────────────────────────────────
    //  Statistics helpers  (used by the stat cards in the header)
    // ────────────────────────────────────────────────────────────────────

    /**
     * Count tickets that currently have the given status.
     *
     * @param s The status to filter by.
     * @return Number of matching tickets.
     */
    public long countByStatus(TicketStatus s) {
        return tickets.stream()
                      .filter(t -> t.getStatus() == s)
                      .count();
    }
}
