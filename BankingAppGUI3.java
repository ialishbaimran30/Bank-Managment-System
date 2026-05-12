import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;

public class BankingAppGUI3 extends JFrame {
    private Bank bank;
    private JTextArea displayArea;
    private boolean isAdmin = false;
    private Client loggedClient = null;

    public BankingAppGUI3() {
        try {
            bank = BankFileHandler.loadBankData("bankdata.txt");
        } catch (IOException e) {
            bank = new Bank("National Bank");
        }
        showWelcomeScreen();
    }

    //adding colours
    private void styleMainTabs(JTabbedPane tabs) {
        tabs.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {

            private final Color[] tabColors = {
                    new Color(45, 127, 249),  // Clients / My Account
                    new Color(46, 204, 113),  // Accounts
                    new Color(155, 89, 182)   // Bank
            };

            @Override
            protected void paintTabBackground(
                    Graphics g, int tabPlacement, int tabIndex,
                    int x, int y, int w, int h, boolean isSelected) {

                Color c = tabColors[Math.min(tabIndex, tabColors.length - 1)];
                g.setColor(isSelected ? c.darker() : c);
                g.fillRect(x, y, w, h);
            }

            @Override
            protected void paintText(
                    Graphics g, int tabPlacement, Font font,
                    FontMetrics metrics, int tabIndex,
                    String title, Rectangle textRect, boolean isSelected) {

                g.setFont(font);
                g.setColor(Color.WHITE);
                g.drawString(title, textRect.x, textRect.y + metrics.getAscent());
            }
        });

        tabs.setBorder(null);
    }
    //sub tab colours
    private void styleSubTabButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
    }

//    new part....................
private void showWelcomeScreen() {
    JFrame welcomeFrame = new JFrame();
    welcomeFrame.setSize(450, 250);
    welcomeFrame.setLocationRelativeTo(null);
    welcomeFrame.setUndecorated(true); // no title bar, looks clean
    welcomeFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

    // Gradient background panel
    JPanel panel = new JPanel() {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            GradientPaint gp = new GradientPaint(
                    0, 0, new Color(52, 152, 219),
                    getWidth(), getHeight(), new Color(155, 89, 182)
            );
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
    };
    panel.setLayout(new BorderLayout());

    JLabel title = new JLabel("National Bank", SwingConstants.CENTER);
    title.setFont(new Font("Segoe UI", Font.BOLD, 32));
    title.setForeground(Color.WHITE);

    JLabel subtitle = new JLabel(
            "Secure • Smart • Reliable Banking",
            SwingConstants.CENTER
    );
    subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
    subtitle.setForeground(new Color(230, 230, 230));

    JPanel textPanel = new JPanel(new GridLayout(2, 1));
    textPanel.setOpaque(false);
    textPanel.add(title);
    textPanel.add(subtitle);

    panel.add(textPanel, BorderLayout.CENTER);

    welcomeFrame.add(panel);
    welcomeFrame.setVisible(true);

    // ⏱ Auto close after 5 seconds
    Timer timer = new Timer(2000, e -> {
        welcomeFrame.dispose();
        showLoginScreen();
    });
    timer.setRepeats(false);
    timer.start();
}





    private void showLoginScreen() {
        String[] options = {"Admin Login", "Client Login"};
        int choice = JOptionPane.showOptionDialog(
                this,
                "Select Login Type",
                "Login",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choice == 0) { // Admin
            adminLogin();
        } else if (choice == 1) { // Client
            clientLogin();
        } else {
            System.exit(0);
        }
    }

    private void adminLogin() {
        String user = JOptionPane.showInputDialog(this, "Enter Admin Username:");
        String pass = JOptionPane.showInputDialog(this, "Enter Admin Password:");

        if (bank.validateAdmin(user, pass)) {
            isAdmin = true;
            initUI();
            attachActions();
            setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Invalid Admin credentials!");
            System.exit(0);
        }
    }

    private void clientLogin() {
        String cnic = JOptionPane.showInputDialog(this, "Enter CNIC:");
        Client c = bank.searchCustomerDetail(cnic.trim()); // ✅ trim input
        if (c != null) {
            loggedClient = c;
            initUI();
            attachActions();
            setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Client not found!");
            showLoginScreen(); // ✅ return to login instead of exit }
        }
    }

    private void initUI() {
        setTitle("Banking Application");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        Color bgDark = new Color(30, 30, 30);
        Color panelBg = new Color(45, 45, 45);
        Color textFg = new Color(220, 220, 220);

        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(bgDark);

        displayArea = new JTextArea();
        displayArea.setBackground(new Color(25, 25, 25));
        displayArea.setForeground(textFg);
        displayArea.setCaretColor(textFg);
        displayArea.setEditable(false);
        displayArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(displayArea);
        scroll.setBorder(new EmptyBorder(10, 10, 10, 10));
        add(scroll, BorderLayout.CENTER);

        JTabbedPane tabs = new JTabbedPane();
        styleMainTabs(tabs);


        JPanel clientsTab = null;
        if (isAdmin) {
            // Admin gets all tabs

            clientsTab = new JPanel(new GridLayout(1, 3, 10, 10));
            JButton addClientBtn = new JButton("Add Client + Account");
            addClientBtn.setBackground(new Color(52, 152, 219));
            addClientBtn.setForeground(Color.WHITE);
            addClientBtn.setFocusPainted(false);
            addClientBtn.setBorderPainted(false);
            addClientBtn.setOpaque(true);


            JButton searchBtn = new JButton("Search by CNIC");
            searchBtn.setBackground(new Color(192, 57, 43));
            searchBtn.setForeground(Color.WHITE);
            searchBtn.setFocusPainted(false);
            searchBtn.setBorderPainted(false);
            searchBtn.setOpaque(true);

            JButton removeBtn = new JButton("Remove Client");
            removeBtn .setBackground(new Color(39, 174, 96));
            removeBtn .setForeground(Color.WHITE);
            removeBtn .setFocusPainted(false);
            removeBtn .setBorderPainted(false);
            removeBtn .setOpaque(true);

            clientsTab.add(addClientBtn);
            clientsTab.add(searchBtn);
            clientsTab.add(removeBtn);

            JPanel accountsTab = new JPanel(new GridLayout(1, 2, 10, 10));
            JButton depositBtn = new JButton("Deposit");
            depositBtn .setBackground(new Color(230, 126, 34));
            depositBtn.setForeground(Color.WHITE);
            depositBtn .setFocusPainted(false);
            depositBtn .setBorderPainted(false);
            depositBtn .setOpaque(true);

            JButton withdrawBtn = new JButton("Withdraw");
            withdrawBtn .setBackground(new Color(241, 196, 15));
            withdrawBtn .setForeground(Color.WHITE);
            withdrawBtn .setFocusPainted(false);
            withdrawBtn .setBorderPainted(false);
            withdrawBtn .setOpaque(true);

            accountsTab.add(depositBtn);
            accountsTab.add(withdrawBtn);

            JPanel bankTab = new JPanel(new GridLayout(1, 3, 10, 10));
            JButton showBtn = new JButton("Show Bank Data");
            showBtn .setBackground(new Color(155, 89, 182));
            showBtn .setForeground(Color.WHITE);
            showBtn .setFocusPainted(false);
            showBtn .setBorderPainted(false);
            showBtn .setOpaque(true);
            JButton saveBtn = new JButton("Save to File");
            saveBtn .setBackground(new Color(233, 30, 99));
            saveBtn .setForeground(Color.WHITE);
            saveBtn .setFocusPainted(false);
            saveBtn .setBorderPainted(false);
            saveBtn .setOpaque(true);
            JButton loadBtn = new JButton("Load from File");
            loadBtn.setBackground(new Color(52, 152, 219));
            loadBtn .setForeground(Color.WHITE);
            loadBtn .setFocusPainted(false);
            loadBtn .setBorderPainted(false);
            loadBtn .setOpaque(true);
            bankTab.add(showBtn);
            bankTab.add(saveBtn);
            bankTab.add(loadBtn);
            JButton exitBtn = new JButton("Exit");
            exitBtn .setBackground(new Color(192, 57, 43));
            exitBtn .setForeground(Color.WHITE);
            exitBtn .setFocusPainted(false);
            exitBtn .setBorderPainted(false);
            exitBtn .setOpaque(true);
            bankTab.add(exitBtn);
            exitBtn.putClientProperty("role", "exit");


            tabs.addTab("Clients", clientsTab);
            tabs.addTab("Accounts", accountsTab);
            tabs.addTab("Bank", bankTab);

            addClientBtn.putClientProperty("role", "addClient");
            searchBtn.putClientProperty("role", "searchClient");
            removeBtn.putClientProperty("role", "removeClient");
            depositBtn.putClientProperty("role", "deposit");
            withdrawBtn.putClientProperty("role", "withdraw");
            showBtn.putClientProperty("role", "show");
            saveBtn.putClientProperty("role", "save");
            loadBtn.putClientProperty("role", "load");
//            colours
            clientsTab.setBackground(new Color(45, 45, 45));
            accountsTab.setBackground(new Color(45, 45, 45));
            bankTab.setBackground(new Color(45, 45, 45));


        } else {
            // Client only gets limited tab
            JPanel clientTab = new JPanel(new GridLayout(1, 5, 10, 10)); // 5 buttons
            JButton depositBtn = new JButton("Deposit");
            depositBtn .setBackground(new Color(230, 126, 34));
            depositBtn.setForeground(Color.WHITE);
            depositBtn .setFocusPainted(false);
            depositBtn .setBorderPainted(false);
            depositBtn .setOpaque(true);
            JButton withdrawBtn = new JButton("Withdraw");
            withdrawBtn .setBackground(new Color(241, 196, 15));
            withdrawBtn .setForeground(Color.WHITE);
            withdrawBtn .setFocusPainted(false);
            withdrawBtn .setBorderPainted(false);
            withdrawBtn .setOpaque(true);

            JButton showBtn = new JButton("Show My Account");
            showBtn .setBackground(new Color(52, 152, 219));
            showBtn .setForeground(Color.WHITE);
            showBtn .setFocusPainted(false);
            showBtn .setBorderPainted(false);
            showBtn .setOpaque(true);
            JButton addAccountBtn = new JButton("Add Account");
            addAccountBtn .setBackground(new Color(39, 174, 96));
            addAccountBtn .setForeground(Color.WHITE);
            addAccountBtn .setFocusPainted(false);
            addAccountBtn .setBorderPainted(false);
            addAccountBtn .setOpaque(true);
            JButton exitBtn = new JButton("Exit");
            exitBtn .setBackground(new Color(192, 57, 43));
            exitBtn .setForeground(Color.WHITE);
            exitBtn .setFocusPainted(false);
            exitBtn .setBorderPainted(false);
            exitBtn .setOpaque(true);

            clientTab.add(addAccountBtn);
            clientTab.add(depositBtn);
            clientTab.add( withdrawBtn);
            clientTab.add(showBtn);
            clientTab.add(exitBtn);
            clientTab.setBackground(new Color(45, 45, 45));


            exitBtn.putClientProperty("role", "exit");
            addAccountBtn.putClientProperty("role", "addAccount"); // optional role

            tabs.addTab("My Account", clientTab);

            depositBtn.putClientProperty("role", "deposit");
            withdrawBtn.putClientProperty("role", "withdraw");
            showBtn.putClientProperty("role", "showClient");
        }
        add(tabs, BorderLayout.SOUTH);
    }

    private void attachActions() {
        JTabbedPane tabs = (JTabbedPane) getContentPane().getComponent(1);
        for (int i = 0; i < tabs.getTabCount(); i++) {
            JPanel panel = (JPanel) tabs.getComponentAt(i);
            for (Component comp : panel.getComponents()) {
                attachButton((JButton) comp);
            }
        }
    }

    // Helper method to show an input dialog
    private String prompt(String msg) {
        return JOptionPane.showInputDialog(this, msg);
    }

    private boolean isCancelled(String s) {
        return s == null || s.trim().isEmpty();
    }

    private Float parseFloatSafe(String s) {
        try {
            return Float.parseFloat(s.trim());
        } catch (Exception e) {
            return null;
        }
    }

    private void append(String msg) {
        displayArea.append(msg + "\n");
    }

    private void addClient() {
        String name = prompt("Enter Name:");
        if (isCancelled(name)) { append("Client creation cancelled."); return; }

        String cnic = prompt("Enter CNIC:");
        if (isCancelled(cnic)) { append("Client creation cancelled."); return; }

        String phone = prompt("Enter Phone:");
        if (isCancelled(phone)) { append("Client creation cancelled."); return; }

        Person p = new Person(name.trim(), cnic.trim(), phone.trim());
        Client c = bank.addClient(p);

        String amtStr = prompt("Enter Initial Deposit:");
        if (isCancelled(amtStr)) { append("Account creation cancelled."); return; }

        Float amt = parseFloatSafe(amtStr);
        if (amt == null || amt < 0) { append("Invalid amount. Operation cancelled."); return; }

        Account a = bank.addAccount(c.getId(), amt, c);
        append("Client and Account created: " + a);
    }
    private void searchClient() {
        String cnic = prompt("Enter CNIC:");
        if (isCancelled(cnic)) {
            append("Search cancelled.");
            return;
        }

        Client c = bank.searchCustomerDetail(cnic.trim());
        if (c != null) {
            append("Client found:\n" + c);
        } else {
            append("No client found with CNIC " + cnic);
        }
    }
    private void removeClient() {
        String id = prompt("Enter Client ID (e.g., CL1):");
        if (isCancelled(id)) { append("Removal cancelled."); return; }

        boolean removed = bank.removeClient(id.trim());
        if (removed) append("Client removed and accounts destroyed.");
        else append("Client ID not found.");
    }

    private void deposit() {
        String accNo = prompt("Enter Account Number:");
        if (isCancelled(accNo)) { append("Deposit cancelled."); return; }

        String amtStr = prompt("Enter Deposit Amount:");
        if (isCancelled(amtStr)) { append("Deposit cancelled."); return; }

        Float amt = parseFloatSafe(amtStr);
        if (amt == null || amt < 0) { append("Invalid amount."); return; }

        Account acc = bank.searchAccount(accNo.trim());
        if (acc != null) {
            acc.deposit(amt);
            append("Deposit successful! New balance: " + acc.getAmount());
        } else {
            append("Account not found!");
        }
    }

    private void withdraw() {
        String accNo = prompt("Enter Account Number:");
        if (isCancelled(accNo)) { append("Withdrawal cancelled."); return; }

        String amtStr = prompt("Enter Withdraw Amount:");
        if (isCancelled(amtStr)) { append("Withdrawal cancelled."); return; }

        Float amt = parseFloatSafe(amtStr);
        if (amt == null || amt < 0) { append("Invalid amount."); return; }

        Account acc = bank.searchAccount(accNo.trim());
        if (acc != null) {
            try {
                acc.withdraw(amt);
                append("Withdrawal successful! Remaining balance: " + acc.getAmount());
            } catch (IllegalArgumentException ex) {
                append("Withdrawal failed: " + ex.getMessage());
            }
        } else {
            append("Account not found!");
        }
    }

    private void showData() {
        append(bank.toString());
        for (Client c : bank.getClients()) {
            append(c.toString());
            for (Account a : c.getAccounts()) {
                append("  " + a.toString());
            }
        }
        append("Total Bank Amount: " + bank.totalAmount());
    }

    private void addAccountForClient() {
        if (loggedClient == null) {
            append("No client logged in.");
            return;
        }

        String amtStr = prompt("Enter Initial Deposit for new account:");
        if (isCancelled(amtStr)) {
            append("Account creation cancelled.");
            return;
        }

        Float amt = parseFloatSafe(amtStr);
        if (amt == null || amt < 0) {
            append("Invalid amount. Operation cancelled.");
            return;
        }

        Account a = bank.addAccount(loggedClient.getId(), amt, loggedClient);
        append("New account created for client: " + a);

        try {
            BankFileHandler.saveBankData(bank, "bankdata.txt");
            append("Bank data updated in bankdata.txt");
        } catch (IOException ex) {
            append("Error saving data: " + ex.getMessage());
        }
    }


    private void saveData() {
        try {
            BankFileHandler.saveBankData(bank, "bankdata.txt");
            append("Data saved to bankdata.txt");
        } catch (IOException ex) {
            append("Error saving data: " + ex.getMessage());
        }
    }

    private void loadData() {
        try {
            bank = BankFileHandler.loadBankData("bankdata.txt");
            append("Data loaded from bankdata.txt");
        } catch (IOException ex) {
            append("Error loading data: " + ex.getMessage());
        }
    }


    private void attachButton(JButton btn) {
        String role = (String) btn.getClientProperty("role");
        btn.addActionListener(e -> {
            switch (role) {
                case "addClient": addClient(); break;
                case "searchClient": searchClient(); break;
                case "removeClient": removeClient(); break;
                case "deposit": deposit(); break;
                case "withdraw": withdraw(); break;
                case "show": showData(); break;
                case "save": saveData(); break;
                case "load": loadData(); break;
                case "showClient": showClientData(); break;
                case "addAccount": addAccountForClient(); break;
                case "exit": this.dispose(); // close current window
                    new BankingAppGUI3(); // reopen login page
                    break;
            }
        });
    }

    private void showClientData() {
        if (loggedClient != null) {
            append("Your Data:\n" + loggedClient);
            for (Account a : loggedClient.getAccounts()) {
                append(a.toString());
            }
        }
    }


    // Existing methods (addClient, deposit, withdraw, etc.) remain unchanged
    // but deposit/withdraw should check if loggedClient != null when client is logged in


    public static void main(String[] args) {
        SwingUtilities.invokeLater(BankingAppGUI3::new);
    }
}