// ============================================================
//  TicketStatus.java
//  Enum defining the lifecycle states of a support ticket,
//  plus the badge colours used to render each state in the UI.
// ============================================================

/**
 * The three stages a ticket passes through:
 *
 *   OPEN  →  IN_PROGRESS  →  RESOLVED
 *
 * Each constant also carries the CSS colour strings used to
 * render its badge in the TableView status column.
 */
public enum TicketStatus {

    OPEN        ("Open",        "#E8F5E9", "#2E7D32"),
    IN_PROGRESS ("In Progress", "#FFF8E1", "#F57F17"),
    RESOLVED    ("Resolved",    "#E3F2FD", "#1565C0");

    /** Human-readable label shown in the badge and ComboBox. */
    public final String label;

    /** Background hex colour for the status badge pill. */
    public final String bgColor;

    /** Foreground (text) hex colour for the status badge pill. */
    public final String fgColor;

    TicketStatus(String label, String bgColor, String fgColor) {
        this.label   = label;
        this.bgColor = bgColor;
        this.fgColor = fgColor;
    }
}
