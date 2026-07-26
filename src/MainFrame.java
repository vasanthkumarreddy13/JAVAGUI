import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Optional;

/**
 * Library Management System — main window.
 *
 * Layout: a dark sidebar (navigation) + a CardLayout content area on the
 * right, mirroring a typical modern dashboard rather than a stock
 * JOptionPane-driven CRUD app.
 */
public class MainFrame extends JFrame {

    private final Library library = new Library();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel();

    // Kept as fields so different panels can refresh each other.
    private DefaultTableModel catalogueModel;
    private JLabel dashBooksStat, dashAvailableStat, dashMembersStat, dashQueueStat;
    private DefaultListModel<String> queueListModel;

    public MainFrame() {
        super("StudyFlow LMS — Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 680);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout());

        add(buildSidebar(), BorderLayout.WEST);

        content.setLayout(cardLayout);
        content.setBackground(Theme.BG);
        content.setBorder(new EmptyBorder(28, 32, 28, 32));
        content.add(buildDashboardPanel(), "dashboard");
        content.add(buildCataloguePanel(), "catalogue");
        content.add(buildAddBookPanel(), "addbook");
        content.add(buildIssueReturnPanel(), "issue");
        content.add(buildMembersPanel(), "members");
        content.add(buildQueuePanel(), "queue");
        add(content, BorderLayout.CENTER);

        refreshDashboard();

        // Save data safely whenever the window is closed.
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                library.saveToDisk();
            }
        });
    }

    // ------------------------------------------------------------ sidebar

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setBackground(Theme.PANEL);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(24, 16, 24, 16));

        JLabel brand = new JLabel("📚  StudyFlow LMS");
        brand.setFont(new Font("SansSerif", Font.BOLD, 16));
        brand.setForeground(Theme.TEXT);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.setBorder(new EmptyBorder(0, 4, 24, 0));
        sidebar.add(brand);

        sidebar.add(navButton("Dashboard", "dashboard"));
        sidebar.add(navButton("Book Catalogue", "catalogue"));
        sidebar.add(navButton("Add Book", "addbook"));
        sidebar.add(navButton("Issue / Return", "issue"));
        sidebar.add(navButton("Members", "members"));
        sidebar.add(navButton("Reservation Queue", "queue"));

        sidebar.add(Box.createVerticalGlue());
        JLabel footer = new JLabel("<html>Data persists to<br>./data/*.csv on exit</html>");
        footer.setFont(Theme.FONT_SMALL);
        footer.setForeground(Theme.TEXT_DIM);
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(footer);

        return sidebar;
    }

    private JButton navButton(String label, String cardName) {
        JButton b = new JButton(label);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        b.setFont(Theme.FONT_BODY);
        b.setForeground(Theme.TEXT_DIM);
        b.setBackground(Theme.PANEL);
        b.setBorder(new EmptyBorder(8, 10, 8, 10));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> {
            cardLayout.show(content, cardName);
            if (cardName.equals("dashboard")) refreshDashboard();
            if (cardName.equals("catalogue")) refreshCatalogueTable(null);
            if (cardName.equals("queue")) refreshQueueList();
        });
        return b;
    }

    // ---------------------------------------------------------- dashboard

    private JPanel buildDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel title = Theme.h1("Overview");
        JLabel sub = Theme.dim("A quick snapshot of the library right now.");
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(sub);
        header.setBorder(new EmptyBorder(0, 0, 20, 0));
        panel.add(header, BorderLayout.NORTH);

        JPanel statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        statsRow.setOpaque(false);
        dashBooksStat = new JLabel();
        dashAvailableStat = new JLabel();
        dashMembersStat = new JLabel();
        dashQueueStat = new JLabel();
        statsRow.add(statCard("Titles in catalogue", dashBooksStat));
        statsRow.add(statCard("Copies available now", dashAvailableStat));
        statsRow.add(statCard("Registered members", dashMembersStat));
        statsRow.add(statCard("Waiting on a reservation", dashQueueStat));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(statsRow, BorderLayout.NORTH);
        panel.add(wrapper, BorderLayout.CENTER);
        return panel;
    }

    private Theme.Card statCard(String label, JLabel valueLabel) {
        Theme.Card card = new Theme.Card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        valueLabel.setForeground(Theme.TEAL);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel caption = Theme.dim(label);
        caption.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(caption);
        return card;
    }

    private void refreshDashboard() {
        List<Book> books = library.getAllBooksSortedByTitle();
        int totalAvailable = books.stream().mapToInt(Book::getAvailableCopies).sum();
        dashBooksStat.setText(String.valueOf(books.size()));
        dashAvailableStat.setText(String.valueOf(totalAvailable));
        dashMembersStat.setText(String.valueOf(library.getAllMembers().size()));
        dashQueueStat.setText(String.valueOf(library.getReservationQueueSnapshot().size()));
    }

    // ---------------------------------------------------------- catalogue

    private JPanel buildCataloguePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setOpaque(false);
        panel.add(Theme.h1("Book Catalogue"), BorderLayout.NORTH);

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        JTextField searchField = Theme.textField();
        searchField.putClientProperty("JTextField.placeholderText", "Search by title or author…");
        Theme.Button searchBtn = new Theme.Button("Search", true);
        Theme.Button clearBtn = new Theme.Button("Clear", false);
        JPanel searchBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBtns.setOpaque(false);
        searchBtns.add(searchBtn);
        searchBtns.add(clearBtn);
        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(searchBtns, BorderLayout.EAST);

        catalogueModel = new DefaultTableModel(
                new Object[]{"ID", "Title", "Author", "ISBN", "Total", "Available"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = new JTable(catalogueModel);
        styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Theme.CARD);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));

        searchBtn.addActionListener(e -> refreshCatalogueTable(searchField.getText().trim()));
        clearBtn.addActionListener(e -> { searchField.setText(""); refreshCatalogueTable(null); });

        Theme.Button deleteBtn = new Theme.Button("Delete selected book", false);
        deleteBtn.setForeground(Theme.DANGER);
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a book row first.");
                return;
            }
            String id = (String) catalogueModel.getValueAt(row, 0);
            library.deleteBook(id);
            library.saveToDisk();
            refreshCatalogueTable(null);
            refreshDashboard();
        });

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(searchRow, BorderLayout.CENTER);

        JPanel north = new JPanel(new BorderLayout(0, 10));
        north.setOpaque(false);
        north.add(Theme.h1("Book Catalogue"), BorderLayout.NORTH);
        north.add(top, BorderLayout.SOUTH);

        panel.removeAll();
        panel.add(north, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(deleteBtn, BorderLayout.SOUTH);

        refreshCatalogueTable(null);
        return panel;
    }

    private void styleTable(JTable table) {
        table.setBackground(Theme.CARD);
        table.setForeground(Theme.TEXT);
        table.setGridColor(Theme.BORDER);
        table.setRowHeight(28);
        table.setFont(Theme.FONT_BODY);
        table.setSelectionBackground(Theme.TEAL.darker());
        table.setSelectionForeground(Theme.TEXT);
        table.getTableHeader().setBackground(Theme.PANEL);
        table.getTableHeader().setForeground(Theme.TEXT_DIM);
        table.getTableHeader().setFont(Theme.FONT_H2);
    }

    private void refreshCatalogueTable(String query) {
        catalogueModel.setRowCount(0);
        List<Book> books = (query == null || query.isEmpty())
                ? library.getAllBooksSortedByTitle()
                : library.searchContains(query);
        for (Book b : books) {
            catalogueModel.addRow(new Object[]{
                    b.getId(), b.getTitle(), b.getAuthor(), b.getIsbn(),
                    b.getTotalCopies(), b.getAvailableCopies()
            });
        }
    }

    // ---------------------------------------------------------- add book

    private JPanel buildAddBookPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.add(Theme.h1("Add a New Book"), BorderLayout.NORTH);

        Theme.Card form = new Theme.Card();
        form.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0;

        JTextField titleField = Theme.textField();
        JTextField authorField = Theme.textField();
        JTextField isbnField = Theme.textField();
        JSpinner copiesSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        Theme.styleField((JComponent) copiesSpinner.getEditor());

        addFormRow(form, gc, 0, "Title", titleField);
        addFormRow(form, gc, 1, "Author", authorField);
        addFormRow(form, gc, 2, "ISBN", isbnField);
        addFormRow(form, gc, 3, "Copies", copiesSpinner);

        Theme.Button saveBtn = new Theme.Button("Add to catalogue", true);
        gc.gridx = 1; gc.gridy = 4;
        form.add(saveBtn, gc);

        saveBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            String isbn = isbnField.getText().trim();
            int copies = (Integer) copiesSpinner.getValue();
            if (title.isEmpty() || author.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Title and author are required.");
                return;
            }
            Book book = new Book(library.nextBookId(), title, author, isbn, copies);
            library.addBook(book);
            library.saveToDisk();
            titleField.setText(""); authorField.setText(""); isbnField.setText("");
            copiesSpinner.setValue(1);
            refreshDashboard();
            JOptionPane.showMessageDialog(this, "\"" + title + "\" added with ID " + book.getId() + ".");
        });

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(20, 0, 0, 0));
        wrap.add(form, BorderLayout.NORTH);
        panel.add(wrap, BorderLayout.CENTER);
        return panel;
    }

    private void addFormRow(JPanel form, GridBagConstraints gc, int row, String label, JComponent field) {
        gc.gridx = 0; gc.gridy = row; gc.weightx = 0;
        JLabel l = Theme.h2(label);
        form.add(l, gc);
        gc.gridx = 1; gc.weightx = 1;
        field.setPreferredSize(new Dimension(280, field.getPreferredSize().height));
        form.add(field, gc);
    }

    // ---------------------------------------------------------- issue/return

    private JPanel buildIssueReturnPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.add(Theme.h1("Issue / Return a Book"), BorderLayout.NORTH);

        Theme.Card form = new Theme.Card();
        form.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;

        JTextField bookIdField = Theme.textField();
        JTextField memberIdField = Theme.textField();
        addFormRow(form, gc, 0, "Book ID (e.g. B001)", bookIdField);
        addFormRow(form, gc, 1, "Member ID (e.g. M001)", memberIdField);

        Theme.Button issueBtn = new Theme.Button("Issue book", true);
        Theme.Button returnBtn = new Theme.Button("Return book", false);
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.add(issueBtn);
        btnRow.add(returnBtn);
        gc.gridx = 1; gc.gridy = 2;
        form.add(btnRow, gc);

        issueBtn.addActionListener(e -> {
            String bookId = bookIdField.getText().trim();
            String memberId = memberIdField.getText().trim();
            Optional<Book> book = library.findById(bookId);
            if (book.isEmpty()) { warn("No book with ID " + bookId); return; }
            if (library.getMember(memberId) == null) { warn("No member with ID " + memberId); return; }

            boolean issued = library.issueBook(bookId, memberId);
            library.saveToDisk();
            refreshDashboard();
            if (issued) {
                JOptionPane.showMessageDialog(this, "Issued \"" + book.get().getTitle() + "\" to " + memberId + ".");
            } else {
                JOptionPane.showMessageDialog(this,
                        "No copies left — " + memberId + " has been added to the reservation queue.");
            }
        });

        returnBtn.addActionListener(e -> {
            String bookId = bookIdField.getText().trim();
            Optional<Book> book = library.findById(bookId);
            if (book.isEmpty()) { warn("No book with ID " + bookId); return; }
            String result = library.returnBook(bookId);
            library.saveToDisk();
            refreshDashboard();
            JOptionPane.showMessageDialog(this, result);
        });

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(20, 0, 0, 0));
        wrap.add(form, BorderLayout.NORTH);
        panel.add(wrap, BorderLayout.CENTER);
        return panel;
    }

    private void warn(String msg) { JOptionPane.showMessageDialog(this, msg, "Notice", JOptionPane.WARNING_MESSAGE); }

    // ---------------------------------------------------------- members

    private JPanel buildMembersPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setOpaque(false);
        panel.add(Theme.h1("Members"), BorderLayout.NORTH);

        DefaultListModel<String> listModel = new DefaultListModel<>();
        library.getAllMembers().forEach(m -> listModel.addElement(m.toString()));
        JList<String> memberList = new JList<>(listModel);
        memberList.setBackground(Theme.CARD);
        memberList.setForeground(Theme.TEXT);
        memberList.setFont(Theme.FONT_BODY);
        memberList.setBorder(new EmptyBorder(10, 10, 10, 10));
        JScrollPane scroll = new JScrollPane(memberList);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));

        JPanel addRow = new JPanel(new BorderLayout(8, 0));
        addRow.setOpaque(false);
        addRow.setBorder(new EmptyBorder(14, 0, 0, 0));
        JTextField nameField = Theme.textField();
        Theme.Button addBtn = new Theme.Button("Register member", true);
        addRow.add(nameField, BorderLayout.CENTER);
        addRow.add(addBtn, BorderLayout.EAST);

        addBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) return;
            Member m = library.addMember(name);
            listModel.addElement(m.toString());
            nameField.setText("");
            library.saveToDisk();
            refreshDashboard();
        });

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(Theme.h1("Members"), BorderLayout.NORTH);
        north.add(addRow, BorderLayout.SOUTH);

        panel.removeAll();
        panel.add(north, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ---------------------------------------------------------- queue

    private JPanel buildQueuePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setOpaque(false);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(Theme.h1("Reservation Queue"), BorderLayout.NORTH);
        north.add(Theme.dim("First-in, first-out — the member at the top is served next when a copy is returned."),
                BorderLayout.SOUTH);
        panel.add(north, BorderLayout.NORTH);

        queueListModel = new DefaultListModel<>();
        JList<String> queueList = new JList<>(queueListModel);
        queueList.setBackground(Theme.CARD);
        queueList.setForeground(Theme.TEXT);
        queueList.setFont(Theme.FONT_BODY);
        queueList.setBorder(new EmptyBorder(10, 10, 10, 10));
        JScrollPane scroll = new JScrollPane(queueList);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        panel.add(scroll, BorderLayout.CENTER);

        refreshQueueList();
        return panel;
    }

    private void refreshQueueList() {
        if (queueListModel == null) return;
        queueListModel.clear();
        List<ReservationRequest> queue = library.getReservationQueueSnapshot();
        if (queue.isEmpty()) {
            queueListModel.addElement("No one is waiting right now.");
        } else {
            int position = 1;
            for (ReservationRequest r : queue) {
                queueListModel.addElement(position + ". " + r.toString());
                position++;
            }
        }
    }

    public static void main(String[] args) {
        // A dark title bar / native feel where supported; falls back silently otherwise.
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
