// ============================================================
//  SupportTicketApp.java
//  JavaFX entry point — builds and wires the entire UI.
//
//  Compile ALL files together:
//    javac --module-path "$JAVAFX_HOME/lib" \
//          --add-modules javafx.controls,javafx.graphics \
//          Customer.java SupportAgent.java TicketStatus.java \
//          Ticket.java TicketRepository.java SupportTicketApp.java
//
//  Run:
//    java --module-path "$JAVAFX_HOME/lib" \
//         --add-modules javafx.controls,javafx.graphics \
//         SupportTicketApp
// ============================================================

import javafx.application.Application;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;

/**
 * Main JavaFX application class.
 *
 * <p>UI is divided into three visual zones:</p>
 * <ol>
 *   <li><b>Header bar</b> — app title and version.</li>
 *   <li><b>Stats row</b> — four live-updating stat cards.</li>
 *   <li><b>Main row</b>:
 *       <ul>
 *         <li>Left — ticket submit form (customer view).</li>
 *         <li>Right — ticket table + action bar (agent view).</li>
 *       </ul>
 *   </li>
 * </ol>
 *
 * <p>This class is purely responsible for UI construction.
 * All data lives in {@link TicketRepository}.</p>
 */
public class SupportTicketApp extends Application {

    // ── Shared data layer ────────────────────────────────────────────────
    private final TicketRepository repo = new TicketRepository();

    // ── Stat card labels (refreshed after every ticket mutation) ─────────
    private Label lblTotal;
    private Label lblOpen;
    private Label lblInProgress;
    private Label lblResolved;

    // ════════════════════════════════════════════════════════════════════
    //  Application entry point
    // ════════════════════════════════════════════════════════════════════

    @Override
    public void start(Stage stage) {

        // ── Root layout ──────────────────────────────────────────────────
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #F4F6F9;");

        // ── Header ───────────────────────────────────────────────────────
        root.setTop(buildHeader());

        // ── Centre: stats row + main content ────────────────────────────
        VBox center = new VBox(16);
        center.setPadding(new Insets(20, 24, 20, 24));

        center.getChildren().add(buildStatsRow());

        HBox mainRow = new HBox(16);
        mainRow.getChildren().addAll(buildSubmitForm(), buildTicketTable());
        HBox.setHgrow(mainRow.getChildren().get(1), Priority.ALWAYS);
        VBox.setVgrow(mainRow, Priority.ALWAYS);

        center.getChildren().add(mainRow);
        root.setCenter(center);

        // ── Scene ────────────────────────────────────────────────────────
        Scene scene = new Scene(root, 1100, 680);
        stage.setScene(scene);
        stage.setTitle("Support Ticket System");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();

        // Seed sample data so the table isn't empty on first launch
        seedSampleData();
        refreshStats();
    }

    // ════════════════════════════════════════════════════════════════════
    //  HEADER BAR
    // ════════════════════════════════════════════════════════════════════

    private HBox buildHeader() {
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(0, 24, 0, 24));
        header.setPrefHeight(56);
        header.setStyle("-fx-background-color: #1A237E;");

        Label icon     = new Label("🎫");
        icon.setFont(Font.font(22));

        Label title    = new Label("  Support Desk");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        title.setTextFill(Color.WHITE);

        Label subtitle = new Label("Customer Ticketing System");
        subtitle.setFont(Font.font("Georgia", FontPosture.ITALIC, 12));
        subtitle.setTextFill(Color.web("#9FA8DA"));

        Region spacer  = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label version  = new Label("v1.0");
        version.setFont(Font.font("Monospaced", 11));
        version.setTextFill(Color.web("#9FA8DA"));

        header.getChildren().addAll(icon, title, new Label("  "), subtitle, spacer, version);
        return header;
    }

    // ════════════════════════════════════════════════════════════════════
    //  STATS ROW
    // ════════════════════════════════════════════════════════════════════

    private HBox buildStatsRow() {
        // Create the big-number labels and keep references for refreshStats()
        lblTotal      = bigNumber("#1A237E");
        lblOpen       = bigNumber("#2E7D32");
        lblInProgress = bigNumber("#F57F17");
        lblResolved   = bigNumber("#1565C0");

        HBox row = new HBox(12,
                statCard("Total Tickets",  lblTotal,      "#E8EAF6"),
                statCard("Open",           lblOpen,       "#E8F5E9"),
                statCard("In Progress",    lblInProgress, "#FFF8E1"),
                statCard("Resolved",       lblResolved,   "#E3F2FD"));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** Large number label inside a stat card. */
    private Label bigNumber(String fgHex) {
        Label lbl = new Label("0");
        lbl.setFont(Font.font("Georgia", FontWeight.BOLD, 28));
        lbl.setTextFill(Color.web(fgHex));
        return lbl;
    }

    /** Styled card VBox wrapping a number label and a title. */
    private VBox statCard(String title, Label numLabel, String bgHex) {
        Label titleLbl = new Label(title);
        titleLbl.setFont(Font.font("System", 11));
        titleLbl.setTextFill(Color.web("#546E7A"));

        VBox card = new VBox(4, numLabel, titleLbl);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(16, 28, 16, 28));
        card.setStyle(
                "-fx-background-color: " + bgHex + ";" +
                "-fx-background-radius: 10;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.07), 6, 0, 0, 2);"
        );
        return card;
    }

    // ════════════════════════════════════════════════════════════════════
    //  SUBMIT FORM  (left panel — customer view)
    // ════════════════════════════════════════════════════════════════════

    private VBox buildSubmitForm() {
        VBox card = new VBox(14);
        card.setPrefWidth(290);
        card.setMinWidth(260);
        card.setPadding(new Insets(20));
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10, 0, 0, 3);"
        );

        // ── Heading ──────────────────────────────────────────────────────
        Label heading = new Label("Submit a Ticket");
        heading.setFont(Font.font("Georgia", FontWeight.BOLD, 15));
        heading.setTextFill(Color.web("#1A237E"));

        Separator sep = new Separator();

        // ── Input fields ─────────────────────────────────────────────────
        Label      nameLbl   = fieldLabel("Your Name");
        TextField  nameField = styledTextField("e.g. Jane Doe");

        Label      emailLbl   = fieldLabel("Email Address");
        TextField  emailField = styledTextField("e.g. jane@example.com");

        Label    issueLbl  = fieldLabel("Issue Description");
        TextArea issueArea = new TextArea();
        issueArea.setPromptText("Describe your issue in detail...");
        issueArea.setPrefRowCount(5);
        issueArea.setWrapText(true);
        issueArea.setStyle(
                "-fx-background-color: #F8F9FF;" +
                "-fx-border-color: #C5CAE9;" +
                "-fx-border-radius: 6;" +
                "-fx-background-radius: 6;" +
                "-fx-font-size: 13px;" +
                "-fx-padding: 8;"
        );

        Label           priorityLbl = fieldLabel("Priority");
        ComboBox<String> priorityCB  = new ComboBox<>();
        priorityCB.getItems().addAll("Low", "Medium", "High", "Critical");
        priorityCB.setValue("Medium");
        priorityCB.setMaxWidth(Double.MAX_VALUE);
        priorityCB.setStyle(
                "-fx-background-color: #F8F9FF;" +
                "-fx-border-color: #C5CAE9;" +
                "-fx-border-radius: 6;" +
                "-fx-font-size: 13px;"
        );

        // ── Feedback label ────────────────────────────────────────────────
        Label feedback = new Label();
        feedback.setFont(Font.font("System", 11));
        feedback.setWrapText(true);

        // ── Submit button ─────────────────────────────────────────────────
        Button submitBtn = new Button("Submit Ticket");
        submitBtn.setMaxWidth(Double.MAX_VALUE);
        submitBtn.setFont(Font.font("System", FontWeight.BOLD, 13));
        applyPrimaryButtonStyle(submitBtn);

        // Hover effect
        submitBtn.setOnMouseEntered(e -> submitBtn.setStyle(
                "-fx-background-color: #283593;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 10 0 10 0;" +
                "-fx-cursor: hand;"
        ));
        submitBtn.setOnMouseExited(e -> applyPrimaryButtonStyle(submitBtn));

        // ── Submit action ─────────────────────────────────────────────────
        submitBtn.setOnAction(e -> {
            String name  = nameField.getText().trim();
            String email = emailField.getText().trim();
            String issue = issueArea.getText().trim();

            // Validate inputs
            if (name.isEmpty() || email.isEmpty() || issue.isEmpty()) {
                feedback.setTextFill(Color.web("#C62828"));
                feedback.setText("⚠  Please fill in all fields.");
                return;
            }
            if (!email.contains("@")) {
                feedback.setTextFill(Color.web("#C62828"));
                feedback.setText("⚠  Enter a valid email address.");
                return;
            }

            // Create domain objects and persist in repository
            Customer customer = new Customer(name, email);
            Ticket   ticket   = new Ticket(customer, issue);
            repo.addTicket(ticket);

            // Clear the form for the next submission
            nameField.clear();
            emailField.clear();
            issueArea.clear();
            priorityCB.setValue("Medium");

            refreshStats();

            feedback.setTextFill(Color.web("#2E7D32"));
            feedback.setText("✔  Ticket #" + ticket.getTicketId() + " created!");
        });

        card.getChildren().addAll(
                heading, sep,
                nameLbl, nameField,
                emailLbl, emailField,
                issueLbl, issueArea,
                priorityLbl, priorityCB,
                submitBtn, feedback
        );
        return card;
    }

    // ════════════════════════════════════════════════════════════════════
    //  TICKET TABLE  (right panel — agent view)
    // ════════════════════════════════════════════════════════════════════

    private VBox buildTicketTable() {
        VBox card = new VBox(12);
        card.setPadding(new Insets(20));
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10, 0, 0, 3);"
        );
        VBox.setVgrow(card, Priority.ALWAYS);

        // ── Heading row with search bar ───────────────────────────────────
        Label heading = new Label("All Tickets");
        heading.setFont(Font.font("Georgia", FontWeight.BOLD, 15));
        heading.setTextFill(Color.web("#1A237E"));

        TextField searchField = styledTextField("Filter by name or issue...");
        searchField.setPrefWidth(220);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox headingRow = new HBox(8, heading, spacer, searchField);
        headingRow.setAlignment(Pos.CENTER_LEFT);

        // ── TableView ─────────────────────────────────────────────────────
        TableView<Ticket> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-font-size: 13px;");
        VBox.setVgrow(table, Priority.ALWAYS);

        // Standard text columns (bound via PropertyValueFactory)
        TableColumn<Ticket, Integer> colId    = makeCol("ID",       "ticketId",          70);
        TableColumn<Ticket, String>  colName  = makeCol("Customer", "customerName",      130);
        TableColumn<Ticket, String>  colIssue = makeCol("Issue",    "issueDescription",  260);
        TableColumn<Ticket, String>  colAgent = makeCol("Agent",    "assignedAgent",     120);
        TableColumn<Ticket, String>  colDate  = makeCol("Created",  "createdAt",         145);

        // Status column — renders a coloured badge pill
        TableColumn<Ticket, TicketStatus> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(110);
        colStatus.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(TicketStatus s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setGraphic(null); return; }

                Label badge = new Label(s.label);
                badge.setFont(Font.font("System", FontWeight.BOLD, 11));
                badge.setTextFill(Color.web(s.fgColor));
                badge.setStyle(
                        "-fx-background-color: " + s.bgColor + ";" +
                        "-fx-background-radius: 20;" +
                        "-fx-padding: 3 10 3 10;"
                );
                setGraphic(badge);
                setAlignment(Pos.CENTER_LEFT);
            }
        });

        table.getColumns().addAll(colId, colName, colIssue, colStatus, colAgent, colDate);

        // ── Live search filtering ─────────────────────────────────────────
        // FilteredList wraps the ObservableList; the TableView gets the filtered view
        FilteredList<Ticket> filtered =
                new FilteredList<>(repo.getTickets(), p -> true);

        searchField.textProperty().addListener((obs, old, query) -> {
            String lower = query.toLowerCase();
            filtered.setPredicate(t ->
                    query.isEmpty() ||
                    t.getCustomerName().toLowerCase().contains(lower) ||
                    t.getIssueDescription().toLowerCase().contains(lower)
            );
        });

        table.setItems(filtered);

        // ── Agent action bar (beneath the table) ──────────────────────────
        HBox actionBar = buildActionBar(table);

        card.getChildren().addAll(headingRow, new Separator(), table, actionBar);
        return card;
    }

    // ════════════════════════════════════════════════════════════════════
    //  ACTION BAR  (status + agent assignment for a selected ticket)
    // ════════════════════════════════════════════════════════════════════

    /**
     * Builds the action bar displayed beneath the ticket table.
     * Selecting a table row populates the dropdowns; clicking Apply
     * persists the changes back to the Ticket object.
     */
    private HBox buildActionBar(TableView<Ticket> table) {

        // ── Status dropdown ───────────────────────────────────────────────
        Label statusLbl = actionLabel("Set Status:");
        ComboBox<TicketStatus> statusCB = new ComboBox<>();
        statusCB.getItems().addAll(TicketStatus.values());
        statusCB.setStyle("-fx-font-size: 12px;");

        // ── Agent dropdown ────────────────────────────────────────────────
        Label agentLbl = actionLabel("Assign To:");
        ComboBox<SupportAgent> agentCB = new ComboBox<>();
        agentCB.getItems().addAll(repo.getAgents());
        agentCB.setStyle("-fx-font-size: 12px;");

        // ── Apply button ──────────────────────────────────────────────────
        Button applyBtn = new Button("Apply");
        applyBtn.setFont(Font.font("System", FontWeight.BOLD, 12));
        applyBtn.setStyle(
                "-fx-background-color: #1A237E;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 6;" +
                "-fx-padding: 6 18 6 18;" +
                "-fx-cursor: hand;"
        );

        Label applyFeedback = new Label();
        applyFeedback.setFont(Font.font("System", 11));

        // Populate dropdowns when the user selects a table row
        table.getSelectionModel().selectedItemProperty()
             .addListener((obs, old, ticket) -> {
                 if (ticket != null) {
                     statusCB.setValue(ticket.getStatus());
                     agentCB.setValue(ticket.getAgent());   // may be null
                     applyFeedback.setText("");
                 }
             });

        // Persist changes when Apply is clicked
        applyBtn.setOnAction(e -> {
            Ticket selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                applyFeedback.setTextFill(Color.web("#C62828"));
                applyFeedback.setText("⚠  Select a ticket first.");
                return;
            }

            if (statusCB.getValue() != null)
                selected.setStatus(statusCB.getValue());
            if (agentCB.getValue() != null)
                selected.assignAgent(agentCB.getValue());

            table.refresh();   // force badge re-render for status column
            refreshStats();

            applyFeedback.setTextFill(Color.web("#2E7D32"));
            applyFeedback.setText("✔  Ticket #" + selected.getTicketId() + " updated.");
        });

        HBox bar = new HBox(10,
                statusLbl, statusCB,
                agentLbl, agentCB,
                applyBtn,
                applyFeedback);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(10));
        bar.setStyle(
                "-fx-background-color: #F8F9FF;" +
                "-fx-background-radius: 8;"
        );
        return bar;
    }

    // ════════════════════════════════════════════════════════════════════
    //  HELPERS
    // ════════════════════════════════════════════════════════════════════

    /** Bold field label above an input control. */
    private Label fieldLabel(String text) {
        Label lbl = new Label(text);
        lbl.setFont(Font.font("System", FontWeight.BOLD, 12));
        lbl.setTextFill(Color.web("#37474F"));
        return lbl;
    }

    /** Small grey label used in the action bar. */
    private Label actionLabel(String text) {
        Label lbl = new Label(text);
        lbl.setFont(Font.font("System", 12));
        lbl.setTextFill(Color.web("#546E7A"));
        return lbl;
    }

    /** Consistently styled text field with soft border and background. */
    private TextField styledTextField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle(
                "-fx-background-color: #F8F9FF;" +
                "-fx-border-color: #C5CAE9;" +
                "-fx-border-radius: 6;" +
                "-fx-background-radius: 6;" +
                "-fx-font-size: 13px;" +
                "-fx-padding: 7 10 7 10;"
        );
        return tf;
    }

    /** Deep-indigo primary button style. */
    private void applyPrimaryButtonStyle(Button btn) {
        btn.setStyle(
                "-fx-background-color: #1A237E;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 10 0 10 0;" +
                "-fx-cursor: hand;"
        );
    }

    /**
     * Generic helper: creates a TableColumn bound to a JavaFX property
     * via reflection ({@code PropertyValueFactory}).
     *
     * @param <S>   Table row type.
     * @param <T>   Cell value type.
     * @param title Column header text.
     * @param prop  Property name (must match {@code getXxx()} / {@code xxxProperty()}).
     * @param width Preferred column width in pixels.
     */
    private <S, T> TableColumn<S, T> makeCol(String title, String prop, int width) {
        TableColumn<S, T> col = new TableColumn<>(title);
        col.setCellValueFactory(new PropertyValueFactory<>(prop));
        col.setPrefWidth(width);
        return col;
    }

    /**
     * Recalculate all four stat card values and update their labels.
     * Called after every ticket creation or status change.
     */
    private void refreshStats() {
        lblTotal     .setText(String.valueOf(repo.getTickets().size()));
        lblOpen      .setText(String.valueOf(repo.countByStatus(TicketStatus.OPEN)));
        lblInProgress.setText(String.valueOf(repo.countByStatus(TicketStatus.IN_PROGRESS)));
        lblResolved  .setText(String.valueOf(repo.countByStatus(TicketStatus.RESOLVED)));
    }

    /**
     * Insert three sample tickets so the UI is populated on first launch.
     * Remove or replace this method for a real application.
     */
    private void seedSampleData() {
        Customer c1 = new Customer("Alice Johnson", "alice@example.com");
        Ticket   t1 = new Ticket(c1, "Login page returns 500 error after password reset.");
        t1.setStatus(TicketStatus.IN_PROGRESS);
        t1.assignAgent(repo.getAgents().get(0));
        repo.addTicket(t1);

        Customer c2 = new Customer("Bob Nguyen", "bob@example.com");
        Ticket   t2 = new Ticket(c2, "Unable to export reports to PDF — button does nothing.");
        repo.addTicket(t2);

        Customer c3 = new Customer("Carol Smith", "carol@example.com");
        Ticket   t3 = new Ticket(c3, "Billing invoice shows incorrect amount for March.");
        t3.setStatus(TicketStatus.RESOLVED);
        t3.assignAgent(repo.getAgents().get(2));
        repo.addTicket(t3);
    }

    // ════════════════════════════════════════════════════════════════════
    //  MAIN
    // ════════════════════════════════════════════════════════════════════

    public static void main(String[] args) {
        launch(args);
    }
}
