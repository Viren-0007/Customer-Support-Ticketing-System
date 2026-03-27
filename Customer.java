// ============================================================
//  Customer.java
//  Represents a customer who submits support tickets.
// ============================================================

/**
 * Immutable value object holding a customer's display name and email.
 * Created each time a ticket is submitted via the form.
 */
public class Customer {

    private final String name;
    private final String email;

    /**
     * @param name  Display name entered in the submit form.
     * @param email Email address entered in the submit form.
     */
    public Customer(String name, String email) {
        this.name  = name;
        this.email = email;
    }

    public String getName()  { return name; }
    public String getEmail() { return email; }

    /** Used by ComboBox / toString display. */
    @Override
    public String toString() { return name; }
}
