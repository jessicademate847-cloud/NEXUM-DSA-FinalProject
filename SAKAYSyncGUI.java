package NEXUM;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class SAKAYSyncGUI extends JFrame {
    private TerminalSystem terminal;
    private JTabbedPane tabbedPane;

    // Color Palette - Marinduque Ocean Teal & Jeepney Gold
    private static final Color PRIMARY_TEAL = new Color(13, 71, 79);
    private static final Color ACCENT_GOLD = new Color(235, 168, 52);
    private static final Color BG_LIGHT = new Color(242, 245, 247);
    private static final Color CARD_WHITE = Color.WHITE;
    private static final Color TEXT_DARK = new Color(33, 37, 41);
    private static final Color TEXT_MUTED = new Color(108, 117, 125);
    private static final Color DANGER_RED = new Color(200, 55, 65);
    private static final Color SUCCESS_GREEN = new Color(34, 139, 94);
    private static final Color RECEIPT_PAPER = new Color(253, 252, 245);

    // Dynamic UI Components
    private JLabel clockLabel;
    private DefaultTableModel queueTableModel;
    private JTextField ticketInputTextField;
    private JLabel statsWaitingLabel;
    private JComboBox<String> headerDestFilter;
    private JComboBox<String> boardDestFilter;

    // References for dynamic form switching
    private JPanel formCardContainer;
    private JPanel ticketFormPanel;
    private JPanel postBookingPanel;
    private JTextArea resultArea;
    private JComboBox<Destination> destCombo;
    private JComboBox<PassengerType> typeCombo;

    public SAKAYSyncGUI() {
        terminal = new TerminalSystem();
        setTitle("SAKAYSync | Boac Passenger Receipt");
        setSize(980, 700);
        setMinimumSize(new Dimension(880, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_LIGHT);
        setLayout(new BorderLayout());

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                printCompanyFooter();
            }
        });

        // 1. Top Branded Header Banner
        add(createHeaderBanner(), BorderLayout.NORTH);

        // 2. Styled Tabbed Navigation
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.setBackground(CARD_WHITE);
        tabbedPane.setForeground(PRIMARY_TEAL);

        tabbedPane.addTab("  🎫  Book & Get Ticket  ", createTicketPanel());
        tabbedPane.addTab("  🚌  Departure Board (Per Destination)  ", createQueueBoardPanel());
        tabbedPane.addTab("  ✖  Cancel Reservation  ", createCancelPanel());
        tabbedPane.addTab("  ℹ  About Us  ", createAboutUsPanel());

        add(tabbedPane, BorderLayout.CENTER);

        // 3. Bottom Status Strip
        add(createBottomFooterBar(), BorderLayout.SOUTH);

        startLiveClock();
    }

    private JPanel createHeaderBanner() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY_TEAL);
        header.setBorder(new EmptyBorder(18, 25, 18, 25));

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);

        JLabel titleLabel = new JLabel("SAKAYSYNC");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(ACCENT_GOLD);

        JLabel subLabel = new JLabel("BOAC JEEPNEY TERMINAL  •  NEXUM SYSTEM (Hours: 5:00 AM - 5:40 PM)");
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLabel.setForeground(new Color(210, 230, 232));

        titleBox.add(titleLabel);
        titleBox.add(Box.createVerticalStrut(3));
        titleBox.add(subLabel);

        JPanel rightBox = new JPanel();
        rightBox.setLayout(new BoxLayout(rightBox, BoxLayout.Y_AXIS));
        rightBox.setOpaque(false);

        clockLabel = new JLabel("Loading time...");
        clockLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        clockLabel.setForeground(Color.WHITE);
        clockLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JPanel queueCounterRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        queueCounterRow.setOpaque(false);
        queueCounterRow.setAlignmentX(Component.RIGHT_ALIGNMENT);

        headerDestFilter = new JComboBox<>(buildDestinationFilterOptions());
        headerDestFilter.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        headerDestFilter.setPreferredSize(new Dimension(135, 22));
        headerDestFilter.addActionListener(e -> updateHeaderQueueCount());

        statsWaitingLabel = new JLabel("In Queue: 0");
        statsWaitingLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statsWaitingLabel.setForeground(ACCENT_GOLD);

        queueCounterRow.add(headerDestFilter);
        queueCounterRow.add(statsWaitingLabel);

        rightBox.add(clockLabel);
        rightBox.add(Box.createVerticalStrut(6));
        rightBox.add(queueCounterRow);

        header.add(titleBox, BorderLayout.WEST);
        header.add(rightBox, BorderLayout.EAST);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(header, BorderLayout.CENTER);
        JPanel goldLine = new JPanel();
        goldLine.setBackground(ACCENT_GOLD);
        goldLine.setPreferredSize(new Dimension(0, 4));
        wrapper.add(goldLine, BorderLayout.SOUTH);

        return wrapper;
    }

    private String[] buildDestinationFilterOptions() {
        Destination[] dests = Destination.values();
        String[] options = new String[dests.length + 1];
        options[0] = "All Destinations";
        for (int i = 0; i < dests.length; i++) {
            options[i + 1] = dests[i].getName();
        }
        return options;
    }

    private JPanel createTicketPanel() {
        JPanel mainContainer = new JPanel(new GridLayout(1, 2, 20, 0));
        mainContainer.setBackground(BG_LIGHT);
        mainContainer.setBorder(new EmptyBorder(20, 20, 20, 20));

        formCardContainer = new JPanel(new CardLayout());
        formCardContainer.setBackground(CARD_WHITE);

        ticketFormPanel = createStyledCardContent();
        ticketFormPanel.setLayout(new BorderLayout(0, 15));

        JPanel fieldsPanel = new JPanel();
        fieldsPanel.setLayout(new BoxLayout(fieldsPanel, BoxLayout.Y_AXIS));
        fieldsPanel.setOpaque(false);

        JLabel cardHeader = new JLabel("1. Passenger & Route Details");
        cardHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        cardHeader.setForeground(PRIMARY_TEAL);
        cardHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel destPrompt = new JLabel("Where are you heading from Boac?");
        destPrompt.setFont(new Font("Segoe UI", Font.BOLD, 13));
        destPrompt.setForeground(TEXT_DARK);
        destPrompt.setAlignmentX(Component.LEFT_ALIGNMENT);

        destCombo = new JComboBox<>(Destination.values());
        destCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        destCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        destCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel typePrompt = new JLabel("Passenger Category:");
        typePrompt.setFont(new Font("Segoe UI", Font.BOLD, 13));
        typePrompt.setForeground(TEXT_DARK);
        typePrompt.setAlignmentX(Component.LEFT_ALIGNMENT);

        typeCombo = new JComboBox<>(PassengerType.values());
        typeCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        typeCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        typeCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel noticeBox = new JPanel(new BorderLayout());
        noticeBox.setBackground(new Color(232, 244, 248));
        noticeBox.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(180, 215, 225), 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));
        noticeBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        noticeBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel noticeText = new JLabel("<html><b>Important Reminders:</b><br>• System Operating Hours: <b>5:00 AM to 5:40 PM</b>.<br>• Tickets are valid for <b>20 minutes</b> only.<br>• If your assigned seat reaches 22, proceed to the terminal.<br>• Students, Seniors, PWDs, and Pregnant passengers get <b>20% OFF</b> (please bring and present your ID to claim your discount).</html>");
        noticeText.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        noticeText.setForeground(PRIMARY_TEAL);
        noticeBox.add(noticeText, BorderLayout.CENTER);

        fieldsPanel.add(cardHeader);
        fieldsPanel.add(Box.createVerticalStrut(12));
        fieldsPanel.add(destPrompt);
        fieldsPanel.add(Box.createVerticalStrut(5));
        fieldsPanel.add(destCombo);
        fieldsPanel.add(Box.createVerticalStrut(15));
        fieldsPanel.add(typePrompt);
        fieldsPanel.add(Box.createVerticalStrut(5));
        fieldsPanel.add(typeCombo);
        fieldsPanel.add(Box.createVerticalStrut(12));
        fieldsPanel.add(noticeBox);

        JButton generateBtn = new JButton("CONFIRM & PRINT TICKET");
        generateBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        generateBtn.setBackground(SUCCESS_GREEN);
        generateBtn.setForeground(Color.WHITE);
        generateBtn.setFocusPainted(false);
        generateBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        generateBtn.setPreferredSize(new Dimension(0, 48));

        ticketFormPanel.add(fieldsPanel, BorderLayout.CENTER);
        ticketFormPanel.add(generateBtn, BorderLayout.SOUTH);

        postBookingPanel = createStyledCardContent();
        postBookingPanel.setLayout(new BorderLayout(0, 15));

        JPanel postFields = new JPanel();
        postFields.setLayout(new BoxLayout(postFields, BoxLayout.Y_AXIS));
        postFields.setOpaque(false);

        JLabel successHeader = new JLabel("✓ Ticket Printed Successfully!");
        successHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        successHeader.setForeground(SUCCESS_GREEN);
        successHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel postPrompt = new JLabel("<html><b>Your boarding pass is ready.</b><br><br>Please check the Departure Board to track your seat. Choose your next action below:</html>");
        postPrompt.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        postPrompt.setForeground(TEXT_DARK);
        postPrompt.setAlignmentX(Component.LEFT_ALIGNMENT);

        postFields.add(successHeader);
        postFields.add(Box.createVerticalStrut(20));
        postFields.add(postPrompt);

        JPanel postButtonsPanel = new JPanel(new GridLayout(2, 1, 0, 12));
        postButtonsPanel.setOpaque(false);

        JButton createAnotherBtn = new JButton("Create Another Reservation");
        createAnotherBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        createAnotherBtn.setBackground(PRIMARY_TEAL);
        createAnotherBtn.setForeground(Color.WHITE);
        createAnotherBtn.setFocusPainted(false);
        createAnotherBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        createAnotherBtn.setPreferredSize(new Dimension(0, 45));

        JButton exitDoneBtn = new JButton("Exit / Done (View Departure Board)");
        exitDoneBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        exitDoneBtn.setBackground(new Color(108, 117, 125));
        exitDoneBtn.setForeground(Color.WHITE);
        exitDoneBtn.setFocusPainted(false);
        exitDoneBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        exitDoneBtn.setPreferredSize(new Dimension(0, 45));

        postButtonsPanel.add(createAnotherBtn);
        postButtonsPanel.add(exitDoneBtn);

        postBookingPanel.add(postFields, BorderLayout.CENTER);
        postBookingPanel.add(postButtonsPanel, BorderLayout.SOUTH);

        formCardContainer.add(ticketFormPanel, "FORM");
        formCardContainer.add(postBookingPanel, "POST");

        JPanel ticketCard = createStyledCardContent();
        ticketCard.setLayout(new BorderLayout(0, 12));

        JLabel receiptHeader = new JLabel("2. Official Digital Boarding Pass");
        receiptHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        receiptHeader.setForeground(PRIMARY_TEAL);

        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setBackground(RECEIPT_PAPER);
        resultArea.setForeground(TEXT_DARK);
        resultArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        resultArea.setBorder(new EmptyBorder(15, 15, 15, 15));
        resultArea.setText("\n\n        [ NO TICKET GENERATED YET ]\n\n" +
                "   Select your destination and passenger\n" +
                "   category on the left, then click\n" +
                "   'CONFIRM & PRINT TICKET' to view\n" +
                "   your official boarding pass here.");

        JScrollPane receiptScroll = new JScrollPane(resultArea);
        receiptScroll.setBorder(new LineBorder(new Color(215, 210, 195), 1));
        ticketCard.add(receiptHeader, BorderLayout.NORTH);
        ticketCard.add(receiptScroll, BorderLayout.CENTER);

        // Operating Hours Check (5:00 AM to 5:40 PM)
        generateBtn.addActionListener(e -> {
            LocalTime now = LocalTime.now();
            LocalTime openTime = LocalTime.of(5, 0);   // 5:00 AM
            LocalTime closeTime = LocalTime.of(17, 40); // 5:40 PM (17:40)

            if (now.isBefore(openTime) || now.isAfter(closeTime)) {
                JOptionPane.showMessageDialog(
                        this,
                        "<html><b>System Closed</b><br>SAKAYSync operating hours are strictly from <b>5:00 AM to 5:40 PM</b>.<br>Current time is <b>" + now.format(DateTimeFormatter.ofPattern("hh:mm:ss a")) + "</b>.</html>",
                        "Outside Operating Hours",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            Destination dest = (Destination) destCombo.getSelectedItem();
            PassengerType type = (PassengerType) typeCombo.getSelectedItem();

            Passenger p = terminal.addPassenger(dest, type);
            resultArea.setText(p.getFormattedTicket());
            resultArea.setCaretPosition(0);
            updateQueueDisplay();

            CardLayout cl = (CardLayout) formCardContainer.getLayout();
            cl.show(formCardContainer, "POST");
        });

        createAnotherBtn.addActionListener(e -> {
            resultArea.setText("\n\n        [ READY FOR NEW RESERVATION ]\n\n" +
                    "   Select your destination and passenger\n" +
                    "   category on the left, then click\n" +
                    "   'CONFIRM & PRINT TICKET' to view\n" +
                    "   your official boarding pass here.");
            destCombo.setSelectedIndex(0);
            typeCombo.setSelectedIndex(0);

            CardLayout cl = (CardLayout) formCardContainer.getLayout();
            cl.show(formCardContainer, "FORM");
        });

        exitDoneBtn.addActionListener(e -> {
            resultArea.setText("\n\n        [ READY FOR NEW RESERVATION ]\n\n" +
                    "   Select your destination and passenger\n" +
                    "   category on the left, then click\n" +
                    "   'CONFIRM & PRINT TICKET' to view\n" +
                    "   your official boarding pass here.");
            destCombo.setSelectedIndex(0);
            typeCombo.setSelectedIndex(0);

            CardLayout cl = (CardLayout) formCardContainer.getLayout();
            cl.show(formCardContainer, "FORM");
            tabbedPane.setSelectedIndex(1);
        });

        mainContainer.add(formCardContainer);
        mainContainer.add(ticketCard);
        return mainContainer;
    }

    private JPanel createQueueBoardPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel boardCard = createSimpleStyledCard();
        boardCard.setLayout(new BorderLayout(0, 12));

        String[] columns = {"Queue #", "Ticket No.", "Destination Route", "Passenger Category", "Jeepney #", "Seat #", "Valid Until (20m)"};
        queueTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(queueTableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(32);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(PRIMARY_TEAL);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(220, 240, 242));
        table.setGridColor(new Color(230, 234, 238));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(6).setCellRenderer(centerRenderer);

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(new LineBorder(new Color(220, 224, 228), 1));

        JPanel topControls = new JPanel(new BorderLayout());
        topControls.setOpaque(false);

        JPanel filterGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterGroup.setOpaque(false);

        JLabel filterLbl = new JLabel("Select Destination:");
        filterLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        filterLbl.setForeground(PRIMARY_TEAL);

        boardDestFilter = new JComboBox<>(buildDestinationFilterOptions());
        boardDestFilter.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        boardDestFilter.setPreferredSize(new Dimension(175, 32));
        boardDestFilter.addActionListener(e -> updateQueueDisplay());

        filterGroup.add(filterLbl);
        filterGroup.add(boardDestFilter);

        JButton refreshQueuesBtn = new JButton("↻ Refresh Board");
        refreshQueuesBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        refreshQueuesBtn.setBackground(PRIMARY_TEAL);
        refreshQueuesBtn.setForeground(Color.WHITE);
        refreshQueuesBtn.setFocusPainted(false);
        refreshQueuesBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshQueuesBtn.addActionListener(e -> updateQueueDisplay());

        topControls.add(filterGroup, BorderLayout.WEST);
        topControls.add(refreshQueuesBtn, BorderLayout.EAST);

        boardCard.add(topControls, BorderLayout.NORTH);
        boardCard.add(tableScroll, BorderLayout.CENTER);

        panel.add(boardCard, BorderLayout.CENTER);
        updateQueueDisplay();
        return panel;
    }

    private JPanel createCancelPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel cancelCard = createSimpleStyledCard();
        cancelCard.setLayout(new BorderLayout(0, 15));

        JPanel controlBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        controlBar.setBackground(new Color(248, 249, 250));
        controlBar.setBorder(new LineBorder(new Color(225, 228, 232), 1, true));

        JLabel selectLbl = new JLabel("Enter Ticket / Queue Number:");
        selectLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        controlBar.add(selectLbl);

        ticketInputTextField = new JTextField();
        ticketInputTextField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        ticketInputTextField.setPreferredSize(new Dimension(180, 36));
        controlBar.add(ticketInputTextField);

        JButton cancelBtn = new JButton("Cancel Ticket");
        cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cancelBtn.setBackground(DANGER_RED);
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFocusPainted(false);
        cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelBtn.setPreferredSize(new Dimension(160, 36));
        controlBar.add(cancelBtn);

        JTextArea cancelResultArea = new JTextArea(
                "CANCELLATION POLICY & QUEUE RE-INDEXING:\n" +
                "------------------------------------------------------------\n" +
                "• Type your exact Ticket Number (e.g., S-001, G-005) above to cancel.\n" +
                "• All passengers queued behind a cancelled ticket automatically shift\n" +
                "  forward by one seat (and move up a jeepney if a slot opens)."
        );
        cancelResultArea.setEditable(false);
        cancelResultArea.setBackground(RECEIPT_PAPER);
        cancelResultArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        cancelResultArea.setBorder(new EmptyBorder(15, 15, 15, 15));

        cancelBtn.addActionListener(e -> {
            String ticketNo = ticketInputTextField.getText().trim();
            if (ticketNo.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please type a ticket number (e.g., S-001).", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to cancel ticket " + ticketNo.toUpperCase() + "?\nPassengers behind you will automatically move forward in line.",
                    "Confirm Cancellation", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                String result = terminal.cancelReservation(ticketNo);
                cancelResultArea.setText(result + "\n\nQueue seats and jeepney assignments have been automatically updated.");
                ticketInputTextField.setText("");
                updateQueueDisplay();
                JOptionPane.showMessageDialog(this, result, "Ticket Cancelled", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        cancelCard.add(controlBar, BorderLayout.NORTH);
        cancelCard.add(new JScrollPane(cancelResultArea), BorderLayout.CENTER);
        panel.add(cancelCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAboutUsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel aboutCard = createSimpleStyledCard();
        aboutCard.setLayout(new BorderLayout());

        JEditorPane aboutPane = new JEditorPane("text/html", "");
        aboutPane.setEditable(false);
        aboutPane.setBackground(CARD_WHITE);
        aboutPane.setText(
                "<html><body style='font-family: Segoe UI; color: #212529; padding: 14px;'>" +
                "<h2 style='color: #0D474F; margin-top: 0;'>About Us — NEXUM</h2>" +
                "<p style='font-size: 14px; color: #343A40; line-height: 1.6;'>" +
                "NEXUM is a technology company that creates smart and practical solutions to make everyday activities easier and more organized.</p>" +
                "<p style='font-size: 14px; color: #343A40; line-height: 1.6;'>" +
                "One of our projects is <b>SAKAYSync</b>, a smart queue-based transportation system designed for the Boac Jeepney Terminal. " +
                "It helps passengers book tickets, join destination-based queues, and monitor jeepney departures.</p>" +
                "<hr style='border: 0; border-top: 1px solid #DEE2E6; margin: 16px 0;'>" +
                "<h3 style='color: #0D474F; margin-bottom: 8px;'>Our Purpose</h3>" +
                "<p style='font-size: 14px; color: #343A40; line-height: 1.6;'>" +
                "SAKAYSync aims to make commuting more organized, convenient, and efficient by reducing confusion in queues and improving passenger management.</p>" +
                "<div style='background-color: #0D474F; color: #EBA834; padding: 14px; border-radius: 6px; margin-top: 20px; text-align: center;'>" +
                "<b style='font-size: 14px; letter-spacing: 1px;'>NEXUM</b><br>" +
                "<span style='color: #FFFFFF; font-style: italic; font-size: 12.5px;'>\"Connect with the best, we handle the rest\"</span>" +
                "</div></body></html>"
        );

        aboutCard.add(new JScrollPane(aboutPane), BorderLayout.CENTER);
        panel.add(aboutCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createBottomFooterBar() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 6));
        footer.setBackground(new Color(230, 235, 238));

        JLabel centerTagline = new JLabel("\"Connect with the best, we handle the rest\"");
        centerTagline.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        centerTagline.setForeground(PRIMARY_TEAL);

        footer.add(centerTagline);
        return footer;
    }

    private JPanel createStyledCardContent() {
        JPanel card = new JPanel();
        card.setBackground(CARD_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(218, 224, 230), 1, true),
                new EmptyBorder(18, 20, 18, 20)
        ));
        return card;
    }

    private JPanel createSimpleStyledCard() {
        JPanel card = new JPanel();
        card.setBackground(CARD_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(218, 224, 230), 1, true),
                new EmptyBorder(18, 20, 18, 20)
        ));
        return card;
    }

    private void updateHeaderQueueCount() {
        if (headerDestFilter == null || statsWaitingLabel == null) return;
        String selectedDest = (String) headerDestFilter.getSelectedItem();
        int count = 0;

        for (Destination d : Destination.values()) {
            if ("All Destinations".equals(selectedDest) || d.getName().equalsIgnoreCase(selectedDest)) {
                MyQueue<Passenger> q = terminal.getQueues().get(d.getPrefix());
                if (q != null) {
                    count += q.size();
                }
            }
        }
        statsWaitingLabel.setText("In Queue: " + count);
    }

    private void updateQueueDisplay() {
        if (queueTableModel == null) return;
        queueTableModel.setRowCount(0);

        DateTimeFormatter timeOnly = DateTimeFormatter.ofPattern("hh:mm:ss a");
        String selectedBoardDest = (boardDestFilter != null) ? (String) boardDestFilter.getSelectedItem() : "All Destinations";

        for (Destination d : Destination.values()) {
            if ("All Destinations".equals(selectedBoardDest) || d.getName().equalsIgnoreCase(selectedBoardDest)) {
                MyQueue<Passenger> q = terminal.getQueues().get(d.getPrefix());
                if (!q.isEmpty()) {
                    List<Passenger> passengers = q.getAllPassengers();
                    int pos = 1;
                    for (Passenger p : passengers) {
                        String validUntilStr = p.getTimeIssued().plusMinutes(20).format(timeOnly);
                        queueTableModel.addRow(new Object[]{
                                "#" + pos,
                                p.getTicketNumber(),
                                "Boac -> " + d.getName(),
                                p.getType(),
                                "Jeepney " + p.getJeepneyNumber(),
                                "Seat " + p.getSeatNumber(),
                                validUntilStr
                        });
                        pos++;
                    }
                }
            }
        }

        updateHeaderQueueCount();
    }

    private void startLiveClock() {
        DateTimeFormatter clockFmt = DateTimeFormatter.ofPattern("MMM dd, yyyy  |  hh:mm:ss a");
        clockLabel.setText(LocalDateTime.now().format(clockFmt));
        Timer timer = new Timer(1000, e -> clockLabel.setText(LocalDateTime.now().format(clockFmt)));
        timer.start();
    }

    private void printCompanyFooter() {
        System.out.println("\n==================================================");
        System.out.println("                     NEXUM                       ");
        System.out.println("==================================================");
        System.out.println("\"Connect with the best, we handle the rest\"");
        System.out.println("==================================================");
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            new SplashScreen(() -> {
                new SAKAYSyncGUI().setVisible(true);
            }).setVisible(true);
        });
    }
}
