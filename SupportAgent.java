// ============================================================
//  SupportAgent.java
//  Represents a support agent who is assigned to tickets.
// ============================================================

/**
 * Immutable value object representing a support team member.
 * Agents are seeded in {@link TicketRepository} and selectable
 * from the "Assign To" dropdown in the UI.
 */
public class SupportAgent {

    private final String agentId;   // e.g. "A01"
    private final String name;      // e.g. "Alice Chen"

    /**
     * @param agentId Unique identifier for this agent.
     * @param name    Human-readable display name.
     */
    public SupportAgent(String agentId, String name) {
        this.agentId = agentId;
        this.name    = name;
    }

    public String getAgentId() { return agentId; }
    public String getName()    { return name; }

    /** Used by ComboBox cells so agents render as their name. */
    @Override
    public String toString() { return name; }
}
