import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

/**
 * Advanced Swing GUI front-end for the ATM.
 * Uses a CardLayout to switch between Login, Dashboard, and Transaction screens.
 */
public class ATMInterfaceGUI extends JFrame {

    private final ATM atm = new ATM();

    // Theme
    private final Color BG = new Color(20, 24, 38);
    private final Color CARD = new Color(30, 36, 56);
    private final Color PRIMARY = new Color(0, 188, 212);
    private final Color PRIMARY_DARK = new Color(0, 151, 167);
    private final Color SUCCESS = new Color(76, 175, 80);
    private final Color DANGER = new Color(239, 83, 80);
    private final Color TEXT_LIGHT = new Color(236, 239, 241);
    private final Color TEXT_MUTED = new Color(158, 167, 184);
    private final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 26);
    private final Font FONT_LABEL = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font FONT_INPUT = new Font("Segoe UI", Font.PLAIN, 16);
    private final Font FONT_BTN = new Font("Segoe UI", Font.BOLD, 14);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel();

    // Login screen fields
    private JTextField accField;
    private JPasswordField pinField;
    private JLabel loginStatus;

    // Dashboard fields
    private JLabel welcomeLabel;
    private JLabel balanceLabel;

    // Transaction screen fields
    private JLabel txnTitle;
    private JTextField amountField;
    private JLabel txnStatus;
    private String pendingMode = "WITHDRAW"; // WITHDRAW or DEPOSIT

    // History screen
    private JTextArea historyArea;

    public ATMInterfaceGUI() {
        setTitle("SecureBank ATM");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 640);
        setMinimumSize(new Dimension(420, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);

        cards.setLayout(cardLayout);
        cards.setBackground(BG);

        cards.add(buildLoginScreen(), "LOGIN");
        cards.add(buildDashboardScreen(), "DASHBOARD");
        cards.add(buildTransactionScreen(), "TRANSACTION");
        cards.add(buildHistoryScreen(), "HISTORY");

        add(cards);
        cardLayout.show(cards, "LOGIN");
    }

    // ============================================================
    // LOGIN SCREEN
    // ============================================================
    private JPanel buildLoginScreen() {
        JPanel panel = new JPanel();
        panel.setBackground(BG);
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(8, 30, 8, 30);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel logo = new JLabel("\uD83C\uDFE6 SecureBank ATM", SwingConstants.CENTER);
        logo.setFont(FONT_TITLE);
        logo.setForeground(PRIMARY);
        gbc.gridy = 0;
        gbc.insets = new Insets(50, 30, 30, 30);
        panel.add(logo, gbc);

        JLabel sub = new JLabel("Please authenticate to continue", SwingConstants.CENTER);
        sub.setFont(FONT_LABEL);
        sub.setForeground(TEXT_MUTED);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 30, 30, 30);
        panel.add(sub, gbc);

        JLabel accLbl = sectionLabel("Account Number");
        gbc.gridy = 2;
        gbc.insets = new Insets(8, 30, 2, 30);
        panel.add(accLbl, gbc);

        accField = new JTextField();
        styleInput(accField);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 30, 14, 30);
        panel.add(accField, gbc);

        JLabel pinLbl = sectionLabel("PIN");
        gbc.gridy = 4;
        gbc.insets = new Insets(8, 30, 2, 30);
        panel.add(pinLbl, gbc);

        pinField = new JPasswordField();
        styleInput(pinField);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 30, 8, 30);
        panel.add(pinField, gbc);

        loginStatus = new JLabel(" ", SwingConstants.CENTER);
        loginStatus.setFont(FONT_LABEL);
        loginStatus.setForeground(DANGER);
        gbc.gridy = 6;
        gbc.insets = new Insets(4, 30, 10, 30);
        panel.add(loginStatus, gbc);

        JButton loginBtn = primaryButton("LOGIN \u2192");
        loginBtn.addActionListener(e -> attemptLogin());
        gbc.gridy = 7;
        gbc.insets = new Insets(10, 30, 6, 30);
        panel.add(loginBtn, gbc);

        // Allow pressing Enter in PIN field to log in
        pinField.addActionListener(e -> attemptLogin());

        JLabel hint = new JLabel("<html><center>Demo accounts: 1001/1234, 1002/4321, 1003/0000</center></html>", SwingConstants.CENTER);
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hint.setForeground(TEXT_MUTED);
        gbc.gridy = 8;
        gbc.insets = new Insets(20, 30, 10, 30);
        panel.add(hint, gbc);

        return panel;
    }

    private void attemptLogin() {
        String acc = accField.getText().trim();
        String pin = new String(pinField.getPassword()).trim();

        if (acc.isEmpty() || pin.isEmpty()) {
            loginStatus.setText("Please enter both account number and PIN.");
            return;
        }

        boolean success = atm.login(acc, pin);
        if (success) {
            loginStatus.setText(" ");
            pinField.setText("");
            refreshDashboard();
            cardLayout.show(cards, "DASHBOARD");
        } else {
            loginStatus.setText("Invalid account number or PIN. Try again.");
            pinField.setText("");
        }
    }

    // ============================================================
    // DASHBOARD SCREEN
    // ============================================================
    private JPanel buildDashboardScreen() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(30, 25, 25, 25));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);

        welcomeLabel = new JLabel("Welcome, --");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        welcomeLabel.setForeground(TEXT_LIGHT);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel balanceCard = new JPanel();
        balanceCard.setLayout(new BoxLayout(balanceCard, BoxLayout.Y_AXIS));
        balanceCard.setBackground(CARD);
        balanceCard.setBorder(new CompoundBorder(
                new LineBorder(PRIMARY_DARK, 1, true),
                new EmptyBorder(20, 20, 20, 20)));
        balanceCard.setMaximumSize(new Dimension(5000, 100));
        balanceCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel balTitle = new JLabel("Available Balance");
        balTitle.setFont(FONT_LABEL);
        balTitle.setForeground(TEXT_MUTED);
        balTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        balanceLabel = new JLabel("$0.00");
        balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        balanceLabel.setForeground(PRIMARY);
        balanceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        balanceCard.add(balTitle);
        balanceCard.add(Box.createVerticalStrut(8));
        balanceCard.add(balanceLabel);

        top.add(welcomeLabel);
        top.add(Box.createVerticalStrut(20));
        top.add(balanceCard);

        JPanel menu = new JPanel(new GridLayout(4, 1, 0, 14));
        menu.setOpaque(false);
        menu.setBorder(new EmptyBorder(30, 0, 0, 0));

        JButton withdrawBtn = menuButton("\uD83D\uDCB5  Withdraw Cash", PRIMARY);
        withdrawBtn.addActionListener(e -> openTransactionScreen("WITHDRAW"));

        JButton depositBtn = menuButton("\uD83D\uDCB0  Deposit Cash", SUCCESS);
        depositBtn.addActionListener(e -> openTransactionScreen("DEPOSIT"));

        JButton historyBtn = menuButton("\uD83D\uDCDC  Transaction History", new Color(149, 117, 205));
        historyBtn.addActionListener(e -> openHistoryScreen());

        JButton logoutBtn = menuButton("\u23FB  Logout", DANGER);
        logoutBtn.addActionListener(e -> {
            atm.logout();
            accField.setText("");
            pinField.setText("");
            cardLayout.show(cards, "LOGIN");
        });

        menu.add(withdrawBtn);
        menu.add(depositBtn);
        menu.add(historyBtn);
        menu.add(logoutBtn);

        panel.add(top, BorderLayout.NORTH);
        panel.add(menu, BorderLayout.CENTER);

        return panel;
    }

    private void refreshDashboard() {
        BankAccount acc = atm.getCurrentAccount();
        if (acc != null) {
            welcomeLabel.setText("Welcome, " + acc.getAccountHolderName());
            balanceLabel.setText(BankAccount.formatCurrency(acc.getBalance()));
        }
    }

    // ============================================================
    // TRANSACTION SCREEN (Withdraw / Deposit)
    // ============================================================
    private JPanel buildTransactionScreen() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(30, 30, 25, 30));

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);

        txnTitle = new JLabel("Withdraw Cash");
        txnTitle.setFont(FONT_TITLE);
        txnTitle.setForeground(PRIMARY);
        txnTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel amtLbl = sectionLabel("Enter Amount ($)");
        amtLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        amountField = new JTextField();
        styleInput(amountField);
        amountField.setMaximumSize(new Dimension(300, 45));
        amountField.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Quick amount buttons
        JPanel quickPanel = new JPanel(new GridLayout(1, 4, 8, 0));
        quickPanel.setOpaque(false);
        quickPanel.setMaximumSize(new Dimension(320, 40));
        quickPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        int[] quickAmounts = {500, 1000, 2000, 5000};
        for (int qa : quickAmounts) {
            JButton qBtn = new JButton("$" + qa);
            qBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            qBtn.setFocusPainted(false);
            qBtn.setBackground(CARD);
            qBtn.setForeground(TEXT_LIGHT);
            qBtn.setBorder(new LineBorder(PRIMARY_DARK, 1, true));
            qBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            qBtn.addActionListener(e -> amountField.setText(String.valueOf(qa)));
            quickPanel.add(qBtn);
        }

        txnStatus = new JLabel(" ", SwingConstants.CENTER);
        txnStatus.setFont(FONT_LABEL);
        txnStatus.setAlignmentX(Component.CENTER_ALIGNMENT);
        txnStatus.setForeground(DANGER);

        JButton confirmBtn = primaryButton("CONFIRM");
        confirmBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        confirmBtn.setMaximumSize(new Dimension(300, 48));
        confirmBtn.addActionListener(e -> processTransaction());

        JButton cancelBtn = new JButton("\u2190 Back to Dashboard");
        cancelBtn.setFont(FONT_LABEL);
        cancelBtn.setForeground(TEXT_MUTED);
        cancelBtn.setBorderPainted(false);
        cancelBtn.setContentAreaFilled(false);
        cancelBtn.setFocusPainted(false);
        cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        cancelBtn.addActionListener(e -> {
            amountField.setText("");
            txnStatus.setText(" ");
            refreshDashboard();
            cardLayout.show(cards, "DASHBOARD");
        });

        center.add(txnTitle);
        center.add(Box.createVerticalStrut(30));
        center.add(amtLbl);
        center.add(Box.createVerticalStrut(6));
        center.add(amountField);
        center.add(Box.createVerticalStrut(12));
        center.add(quickPanel);
        center.add(Box.createVerticalStrut(18));
        center.add(txnStatus);
        center.add(Box.createVerticalStrut(10));
        center.add(confirmBtn);
        center.add(Box.createVerticalStrut(15));
        center.add(cancelBtn);

        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private void openTransactionScreen(String mode) {
        pendingMode = mode;
        amountField.setText("");
        txnStatus.setText(" ");
        txnStatus.setForeground(DANGER);
        if (mode.equals("WITHDRAW")) {
            txnTitle.setText("Withdraw Cash");
            txnTitle.setForeground(PRIMARY);
        } else {
            txnTitle.setText("Deposit Cash");
            txnTitle.setForeground(SUCCESS);
        }
        cardLayout.show(cards, "TRANSACTION");
    }

    private void processTransaction() {
        String input = amountField.getText().trim();
        if (input.isEmpty()) {
            txnStatus.setForeground(DANGER);
            txnStatus.setText("Please enter an amount.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(input);
        } catch (NumberFormatException ex) {
            txnStatus.setForeground(DANGER);
            txnStatus.setText("Please enter a valid number.");
            return;
        }

        ATM.TransactionResult result = pendingMode.equals("WITHDRAW")
                ? atm.withdraw(amount)
                : atm.deposit(amount);

        if (result.success) {
            txnStatus.setForeground(SUCCESS);
            txnStatus.setText(result.message);
            amountField.setText("");
            // brief pause feel, then return to dashboard
            Timer timer = new Timer(900, e -> {
                refreshDashboard();
                cardLayout.show(cards, "DASHBOARD");
            });
            timer.setRepeats(false);
            timer.start();
        } else {
            txnStatus.setForeground(DANGER);
            txnStatus.setText(result.message);
        }
    }

    // ============================================================
    // HISTORY SCREEN
    // ============================================================
    private JPanel buildHistoryScreen() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(30, 25, 25, 25));

        JLabel title = new JLabel("Transaction History");
        title.setFont(FONT_TITLE);
        title.setForeground(PRIMARY);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setBorder(new EmptyBorder(0, 0, 15, 0));

        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        historyArea.setBackground(CARD);
        historyArea.setForeground(TEXT_LIGHT);
        historyArea.setBorder(new EmptyBorder(12, 12, 12, 12));
        historyArea.setLineWrap(true);

        JScrollPane scroll = new JScrollPane(historyArea);
        scroll.setBorder(new LineBorder(PRIMARY_DARK, 1, true));

        JButton backBtn = new JButton("\u2190 Back to Dashboard");
        backBtn.setFont(FONT_LABEL);
        backBtn.setForeground(TEXT_MUTED);
        backBtn.setBorderPainted(false);
        backBtn.setContentAreaFilled(false);
        backBtn.setFocusPainted(false);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> {
            refreshDashboard();
            cardLayout.show(cards, "DASHBOARD");
        });

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.add(backBtn);

        panel.add(title, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private void openHistoryScreen() {
        BankAccount acc = atm.getCurrentAccount();
        if (acc != null) {
            List<String> history = acc.getTransactionHistory();
            if (history.isEmpty()) {
                historyArea.setText("No transactions yet.");
            } else {
                StringBuilder sb = new StringBuilder();
                for (int i = history.size() - 1; i >= 0; i--) {
                    sb.append(history.get(i)).append("\n\n");
                }
                historyArea.setText(sb.toString());
            }
            historyArea.setCaretPosition(0);
        }
        cardLayout.show(cards, "HISTORY");
    }

    // ============================================================
    // STYLE HELPERS
    // ============================================================
    private JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_MUTED);
        return lbl;
    }

    private void styleInput(JTextField field) {
        field.setFont(FONT_INPUT);
        field.setBackground(CARD);
        field.setForeground(TEXT_LIGHT);
        field.setCaretColor(TEXT_LIGHT);
        field.setBorder(new CompoundBorder(
                new LineBorder(PRIMARY_DARK, 1, true),
                new EmptyBorder(8, 12, 8, 12)));
    }

    private JButton primaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BTN);
        btn.setForeground(Color.WHITE);
        btn.setBackground(PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(12, 16, 12, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(PRIMARY_DARK);
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(PRIMARY);
            }
        });
        return btn;
    }

    private JButton menuButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setForeground(Color.WHITE);
        btn.setBackground(CARD);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new CompoundBorder(
                new LineBorder(color, 2, true),
                new EmptyBorder(14, 20, 14, 20)));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(color);
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(CARD);
            }
        });
        return btn;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            ATMInterfaceGUI app = new ATMInterfaceGUI();
            app.setVisible(true);
        });
    }
}