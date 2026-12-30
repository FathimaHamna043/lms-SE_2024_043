package lms.ui;

import lms.exception.ItemNotAvailableException;      // NEW
import lms.exception.MemberNotFoundException;        // NEW
import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;
import lms.model.Member;                             // NEW
import lms.service.LibraryController;                // CHANGED (was: import lms.service.Library;)

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * MainFrame - Week 9 (GUI II): events, dialogs and MVC.
 *
 * BorderLayout - the whole window (North, West, Center, South)
 * GridLayout   - the add-item form (label and field in each row)
 * FlowLayout   - the button row
 *
 * The buttons do nothing yet. Events are added next week.
 */
public class MainFrame extends JFrame {
    private final LibraryController controller;      // CHANGED (was: private final Library library;)
    private final DefaultTableModel tableModel;
    private final JTable table;                      // NEW (the table is now a field)

    // Widgets are created in the field declarations so they are never null in the constructor.
    private final JTextField idField = new JTextField(12);
    private final JTextField titleField = new JTextField(12);
    private final JTextField detailField = new JTextField(12);
    private final JComboBox<String> typeBox =
            new JComboBox<>(new String[]{"Book", "DVD", "Magazine"});
    private final JComboBox<String> memberBox = new JComboBox<>();    // NEW
    private final JButton addButton = new JButton("Add Item");
    private final JButton borrowButton = new JButton("Borrow");
    private final JButton returnButton = new JButton("Return");
    private final JTextField searchField = new JTextField(16);    //NEW
    private final JButton searchButton = new JButton("Search");     //NEW
    private final JButton reportButton = new JButton("Loan Report");     //NEW
    private final JLabel statusLabel = new JLabel(" Ready");

    public MainFrame(LibraryController controller) {
        super("Library Management System");
        this.controller = controller;
        this.tableModel = new DefaultTableModel(
                new String[]{"ID", "Title", "Type", "Detail", "Status"}, 0) {
            public boolean isCellEditable(int row, int column) {      // NEW
                return false; // the table is for reading only        // NEW
            }
        };
        this.table = new JTable(tableModel);                          // NEW

        setLayout(new BorderLayout());
        add(createHeading(), BorderLayout.NORTH);
        add(createFormPanel(), BorderLayout.WEST);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        wireEvents();  //NEW
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 460);     // CHANGED (was: 820)
        setLocationRelativeTo(null); // centre on the screen
        loadMembers();   //NEW
        refreshTable();
    }

    // ---- NORTH: heading ----
    private JPanel createHeading() {
        JLabel heading = new JLabel("Library Management System", SwingConstants.CENTER);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 20f));
        heading.setBorder(BorderFactory.createEmptyBorder(10, 0, 6, 0));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        searchBar.add(new JLabel("Search:"));
        searchBar.add(searchField);
        searchBar.add(searchButton);

        JPanel north = new JPanel(new BorderLayout());
        north.add(heading, BorderLayout.NORTH);
        north.add(searchBar, BorderLayout.CENTER);
        return north;
    }

    // ---- WEST: form ----
    private JPanel createFormPanel() {
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 8));
        form.setBorder(BorderFactory.createTitledBorder("New item"));
        form.add(new JLabel("Type:"));   form.add(typeBox);
        form.add(new JLabel("ID:"));     form.add(idField);
        form.add(new JLabel("Title:"));  form.add(titleField);
        form.add(new JLabel("Detail:")); form.add(detailField);
        form.add(new JLabel(""));        form.add(addButton);

        // The wrapper keeps the form at its natural height instead of stretching it.
        JPanel west = new JPanel(new BorderLayout());
        west.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 4));
        west.add(form, BorderLayout.NORTH);
        return west;
    }

    // ---- CENTER: table ----
    private JScrollPane createTablePanel() {
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);          // NEW
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(3).setPreferredWidth(140);
        table.getColumnModel().getColumn(4).setPreferredWidth(190);           // NEW
        // The JScrollPane is what shows the column headers and the scroll bar.
        return new JScrollPane(table);
    }

    // ---- SOUTH: status on the left, buttons on the right ----
    private JPanel createBottomPanel() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        buttons.add(new JLabel("Member:"));                           // NEW
        buttons.add(memberBox);                                       // NEW
        buttons.add(borrowButton);
        buttons.add(returnButton);
        buttons.add(reportButton);

        JPanel south = new JPanel(new BorderLayout());
        south.add(statusLabel, BorderLayout.WEST);
        south.add(buttons, BorderLayout.EAST);
        return south;
    }
    // ---- events: when this happens, run that ----                                    // NEW
    private void wireEvents() {
        addButton.addActionListener(e -> onAdd());
        borrowButton.addActionListener(e -> onBorrow());
        returnButton.addActionListener(e -> onReturn());
        searchButton.addActionListener(e -> refreshTable());
        searchField.addActionListener(e -> refreshTable());
        reportButton.addActionListener(e -> JOptionPane.showMessageDialog(this,
                controller.loanReport(), "Loan report", JOptionPane.INFORMATION_MESSAGE));
    }

    private void onAdd() {
        try {
            controller.addItem((String) typeBox.getSelectedItem(),
                    idField.getText().trim(), titleField.getText(), detailField.getText());
            setStatus("Added " + titleField.getText().trim());
            idField.setText("");
            titleField.setText("");
            detailField.setText("");
            refreshTable();
        } catch (IllegalArgumentException ex) {
            showWarning("Cannot add item", ex.getMessage());
        }
    }

    private void onBorrow() {
        String itemId = selectedItemId();
        if (itemId == null) {
            return;
        }
        String memberId = selectedMemberId();
        try {
            controller.borrow(itemId, memberId);
            setStatus(itemId + " borrowed by " + memberId);
            refreshTable();
        } catch (ItemNotAvailableException ex) {
            showWarning("Cannot borrow", ex.getMessage());
        } catch (MemberNotFoundException ex) {
            showWarning("Unknown member", ex.getMessage());
        }
    }

    private void onReturn() {
        String itemId = selectedItemId();
        if (itemId == null) {
            return;
        }
        try {
            controller.giveBack(itemId);
            setStatus(itemId + " returned");
            refreshTable();
        } catch (ItemNotAvailableException ex) {
            showWarning("Cannot return", ex.getMessage());
        }
    }

    // ---- helpers ----
    /** Returns the id of the selected row, or null (after telling the user) if none is selected. */
    private String selectedItemId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a row in the table first.",
                    "Nothing selected", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return (String) tableModel.getValueAt(row, 0);
    }

    /** The combo box text looks like "M001 - Nadeesha Perera"; the id is the part before " - ". */
    private String selectedMemberId() {
        String text = (String) memberBox.getSelectedItem();
        return text.split(" - ")[0];
    }

    private void showWarning(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.WARNING_MESSAGE);
        setStatus(title + ": " + message);
    }

    private void setStatus(String text) {
        statusLabel.setText(" " + text);
    }

    private void loadMembers() {
        memberBox.removeAllItems();
        for (Member member : controller.getMembers()) {
            memberBox.addItem(member.getMemberId() + " - " + member.getName());
        }
    }
    /** Clears the table and adds one row for every item in the library. */
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (LibraryItem item : controller.search(searchField.getText())) {    // CHANGED (was: library.getItems())
            tableModel.addRow(new Object[]{
                    item.getId(),
                    item.getTitle(),
                    item.getClass().getSimpleName(),
                    detailOf(item),
                    item.isBorrowed() ? "On loan: " + item.getBorrower().getName() : "Available"});
        }
    }

    private String detailOf(LibraryItem item) {
        if (item instanceof Book b) return b.getAuthor();
        if (item instanceof DVD d) return d.getDurationMinutes() + " min";
        if (item instanceof Magazine m) return "Issue " + m.getIssueNumber();
        return "";
    }
}