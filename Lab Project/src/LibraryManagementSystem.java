import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class LibraryManagementSystem extends JFrame {

    // Distinct Emerald / Warm Library Theme Palette
    private static final Color PRIMARY_DARK = new Color(24, 58, 55);      // Deep Forest Teal
    private static final Color PRIMARY_ACCENT = new Color(46, 125, 110);  // Emerald Green
    private static final Color WARM_BG = new Color(247, 245, 240);        // Warm Cream Paper Background
    private static final Color CARD_BG = new Color(255, 253, 249);        // Ivory White
    private static final Color GOLD_ACCENT = new Color(184, 134, 11);     // Library Brass/Gold

    private List<Book> bookList;
    private List<Member> memberList;
    private List<BorrowRecord> borrowList;

    // Dashboard Labels
    private JLabel lblTotalBooks, lblTotalMembers, lblActiveBorrows;

    // Home Tab Components (Quick Book Finder & Rack/Table Locator)
    private JTextField txtHomeBookSearch;
    private JComboBox<String> cmbHomeCategory;
    private DefaultTableModel homeBooksModel;
    private JTable homeBooksTable;
    private JLabel lblHomeSelectedBookInfo;

    // Books Tab Components (Librarian Management)
    private JTextField txtBookId, txtBookTitle, txtBookAuthor, txtRack, txtTableNo, txtCopies, txtBookSearch;
    private JComboBox<String> cmbBookCategory;
    private DefaultTableModel booksModel;
    private JTable booksTable;

    // Members Tab Components
    private JTextField txtMemId, txtMemName, txtMemPhone, txtMemSearch;
    private JComboBox<String> cmbMemType;
    private DefaultTableModel membersModel;
    private JTable membersTable;

    // Borrow / Issue Tab Components
    private JComboBox<String> cmbSelectMember, cmbSelectBook, cmbBorrowDays;
    private JTextField txtBorrowCustomerFilter;
    private JLabel lblDueDatePreview;
    private DefaultTableModel borrowModel;
    private JTable borrowTable;

    public LibraryManagementSystem() {
        bookList = LibraryStorage.loadBooks();
        memberList = LibraryStorage.loadMembers();
        borrowList = LibraryStorage.loadBorrows();

        setTitle("Central Library Management System");
        setSize(1160, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(WARM_BG);
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(root);

        // Top Navigation & Summary Header
        root.add(createTopBanner(), BorderLayout.NORTH);

        // Left Sidebar + Main Content Area (Home Tab First!)
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.LEFT);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabs.setBackground(CARD_BG);
        tabs.setForeground(PRIMARY_DARK);

        tabs.addTab("  Home / Find Books  ", createHomePanel());
        tabs.addTab("  Manage Books & Racks  ", createBooksPanel());
        tabs.addTab("  Customers / Members  ", createMembersPanel());
        tabs.addTab("  Issue & Return Books  ", createBorrowPanel());

        root.add(tabs, BorderLayout.CENTER);

        refreshHomeBooksTable("", "All Categories");
        refreshBooksTable("");
        refreshMembersTable("");
        refreshBorrowTable();
        refreshIssueDropdowns("");
        prepareNextCustomerForm();
        updateSummaryStats();
    }

    private JPanel createTopBanner() {
        JPanel banner = new JPanel(new BorderLayout(15, 10));
        banner.setBackground(PRIMARY_DARK);
        banner.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("CENTRAL LIBRARY MANAGEMENT SYSTEM");
        title.setFont(new Font("Georgia", Font.BOLD, 22));
        title.setForeground(new Color(245, 240, 225));

        JLabel sub = new JLabel("Librarian Desk  |  Books: BK-101+  |  Customers: C-101+");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(180, 215, 205));

        JPanel left = new JPanel(new GridLayout(2, 1, 0, 3));
        left.setOpaque(false);
        left.add(title);
        left.add(sub);

        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setOpaque(false);

        lblTotalBooks = createBadge("Total Book Titles: 0", PRIMARY_ACCENT);
        lblTotalMembers = createBadge("Registered Customers: 0", GOLD_ACCENT);
        lblActiveBorrows = createBadge("Currently Borrowed: 0", new Color(165, 65, 55));

        stats.add(lblTotalBooks);
        stats.add(lblTotalMembers);
        stats.add(lblActiveBorrows);

        banner.add(left, BorderLayout.WEST);
        banner.add(stats, BorderLayout.EAST);
        return banner;
    }

    private JLabel createBadge(String text, Color bg) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(Color.WHITE);
        lbl.setOpaque(true);
        lbl.setBackground(bg);
        lbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 80), 1),
                new EmptyBorder(8, 14, 8, 14)
        ));
        return lbl;
    }

    // ==================== 0. HOME / QUICK BOOK SEARCH & RACK FINDER ====================
    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(14, 14, 14, 14));

        // Top Search Hero Card
        JPanel heroCard = new JPanel(new BorderLayout(12, 10));
        heroCard.setBackground(WARM_BG);
        heroCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_ACCENT, 1),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JLabel heading = new JLabel("Library Book Search & Rack / Table Locator");
        heading.setFont(new Font("Georgia", Font.BOLD, 18));
        heading.setForeground(PRIMARY_DARK);

        JLabel subHeading = new JLabel("Search any book by Title, Book ID (e.g. BK-101), Author, or Rack/Table to check availability & location.");
        subHeading.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subHeading.setForeground(new Color(80, 90, 85));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBox.setOpaque(false);
        titleBox.add(heading);
        titleBox.add(subHeading);

        // Search input + Category filter + Clear button
        JPanel searchControls = new JPanel(new BorderLayout(10, 0));
        searchControls.setOpaque(false);

        txtHomeBookSearch = new JTextField();
        txtHomeBookSearch.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtHomeBookSearch.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_ACCENT, 2),
                new EmptyBorder(8, 12, 8, 12)
        ));

        cmbHomeCategory = new JComboBox<>(new String[]{
                "All Categories", "Computer Science", "Programming", "Mathematics", "Literature", "Science", "History", "Reference"
        });
        cmbHomeCategory.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cmbHomeCategory.setPreferredSize(new Dimension(180, 38));

        JButton btnResetHome = createButton("Reset Search", new Color(100, 110, 115));

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightControls.setOpaque(false);
        rightControls.add(cmbHomeCategory);
        rightControls.add(btnResetHome);

        searchControls.add(txtHomeBookSearch, BorderLayout.CENTER);
        searchControls.add(rightControls, BorderLayout.EAST);

        heroCard.add(titleBox, BorderLayout.NORTH);
        heroCard.add(searchControls, BorderLayout.SOUTH);

        // Center Table showing Books & Locations
        String[] cols = {"Book ID", "Book Title", "Author", "Category", "Rack & Table Location", "Available Copies", "Status"};
        homeBooksModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        homeBooksTable = new JTable(homeBooksModel);
        styleTable(homeBooksTable);

        // Highlight Location Column
        homeBooksTable.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) c.setForeground(PRIMARY_DARK);
                setFont(getFont().deriveFont(Font.BOLD));
                return c;
            }
        });

        // Highlight Availability Status Column
        homeBooksTable.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = value.toString();
                if (!isSelected) {
                    if (status.equals("AVAILABLE")) {
                        c.setForeground(new Color(39, 174, 96));
                    } else {
                        c.setForeground(new Color(192, 57, 43));
                    }
                }
                setFont(getFont().deriveFont(Font.BOLD));
                return c;
            }
        });

        // Bottom Selected Book Location Card
        JPanel bottomLocationCard = new JPanel(new BorderLayout());
        bottomLocationCard.setBackground(PRIMARY_DARK);
        bottomLocationCard.setBorder(new EmptyBorder(12, 16, 12, 16));

        lblHomeSelectedBookInfo = new JLabel("Click any book from the list above to view its exact Rack & Reading Table location.");
        lblHomeSelectedBookInfo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblHomeSelectedBookInfo.setForeground(new Color(245, 240, 225));
        bottomLocationCard.add(lblHomeSelectedBookInfo, BorderLayout.CENTER);

        panel.add(heroCard, BorderLayout.NORTH);
        panel.add(new JScrollPane(homeBooksTable), BorderLayout.CENTER);
        panel.add(bottomLocationCard, BorderLayout.SOUTH);

        // Listeners
        txtHomeBookSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                refreshHomeBooksTable(txtHomeBookSearch.getText(), cmbHomeCategory.getSelectedItem().toString());
            }
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                refreshHomeBooksTable(txtHomeBookSearch.getText(), cmbHomeCategory.getSelectedItem().toString());
            }
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                refreshHomeBooksTable(txtHomeBookSearch.getText(), cmbHomeCategory.getSelectedItem().toString());
            }
        });

        cmbHomeCategory.addActionListener(e ->
                refreshHomeBooksTable(txtHomeBookSearch.getText(), cmbHomeCategory.getSelectedItem().toString())
        );

        btnResetHome.addActionListener(e -> {
            txtHomeBookSearch.setText("");
            cmbHomeCategory.setSelectedIndex(0);
            lblHomeSelectedBookInfo.setText("Click any book from the list above to view its exact Rack & Reading Table location.");
        });

        homeBooksTable.getSelectionModel().addListSelectionListener(e -> {
            int row = homeBooksTable.getSelectedRow();
            if (row >= 0) {
                String bId = homeBooksModel.getValueAt(row, 0).toString();
                String bTitle = homeBooksModel.getValueAt(row, 1).toString();
                String bLoc = homeBooksModel.getValueAt(row, 4).toString();
                String bAvail = homeBooksModel.getValueAt(row, 5).toString();
                lblHomeSelectedBookInfo.setText(
                        "Selected Book: [" + bId + "] " + bTitle + "   |   Location: " + bLoc + "   |   Available Copies: " + bAvail
                );
            }
        });

        return panel;
    }

    // ==================== 1. BOOKS & RACK/TABLE MANAGEMENT ====================
    private JPanel createBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(WARM_BG);
        formCard.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(PRIMARY_ACCENT, 1),
                "Librarian Book Entry & Shelf/Table Location (Book ID: BK-101+)",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14), PRIMARY_DARK
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtBookId = new JTextField(10);
        txtBookTitle = new JTextField(16);
        txtBookAuthor = new JTextField(14);
        cmbBookCategory = new JComboBox<>(new String[]{"Computer Science", "Programming", "Mathematics", "Literature", "Science", "History", "Reference"});
        txtRack = new JTextField("Rack-A1", 8);
        txtTableNo = new JTextField("Table-1", 8);
        txtCopies = new JTextField("5", 6);

        addGridItem(formCard, gbc, 0, 0, "Book ID:", txtBookId);
        addGridItem(formCard, gbc, 2, 0, "Book Title:", txtBookTitle);
        addGridItem(formCard, gbc, 4, 0, "Author:", txtBookAuthor);

        addGridItem(formCard, gbc, 0, 1, "Category:", cmbBookCategory);
        addGridItem(formCard, gbc, 2, 1, "Rack No:", txtRack);
        addGridItem(formCard, gbc, 4, 1, "Reading Table:", txtTableNo);

        addGridItem(formCard, gbc, 0, 2, "Total Copies:", txtCopies);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);
        JButton btnAddBook = createButton("Add Book", PRIMARY_ACCENT);
        JButton btnUpdateBook = createButton("Update Book", new Color(36, 113, 163));
        JButton btnDeleteBook = createButton("Delete Book", new Color(185, 55, 50));
        JButton btnClearBook = createButton("Clear", new Color(100, 110, 115));

        btnRow.add(btnAddBook);
        btnRow.add(btnUpdateBook);
        btnRow.add(btnDeleteBook);
        btnRow.add(btnClearBook);

        gbc.gridx = 2;
        gbc.gridy = 2;
        gbc.gridwidth = 4;
        formCard.add(btnRow, gbc);

        JPanel centerBox = new JPanel(new BorderLayout(8, 8));
        centerBox.setOpaque(false);

        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.setOpaque(false);
        JLabel lblSearch = new JLabel("Search Books (ID, Title, Author, Rack or Table): ");
        lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 12));
        txtBookSearch = new JTextField();
        searchBar.add(lblSearch, BorderLayout.WEST);
        searchBar.add(txtBookSearch, BorderLayout.CENTER);

        String[] cols = {"Book ID", "Title", "Author", "Category", "Rack & Table Location", "Total", "Available"};
        booksModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        booksTable = new JTable(booksModel);
        styleTable(booksTable);

        booksTable.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) c.setForeground(PRIMARY_DARK);
                setFont(getFont().deriveFont(Font.BOLD));
                return c;
            }
        });

        centerBox.add(searchBar, BorderLayout.NORTH);
        centerBox.add(new JScrollPane(booksTable), BorderLayout.CENTER);

        panel.add(formCard, BorderLayout.NORTH);
        panel.add(centerBox, BorderLayout.CENTER);

        btnAddBook.addActionListener(e -> addBook());
        btnUpdateBook.addActionListener(e -> updateBook());
        btnDeleteBook.addActionListener(e -> deleteBook());
        btnClearBook.addActionListener(e -> clearBookForm());

        txtBookSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refreshBooksTable(txtBookSearch.getText()); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refreshBooksTable(txtBookSearch.getText()); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refreshBooksTable(txtBookSearch.getText()); }
        });

        booksTable.getSelectionModel().addListSelectionListener(e -> {
            int row = booksTable.getSelectedRow();
            if (row >= 0) {
                txtBookId.setText(booksModel.getValueAt(row, 0).toString());
                txtBookTitle.setText(booksModel.getValueAt(row, 1).toString());
                txtBookAuthor.setText(booksModel.getValueAt(row, 2).toString());
                cmbBookCategory.setSelectedItem(booksModel.getValueAt(row, 3).toString());
                String loc = booksModel.getValueAt(row, 4).toString();
                if (loc.contains("/")) {
                    String[] parts = loc.split("/");
                    txtRack.setText(parts[0].trim());
                    txtTableNo.setText(parts[1].trim());
                } else {
                    txtRack.setText(loc);
                    txtTableNo.setText("");
                }
                txtCopies.setText(booksModel.getValueAt(row, 5).toString());
            }
        });

        return panel;
    }

    // ==================== 2. CUSTOMERS / MEMBERS MANAGEMENT ====================
    private JPanel createMembersPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(WARM_BG);
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(GOLD_ACCENT, 1),
                "Add / Manage Customer (Auto ID: C-101+)",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14), PRIMARY_DARK
        ));
        formPanel.setPreferredSize(new Dimension(350, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtMemId = new JTextField();
        txtMemId.setEditable(false);
        txtMemId.setBackground(new Color(235, 238, 235));
        txtMemId.setFont(new Font("Segoe UI", Font.BOLD, 13));
        txtMemId.setForeground(PRIMARY_DARK);

        txtMemName = new JTextField();
        txtMemPhone = new JTextField();
        cmbMemType = new JComboBox<>(new String[]{"Student", "Faculty", "General Reader"});

        addGridItem(formPanel, gbc, 0, 0, "Customer ID (Auto):", txtMemId);
        addGridItem(formPanel, gbc, 0, 1, "Full Name:", txtMemName);
        addGridItem(formPanel, gbc, 0, 2, "Phone No:", txtMemPhone);
        addGridItem(formPanel, gbc, 0, 3, "Member Type:", cmbMemType);

        JPanel btnGrid = new JPanel(new GridLayout(2, 2, 10, 10));
        btnGrid.setOpaque(false);
        JButton btnAddMem = createButton("Add Customer", PRIMARY_ACCENT);
        JButton btnUpdateMem = createButton("Update", new Color(36, 113, 163));
        JButton btnDeleteMem = createButton("Delete", new Color(185, 55, 50));
        JButton btnClearMem = createButton("New / Clear", new Color(100, 110, 115));

        btnGrid.add(btnAddMem);
        btnGrid.add(btnUpdateMem);
        btnGrid.add(btnDeleteMem);
        btnGrid.add(btnClearMem);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 8, 8, 8);
        formPanel.add(btnGrid, gbc);

        // Right Table
        JPanel rightBox = new JPanel(new BorderLayout(8, 8));
        rightBox.setOpaque(false);

        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.setOpaque(false);
        JLabel lblMemSearch = new JLabel("Search Customer by ID (e.g. C-101) / Name / Phone: ");
        lblMemSearch.setFont(new Font("Segoe UI", Font.BOLD, 12));
        txtMemSearch = new JTextField();
        searchBar.add(lblMemSearch, BorderLayout.WEST);
        searchBar.add(txtMemSearch, BorderLayout.CENTER);

        String[] cols = {"Customer ID", "Full Name", "Phone Number", "Member Type"};
        membersModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        membersTable = new JTable(membersModel);
        styleTable(membersTable);

        rightBox.add(searchBar, BorderLayout.NORTH);
        rightBox.add(new JScrollPane(membersTable), BorderLayout.CENTER);

        panel.add(formPanel, BorderLayout.WEST);
        panel.add(rightBox, BorderLayout.CENTER);

        btnAddMem.addActionListener(e -> addMember());
        btnUpdateMem.addActionListener(e -> updateMember());
        btnDeleteMem.addActionListener(e -> deleteMember());
        btnClearMem.addActionListener(e -> prepareNextCustomerForm());

        txtMemSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refreshMembersTable(txtMemSearch.getText()); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refreshMembersTable(txtMemSearch.getText()); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refreshMembersTable(txtMemSearch.getText()); }
        });

        membersTable.getSelectionModel().addListSelectionListener(e -> {
            int row = membersTable.getSelectedRow();
            if (row >= 0) {
                txtMemId.setText(membersModel.getValueAt(row, 0).toString());
                txtMemName.setText(membersModel.getValueAt(row, 1).toString());
                txtMemPhone.setText(membersModel.getValueAt(row, 2).toString());
                cmbMemType.setSelectedItem(membersModel.getValueAt(row, 3).toString());
            }
        });

        return panel;
    }

    // ==================== 3. ISSUE & RETURN BOOKS ====================
    private JPanel createBorrowPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Issue Book Box
        JPanel issueCard = new JPanel(new GridBagLayout());
        issueCard.setBackground(WARM_BG);
        issueCard.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(PRIMARY_ACCENT, 1),
                "Borrow Book (Search/Select Customer ID, Book & Duration)",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14), PRIMARY_DARK
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtBorrowCustomerFilter = new JTextField(12);
        txtBorrowCustomerFilter.setToolTipText("Type Customer ID (e.g. C-101) or Name to filter");

        cmbSelectMember = new JComboBox<>();
        cmbSelectMember.setPreferredSize(new Dimension(230, 30));

        cmbSelectBook = new JComboBox<>();
        cmbSelectBook.setPreferredSize(new Dimension(280, 30));

        cmbBorrowDays = new JComboBox<>(new String[]{"3 Days", "5 Days", "7 Days", "14 Days", "21 Days", "30 Days"});
        cmbBorrowDays.setSelectedItem("7 Days");

        lblDueDatePreview = new JLabel("Return Due Date: " + LocalDate.now().plusDays(7));
        lblDueDatePreview.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblDueDatePreview.setForeground(PRIMARY_DARK);

        JButton btnIssueBook = createButton("Confirm Borrow Book", PRIMARY_ACCENT);

        // Row 0: Search Customer ID + Select Customer Dropdown
        gbc.gridx = 0; gbc.gridy = 0;
        issueCard.add(new JLabel("Search Customer ID:"), gbc);
        gbc.gridx = 1;
        issueCard.add(txtBorrowCustomerFilter, gbc);

        gbc.gridx = 2;
        issueCard.add(new JLabel("Select Customer:"), gbc);
        gbc.gridx = 3;
        issueCard.add(cmbSelectMember, gbc);

        // Row 1: Select Book + Borrow Duration
        gbc.gridx = 0; gbc.gridy = 1;
        issueCard.add(new JLabel("Select Book:"), gbc);
        gbc.gridx = 1;
        issueCard.add(cmbSelectBook, gbc);

        gbc.gridx = 2;
        issueCard.add(new JLabel("Borrow Duration:"), gbc);
        gbc.gridx = 3;
        issueCard.add(cmbBorrowDays, gbc);

        // Row 2: Due Date Preview + Confirm Button
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        issueCard.add(lblDueDatePreview, gbc);

        gbc.gridx = 2; gbc.gridwidth = 2;
        issueCard.add(btnIssueBook, gbc);

        // Borrow Records Table
        String[] cols = {"Issue ID", "Customer ID", "Customer Name", "Book ID", "Book Title", "Issue Date", "Days", "Due Date", "Status"};
        borrowModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        borrowTable = new JTable(borrowModel);
        styleTable(borrowTable);

        borrowTable.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String st = value.toString();
                if (!isSelected) {
                    if (st.contains("OVERDUE")) {
                        c.setForeground(new Color(192, 57, 43));
                    } else if (st.contains("BORROWED")) {
                        c.setForeground(new Color(211, 84, 0));
                    } else {
                        c.setForeground(new Color(39, 174, 96));
                    }
                }
                setFont(getFont().deriveFont(Font.BOLD));
                return c;
            }
        });

        // Bottom Return Bar
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setBackground(WARM_BG);
        bottomBar.setBorder(new EmptyBorder(10, 14, 10, 14));

        JLabel tip = new JLabel("Select a borrowed row above and click 'Return Selected Book' when customer returns it.");
        tip.setFont(new Font("Segoe UI", Font.ITALIC, 12));

        JButton btnReturnBook = createButton("Return Selected Book", GOLD_ACCENT);

        bottomBar.add(tip, BorderLayout.WEST);
        bottomBar.add(btnReturnBook, BorderLayout.EAST);

        panel.add(issueCard, BorderLayout.NORTH);
        panel.add(new JScrollPane(borrowTable), BorderLayout.CENTER);
        panel.add(bottomBar, BorderLayout.SOUTH);

        txtBorrowCustomerFilter.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filterCustomerDropdown(txtBorrowCustomerFilter.getText());
            }
        });

        cmbBorrowDays.addActionListener(e -> updateDuePreview());
        btnIssueBook.addActionListener(e -> issueBook());
        btnReturnBook.addActionListener(e -> returnSelectedBook());

        return panel;
    }

    // ==================== AUTO CUSTOMER ID GENERATOR (C-101+) ====================
    private String generateNextCustomerId() {
        int maxNum = 100; // Starts from C-101
        for (Member m : memberList) {
            String id = m.getMemberId().toUpperCase().trim();
            if (id.startsWith("C-")) {
                try {
                    int num = Integer.parseInt(id.substring(2));
                    if (num > maxNum) {
                        maxNum = num;
                    }
                } catch (NumberFormatException ignored) {}
            }
        }
        return "C-" + (maxNum + 1);
    }

    private void prepareNextCustomerForm() {
        txtMemId.setText(generateNextCustomerId());
        txtMemName.setText("");
        txtMemPhone.setText("");
        if (membersTable != null) {
            membersTable.clearSelection();
        }
    }

    // ==================== HELPER & CRUD METHODS ====================
    private void addGridItem(JPanel p, GridBagConstraints gbc, int x, int y, String label, JComponent comp) {
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.gridwidth = 1;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        p.add(lbl, gbc);

        gbc.gridx = x + 1;
        p.add(comp, gbc);
    }

    private void styleTable(JTable table) {
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(PRIMARY_DARK);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bg.darker(), 1),
                new EmptyBorder(8, 14, 8, 14)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        Color hover = bg.darker();
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(hover); }
            public void mouseExited(MouseEvent e) { btn.setBackground(bg); }
        });
        return btn;
    }

    private void syncAllBookViews() {
        refreshHomeBooksTable(
                txtHomeBookSearch != null ? txtHomeBookSearch.getText() : "",
                cmbHomeCategory != null ? cmbHomeCategory.getSelectedItem().toString() : "All Categories"
        );
        refreshBooksTable(txtBookSearch != null ? txtBookSearch.getText() : "");
        refreshIssueDropdowns(txtBorrowCustomerFilter != null ? txtBorrowCustomerFilter.getText() : "");
    }

    private void addBook() {
        try {
            String id = txtBookId.getText().trim();
            String title = txtBookTitle.getText().trim();
            String author = txtBookAuthor.getText().trim();
            String cat = cmbBookCategory.getSelectedItem().toString();
            String rack = txtRack.getText().trim();
            String table = txtTableNo.getText().trim();
            int copies = Integer.parseInt(txtCopies.getText().trim());

            if (id.isEmpty() || title.isEmpty() || author.isEmpty() || rack.isEmpty() || table.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all book & rack/table details!", "Missing Info", JOptionPane.WARNING_MESSAGE);
                return;
            }
            for (Book b : bookList) {
                if (b.getBookId().equalsIgnoreCase(id)) {
                    JOptionPane.showMessageDialog(this, "Book ID already exists!", "Duplicate ID", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            String location = rack + " / " + table;
            bookList.add(new Book(id, title, author, cat, location, copies, copies));
            LibraryStorage.saveBooks(bookList);
            syncAllBookViews();
            updateSummaryStats();
            clearBookForm();
            JOptionPane.showMessageDialog(this, "Book added & saved to data/books.txt!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Total copies must be a valid integer!", "Invalid Number", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateBook() {
        String id = txtBookId.getText().trim();
        for (Book b : bookList) {
            if (b.getBookId().equalsIgnoreCase(id)) {
                try {
                    int newTotal = Integer.parseInt(txtCopies.getText().trim());
                    int borrowedCount = b.getTotalCopies() - b.getAvailableCopies();
                    if (newTotal < borrowedCount) {
                        JOptionPane.showMessageDialog(this, "Total copies cannot be less than currently borrowed (" + borrowedCount + ")!");
                        return;
                    }
                    b.setTitle(txtBookTitle.getText().trim());
                    b.setAuthor(txtBookAuthor.getText().trim());
                    b.setCategory(cmbBookCategory.getSelectedItem().toString());
                    b.setRackShelf(txtRack.getText().trim() + " / " + txtTableNo.getText().trim());
                    b.setTotalCopies(newTotal);
                    b.setAvailableCopies(newTotal - borrowedCount);

                    LibraryStorage.saveBooks(bookList);
                    syncAllBookViews();
                    JOptionPane.showMessageDialog(this, "Book updated in data/books.txt!");
                    return;
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Invalid input values.");
                    return;
                }
            }
        }
        JOptionPane.showMessageDialog(this, "Select a valid book from the table first.");
    }

    private void deleteBook() {
        String id = txtBookId.getText().trim();
        boolean removed = bookList.removeIf(b -> b.getBookId().equalsIgnoreCase(id));
        if (removed) {
            LibraryStorage.saveBooks(bookList);
            syncAllBookViews();
            updateSummaryStats();
            clearBookForm();
            JOptionPane.showMessageDialog(this, "Book deleted from data/books.txt!");
        } else {
            JOptionPane.showMessageDialog(this, "Select a book row to delete.");
        }
    }

    private void clearBookForm() {
        txtBookId.setText("");
        txtBookTitle.setText("");
        txtBookAuthor.setText("");
        txtRack.setText("Rack-A1");
        txtTableNo.setText("Table-1");
        txtCopies.setText("5");
        booksTable.clearSelection();
    }

    private void addMember() {
        String name = txtMemName.getText().trim();
        String phone = txtMemPhone.getText().trim();
        String type = cmbMemType.getSelectedItem().toString();

        if (name.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Customer Name and Phone Number!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Always generate fresh unique sequential Customer ID (C-101, C-102, ...)
        String autoId = generateNextCustomerId();

        memberList.add(new Member(autoId, name, phone, type));
        LibraryStorage.saveMembers(memberList);
        refreshMembersTable(txtMemSearch.getText());
        refreshIssueDropdowns(txtBorrowCustomerFilter.getText());
        updateSummaryStats();
        prepareNextCustomerForm();
        JOptionPane.showMessageDialog(this, "Customer added with ID: " + autoId + " & saved to data/members.txt!");
    }

    private void updateMember() {
        String id = txtMemId.getText().trim();
        for (Member m : memberList) {
            if (m.getMemberId().equalsIgnoreCase(id)) {
                if (txtMemName.getText().trim().isEmpty() || txtMemPhone.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Name and Phone cannot be empty!");
                    return;
                }
                m.setName(txtMemName.getText().trim());
                m.setPhone(txtMemPhone.getText().trim());
                m.setMemberType(cmbMemType.getSelectedItem().toString());
                LibraryStorage.saveMembers(memberList);
                refreshMembersTable(txtMemSearch.getText());
                refreshIssueDropdowns(txtBorrowCustomerFilter.getText());
                JOptionPane.showMessageDialog(this, "Customer (" + id + ") updated in data/members.txt!");
                return;
            }
        }
        JOptionPane.showMessageDialog(this, "Select an existing customer row from the table to update.");
    }

    private void deleteMember() {
        String id = txtMemId.getText().trim();
        boolean removed = memberList.removeIf(m -> m.getMemberId().equalsIgnoreCase(id));
        if (removed) {
            LibraryStorage.saveMembers(memberList);
            refreshMembersTable(txtMemSearch.getText());
            refreshIssueDropdowns(txtBorrowCustomerFilter.getText());
            updateSummaryStats();
            prepareNextCustomerForm();
            JOptionPane.showMessageDialog(this, "Customer deleted from data/members.txt!");
        } else {
            JOptionPane.showMessageDialog(this, "Select a customer row first.");
        }
    }

    private void updateDuePreview() {
        if (cmbBorrowDays.getSelectedItem() == null) return;
        int days = Integer.parseInt(cmbBorrowDays.getSelectedItem().toString().split(" ")[0]);
        lblDueDatePreview.setText("Return Due Date: " + LocalDate.now().plusDays(days));
    }

    private void issueBook() {
        if (cmbSelectMember.getSelectedItem() == null || cmbSelectBook.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Both Customer and Available Book must be selected!");
            return;
        }

        String memStr = cmbSelectMember.getSelectedItem().toString();
        String memId = memStr.split(" - ")[0];
        String memName = memStr.split(" - ")[1];

        String bookStr = cmbSelectBook.getSelectedItem().toString();
        String bookId = bookStr.split(" - ")[0];

        Book targetBook = null;
        for (Book b : bookList) {
            if (b.getBookId().equals(bookId)) {
                targetBook = b;
                break;
            }
        }
        if (targetBook == null || targetBook.getAvailableCopies() <= 0) {
            JOptionPane.showMessageDialog(this, "Selected book is currently unavailable!");
            return;
        }

        int days = Integer.parseInt(cmbBorrowDays.getSelectedItem().toString().split(" ")[0]);
        LocalDate today = LocalDate.now();
        LocalDate due = today.plusDays(days);
        String issueId = "ISS-" + (1001 + borrowList.size());

        BorrowRecord rec = new BorrowRecord(
                issueId, memId, memName, targetBook.getBookId(), targetBook.getTitle(),
                today.toString(), days, due.toString(), "BORROWED"
        );

        targetBook.setAvailableCopies(targetBook.getAvailableCopies() - 1);
        borrowList.add(rec);

        LibraryStorage.saveBooks(bookList);
        LibraryStorage.saveBorrows(borrowList);

        syncAllBookViews();
        refreshBorrowTable();
        updateSummaryStats();

        JOptionPane.showMessageDialog(this,
                "Book Issued Successfully!\nCustomer: " + memName + " (" + memId + ")\n" +
                "Book: " + targetBook.getTitle() + "\nDuration: " + days + " Days (Due: " + due + ")");
    }

    private void returnSelectedBook() {
        int row = borrowTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a borrow record row first!");
            return;
        }

        String issueId = borrowModel.getValueAt(row, 0).toString();
        for (BorrowRecord r : borrowList) {
            if (r.getIssueId().equals(issueId)) {
                if (r.getStatus().equals("RETURNED")) {
                    JOptionPane.showMessageDialog(this, "This book has already been returned!");
                    return;
                }
                r.setStatus("RETURNED");
                for (Book b : bookList) {
                    if (b.getBookId().equals(r.getBookId())) {
                        b.setAvailableCopies(Math.min(b.getTotalCopies(), b.getAvailableCopies() + 1));
                        break;
                    }
                }
                LibraryStorage.saveBooks(bookList);
                LibraryStorage.saveBorrows(borrowList);
                syncAllBookViews();
                refreshBorrowTable();
                updateSummaryStats();
                JOptionPane.showMessageDialog(this, "Book marked as RETURNED & stock restored in books.txt!");
                return;
            }
        }
    }

    private void refreshHomeBooksTable(String query, String category) {
        homeBooksModel.setRowCount(0);
        String q = query.toLowerCase().trim();
        for (Book b : bookList) {
            boolean matchesCat = category.equals("All Categories") || b.getCategory().equalsIgnoreCase(category);
            boolean matchesQuery = q.isEmpty() || b.getBookId().toLowerCase().contains(q)
                    || b.getTitle().toLowerCase().contains(q)
                    || b.getAuthor().toLowerCase().contains(q)
                    || b.getRackShelf().toLowerCase().contains(q);

            if (matchesCat && matchesQuery) {
                String status = b.getAvailableCopies() > 0 ? "AVAILABLE" : "OUT OF STOCK";
                homeBooksModel.addRow(new Object[]{
                        b.getBookId(), b.getTitle(), b.getAuthor(), b.getCategory(),
                        b.getRackShelf(), b.getAvailableCopies() + " / " + b.getTotalCopies(), status
                });
            }
        }
    }

    private void refreshBooksTable(String query) {
        booksModel.setRowCount(0);
        String q = query.toLowerCase().trim();
        for (Book b : bookList) {
            if (q.isEmpty() || b.getBookId().toLowerCase().contains(q)
                    || b.getTitle().toLowerCase().contains(q)
                    || b.getAuthor().toLowerCase().contains(q)
                    || b.getRackShelf().toLowerCase().contains(q)) {
                booksModel.addRow(new Object[]{
                        b.getBookId(), b.getTitle(), b.getAuthor(), b.getCategory(),
                        b.getRackShelf(), b.getTotalCopies(), b.getAvailableCopies()
                });
            }
        }
    }

    private void refreshMembersTable(String query) {
        membersModel.setRowCount(0);
        String q = query.toLowerCase().trim();
        for (Member m : memberList) {
            if (q.isEmpty() || m.getMemberId().toLowerCase().contains(q)
                    || m.getName().toLowerCase().contains(q)
                    || m.getPhone().toLowerCase().contains(q)) {
                membersModel.addRow(new Object[]{
                        m.getMemberId(), m.getName(), m.getPhone(), m.getMemberType()
                });
            }
        }
    }

    private void refreshBorrowTable() {
        borrowModel.setRowCount(0);
        LocalDate today = LocalDate.now();
        for (BorrowRecord r : borrowList) {
            String displayStatus = r.getStatus();
            if (displayStatus.equals("BORROWED")) {
                try {
                    LocalDate due = LocalDate.parse(r.getDueDate());
                    if (today.isAfter(due)) {
                        long lateDays = ChronoUnit.DAYS.between(due, today);
                        displayStatus = "OVERDUE (" + lateDays + "d late)";
                    }
                } catch (Exception ignored) {}
            }
            borrowModel.addRow(new Object[]{
                    r.getIssueId(), r.getMemberId(), r.getMemberName(),
                    r.getBookId(), r.getBookTitle(), r.getIssueDate(),
                    r.getDaysAllowed() + " Days", r.getDueDate(), displayStatus
            });
        }
    }

    private void filterCustomerDropdown(String query) {
        cmbSelectMember.removeAllItems();
        String q = query.toLowerCase().trim();
        for (Member m : memberList) {
            if (q.isEmpty() || m.getMemberId().toLowerCase().contains(q)
                    || m.getName().toLowerCase().contains(q)
                    || m.getPhone().toLowerCase().contains(q)) {
                cmbSelectMember.addItem(m.getMemberId() + " - " + m.getName());
            }
        }
    }

    private void refreshIssueDropdowns(String customerQuery) {
        filterCustomerDropdown(customerQuery);

        cmbSelectBook.removeAllItems();
        for (Book b : bookList) {
            if (b.getAvailableCopies() > 0) {
                cmbSelectBook.addItem(b.getBookId() + " - " + b.getTitle() + " [" + b.getRackShelf() + "]");
            }
        }
    }

    private void updateSummaryStats() {
        int active = 0;
        for (BorrowRecord r : borrowList) {
            if (r.getStatus().equals("BORROWED")) active++;
        }
        lblTotalBooks.setText("Total Book Titles: " + bookList.size());
        lblTotalMembers.setText("Registered Customers: " + memberList.size());
        lblActiveBorrows.setText("Currently Borrowed: " + active);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            new LibraryManagementSystem().setVisible(true);
        });
    }
}
