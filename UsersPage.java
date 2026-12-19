package quizapp.ui;

import quizapp.model.User;
import quizapp.service.AuthService;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Admin screen: list, add and delete users. */
public class UsersPage extends Page {
    private final User admin;
    private final AuthService auth = AuthService.get();
    private final UserModel model = new UserModel();
    private final JTable table = new JTable(model);

    public UsersPage(User admin) {
        this.admin = admin;
        JButton add = Theme.button("+ Add user", Theme.Kind.PRIMARY);
        add.addActionListener(e -> addUser());
        add(header("Users", "Create accounts for instructors and students.", add), BorderLayout.NORTH);

        Theme.styleTable(table);
        Theme.Card card = new Theme.Card(new BorderLayout(0, 12));
        card.add(Theme.scroll(table), BorderLayout.CENTER);
        JButton delete = Theme.button("Delete selected", Theme.Kind.DANGER);
        delete.addActionListener(e -> deleteSelected());
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bar.setOpaque(false);
        bar.add(delete);
        card.add(bar, BorderLayout.SOUTH);
        add(card, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        model.setUsers(auth.getAllUsers());
    }

    private void addUser() {
        JComboBox<String> role = new JComboBox<>(new String[]{"Student", "Instructor", "Admin"});
        JTextField name = Theme.textField(20);
        JTextField username = Theme.textField(20);
        JPasswordField pass = Theme.passwordField(20);
        JTextField extra = Theme.textField(20);
        JLabel extraLabel = Theme.fieldLabel("Student code");
        role.addActionListener(e -> {
            String r = (String) role.getSelectedItem();
            extra.setEnabled(!"Admin".equals(r));
            extraLabel.setText("Instructor".equals(r) ? "Department" : "Student code");
        });

        JPanel form = Theme.vbox();
        form.setPreferredSize(new Dimension(320, 330));
        form.add(Theme.left(Theme.fieldLabel("Role")));
        form.add(Theme.left(role));
        form.add(Theme.left(Theme.fieldLabel("Full name")));
        form.add(Theme.left(name));
        form.add(Theme.left(Theme.fieldLabel("Username")));
        form.add(Theme.left(username));
        form.add(Theme.left(Theme.fieldLabel("Password")));
        form.add(Theme.left(pass));
        form.add(Theme.left(extraLabel));
        form.add(Theme.left(extra));

        while (JOptionPane.showConfirmDialog(this, form, "Add user", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                auth.addUser((String) role.getSelectedItem(), name.getText(), username.getText(),
                        new String(pass.getPassword()), extra.getText());
                refresh();
                return;
            } catch (IllegalArgumentException ex) {
                Theme.error(this, ex.getMessage());
            }
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Theme.info(this, "Select a user first.");
            return;
        }
        User target = model.get(row);
        if (target.getId() == admin.getId()) {
            Theme.error(this, "You cannot delete your own account.");
            return;
        }
        if (Theme.confirm(this, "Delete " + target.getFullName() + "?\nTheir quizzes and results will be deleted too.")) {
            auth.deleteUser(target, admin);
            refresh();
        }
    }

    private static class UserModel extends AbstractTableModel {
        private static final String[] COLUMNS = {"Name", "Username", "Role", "Details"};
        private List<User> users = new ArrayList<>();

        void setUsers(List<User> users) {
            this.users = users;
            fireTableDataChanged();
        }

        User get(int row) { return users.get(row); }

        @Override public int getRowCount() { return users.size(); }
        @Override public int getColumnCount() { return COLUMNS.length; }
        @Override public String getColumnName(int c) { return COLUMNS[c]; }

        @Override
        public Object getValueAt(int row, int col) {
            User u = users.get(row);
            switch (col) {
                case 0: return u.getFullName();
                case 1: return u.getUsername();
                case 2: return u.getRole();
                default: return u.getDetails();
            }
        }
    }
}
