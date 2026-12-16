import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MainApp extends JFrame {
    private final MemberDAO dao = new MemberDAO();
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);

    // Form fields
    private final JTextField nameField = new JTextField(20);
    private final JTextField ageField = new JTextField(20);
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"Monthly", "Yearly", "Student"});
    private final JTextField feeField = new JTextField(20);
    private final JButton saveButton = new JButton("Add member");
    private int editingId = 0; // 0 = adding a new member, otherwise editing this Id

    // Table
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Full name", "Age", "Membership", "Monthly fee"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private List<Member> members = new ArrayList<>();

    public MainApp() {
        super("Gym Member Manager");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(650, 420);
        setLocationRelativeTo(null);
        setJMenuBar(buildMenu());
        content.add(buildFormPanel(), "form");
        content.add(buildListPanel(), "list");
        add(content);
        showForm(null);
    }

    private JMenuBar buildMenu() {
        JMenu menu = new JMenu("Menu");
        JMenuItem add = new JMenuItem("Add member");
        JMenuItem list = new JMenuItem("View members");
        JMenuItem exit = new JMenuItem("Exit");
        add.addActionListener(e -> showForm(null));
        list.addActionListener(e -> showList());
        exit.addActionListener(e -> dispose());
        menu.add(add);
        menu.add(list);
        menu.addSeparator();
        menu.add(exit);
        JMenuBar bar = new JMenuBar();
        bar.add(menu);
        return bar;
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.add(new JLabel("Full name:"));
        form.add(nameField);
        form.add(new JLabel("Age:"));
        form.add(ageField);
        form.add(new JLabel("Membership:"));
        form.add(typeBox);
        form.add(new JLabel("Monthly fee:"));
        form.add(feeField);
        form.add(new JLabel());
        form.add(saveButton);
        saveButton.addActionListener(e -> save());

        JPanel wrapper = new JPanel(); // keeps the form from stretching
        wrapper.add(form);
        return wrapper;
    }

    private JPanel buildListPanel() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JButton edit = new JButton("Edit selected");
        JButton delete = new JButton("Delete selected");
        edit.addActionListener(e -> {
            Member m = selected();
            if (m != null) showForm(m);
        });
        delete.addActionListener(e -> deleteSelected());

        JPanel buttons = new JPanel();
        buttons.add(edit);
        buttons.add(delete);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    /** Shows the form: empty for a new member, filled in for editing. */
    private void showForm(Member m) {
        editingId = m == null ? 0 : m.id;
        nameField.setText(m == null ? "" : m.fullName);
        ageField.setText(m == null ? "" : String.valueOf(m.age));
        typeBox.setSelectedItem(m == null ? "Monthly" : m.type);
        feeField.setText(m == null ? "" : m.fee.toPlainString());
        saveButton.setText(m == null ? "Add member" : "Save changes");
        cards.show(content, "form");
    }

    private void showList() {
        try {
            members = dao.selectAll();
            model.setRowCount(0);
            for (Member m : members) {
                model.addRow(new Object[]{m.id, m.fullName, m.age, m.type, m.fee});
            }
            cards.show(content, "list");
        } catch (SQLException ex) {
            showError("Could not load members: " + ex.getMessage());
        }
    }

    private void save() {
        String name = nameField.getText().trim();
        if (name.isEmpty() || name.length() > 100) {
            showError("Enter a name (up to 100 characters).");
            return;
        }
        int age;
        BigDecimal fee;
        try {
            age = Integer.parseInt(ageField.getText().trim());
            fee = new BigDecimal(feeField.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Age must be a whole number and fee a number, e.g. 35.50");
            return;
        }
        if (age < 14 || age > 100 || fee.signum() < 0 || fee.compareTo(new BigDecimal("999999")) > 0) {
            showError("Age must be 14 to 100 and fee 0 to 999999.");
            return;
        }

        Member m = new Member(editingId, name, age, (String) typeBox.getSelectedItem(), fee);
        try {
            if (editingId == 0) {
                dao.insert(m);
            } else {
                dao.update(m);
            }
            showList();
        } catch (SQLException ex) {
            showError("Could not save: " + ex.getMessage());
        }
    }

    private void deleteSelected() {
        Member m = selected();
        if (m == null) return;
        int answer = JOptionPane.showConfirmDialog(this, "Delete " + m.fullName + "?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            dao.delete(m.id);
            showList();
        } catch (SQLException ex) {
            showError("Could not delete: " + ex.getMessage());
        }
    }

    private Member selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError("Select a row in the table first.");
            return null;
        }
        return members.get(row);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainApp().setVisible(true));
    }
}
