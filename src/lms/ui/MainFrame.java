package lms.ui;

import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;
import lms.service.Library;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * MainFrame - Week 8 (GUI I): layouts and widgets only.
 *
 * BorderLayout - the whole window (North, West, Center, South)
 * GridLayout   - the add-item form (label and field in each row)
 * FlowLayout   - the button row
 *
 * The buttons do nothing yet. Events are added next week.
 */
public class MainFrame extends JFrame {
    private final Library library;
    private final DefaultTableModel tableModel;

    // Widgets are created in the field declarations so they are never null in the constructor.
    private final JTextField idField = new JTextField(12);
    private final JTextField titleField = new JTextField(12);
    private final JTextField detailField = new JTextField(12);
    private final JComboBox<String> typeBox =
            new JComboBox<>(new String[]{"Book", "DVD", "Magazine"});

    private final JButton addButton = new JButton("Add Item");
    private final JButton borrowButton = new JButton("Borrow");
    private final JButton returnButton = new JButton("Return");
    private final JLabel statusLabel = new JLabel(" Ready");

    public MainFrame(Library library) {
        super("Library Management System");
        this.library = library;
        this.tableModel = new DefaultTableModel(
                new String[]{"ID", "Title", "Type", "Detail", "Status"}, 0);

        setLayout(new BorderLayout());
        add(createHeading(), BorderLayout.NORTH);
        add(createFormPanel(), BorderLayout.WEST);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 460);
        setLocationRelativeTo(null); // centre on the screen
        refreshTable();
    }

    // ---- NORTH: heading ----
    private JLabel createHeading() {
        JLabel heading = new JLabel("Library Management System", SwingConstants.CENTER);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 20f));
        heading.setBorder(BorderFactory.createEmptyBorder(10, 0, 6, 0));
        return heading;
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
        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(3).setPreferredWidth(140);
        // The JScrollPane is what shows the column headers and the scroll bar.
        return new JScrollPane(table);
    }

    // ---- SOUTH: status on the left, buttons on the right ----
    private JPanel createBottomPanel() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        buttons.add(borrowButton);
        buttons.add(returnButton);

        JPanel south = new JPanel(new BorderLayout());
        south.add(statusLabel, BorderLayout.WEST);
        south.add(buttons, BorderLayout.EAST);
        return south;
    }

    /** Clears the table and adds one row for every item in the library. */
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (LibraryItem item : library.getItems()) {
            tableModel.addRow(new Object[]{
                    item.getId(),
                    item.getTitle(),
                    item.getClass().getSimpleName(),
                    detailOf(item),
                    item.isBorrowed() ? "On loan" : "Available"});
        }
    }

    private String detailOf(LibraryItem item) {
        if (item instanceof Book b) return b.getAuthor();
        if (item instanceof DVD d) return d.getDurationMinutes() + " min";
        if (item instanceof Magazine m) return "Issue " + m.getIssueNumber();
        return "";
    }
}