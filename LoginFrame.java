package quizapp.ui;

import quizapp.model.Admin;
import quizapp.model.Instructor;
import quizapp.model.User;
import quizapp.service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Sign-in and student registration screen. */
public class LoginFrame extends JFrame {
    private final AuthService auth = AuthService.get();
    private final CardLayout cards = new CardLayout();
    private final JPanel formArea = new JPanel(cards);

    // login
    private final JTextField loginUser = Theme.textField(18);
    private final JPasswordField loginPass = Theme.passwordField(18);
    private final JLabel loginError = new JLabel(" ");
    private final JButton loginButton = Theme.button("Sign in", Theme.Kind.PRIMARY);

    // register
    private final JTextField regName = Theme.textField(18);
    private final JTextField regCode = Theme.textField(18);
    private final JTextField regUser = Theme.textField(18);
    private final JPasswordField regPass = Theme.passwordField(18);
    private final JLabel regError = new JLabel(" ");

    public LoginFrame() {
        super("QuizMaster  -  Sign in");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(980, 640);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(buildBrandPanel());
        root.add(buildFormPanel());
        setContentPane(root);
        getRootPane().setDefaultButton(loginButton);
    }

    // ------------------------------------------------------------ left side
    private JComponent buildBrandPanel() {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(0x312E81), getWidth(), getHeight(), new Color(0x7C3AED)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 18));
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.fillOval(-120, getHeight() - 260, 380, 380);
                g2.fillOval(getWidth() - 200, -140, 360, 360);
                g2.dispose();
            }
        };
        p.setLayout(new GridBagLayout());
        p.setBorder(new EmptyBorder(40, 50, 40, 50));

        JPanel box = Theme.vbox();
        JLabel name = new JLabel("QuizMaster");
        name.setFont(Theme.font(Font.BOLD, 40));
        name.setForeground(Color.WHITE);
        box.add(Theme.left(name));
        JLabel tag = new JLabel("<html>Create, take and grade quizzes<br>in one simple place.</html>");
        tag.setFont(Theme.font(Font.PLAIN, 17));
        tag.setForeground(new Color(0xE0E7FF));
        box.add(Box.createVerticalStrut(10));
        box.add(Theme.left(tag));
        box.add(Box.createVerticalStrut(34));
        box.add(Theme.left(feature("Multiple choice, true / false and short answer questions")));
        box.add(Box.createVerticalStrut(12));
        box.add(Theme.left(feature("Timed quizzes with instant scoring")));
        box.add(Box.createVerticalStrut(12));
        box.add(Theme.left(feature("Answer review and CSV export for instructors")));
        p.add(box);
        return p;
    }

    private JComponent feature(String text) {
        return Theme.wrap("\u2713   " + text, 340, Theme.font(Font.PLAIN, 14), Color.WHITE);
    }

    // ------------------------------------------------------------ right side
    private JComponent buildFormPanel() {
        formArea.setBackground(Color.WHITE);
        formArea.add(buildLoginCard(), "login");
        formArea.add(buildRegisterCard(), "register");
        return formArea;
    }

    private JComponent buildLoginCard() {
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setBackground(Color.WHITE);
        JPanel box = Theme.vbox();
        box.add(Box.createRigidArea(new Dimension(340, 0)));

        box.add(Theme.left(Theme.title("Welcome back")));
        box.add(Theme.left(Theme.muted("Sign in to continue")));
        box.add(Theme.left(Theme.fieldLabel("Username")));
        box.add(Theme.left(loginUser));
        box.add(Theme.left(Theme.fieldLabel("Password")));
        box.add(Theme.left(loginPass));

        JCheckBox show = new JCheckBox("Show password");
        show.setOpaque(false);
        show.setFont(Theme.font(Font.PLAIN, 12));
        show.addActionListener(e -> loginPass.setEchoChar(show.isSelected() ? (char) 0 : '\u2022'));
        box.add(Box.createVerticalStrut(6));
        box.add(Theme.left(show));

        loginError.setForeground(Theme.DANGER);
        loginError.setFont(Theme.font(Font.PLAIN, 12));
        box.add(Box.createVerticalStrut(6));
        box.add(Theme.left(loginError));
        loginButton.addActionListener(e -> doLogin());
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        box.add(Theme.left(loginButton));

        JButton toRegister = Theme.button("New student? Create an account", Theme.Kind.GHOST);
        toRegister.addActionListener(e -> cards.show(formArea, "register"));
        box.add(Box.createVerticalStrut(8));
        box.add(Theme.left(toRegister));

        box.add(Box.createVerticalStrut(18));
        box.add(Theme.left(Theme.muted("Demo accounts (click to fill):")));
        box.add(Box.createVerticalStrut(6));
        JPanel demos = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        demos.setOpaque(false);
        demos.add(demoButton("Admin", "admin", "admin123"));
        demos.add(demoButton("Instructor", "instructor", "teach123"));
        demos.add(demoButton("Student", "student", "stud123"));
        box.add(Theme.left(demos));

        wrap.add(box);
        return wrap;
    }

    private JButton demoButton(String label, String user, String pass) {
        JButton b = Theme.button(label, Theme.Kind.SECONDARY);
        b.setFont(Theme.font(Font.BOLD, 12));
        b.addActionListener(e -> {
            loginUser.setText(user);
            loginPass.setText(pass);
            loginError.setText(" ");
        });
        return b;
    }

    private JComponent buildRegisterCard() {
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setBackground(Color.WHITE);
        JPanel box = Theme.vbox();
        box.add(Box.createRigidArea(new Dimension(340, 0)));

        box.add(Theme.left(Theme.title("Create account")));
        box.add(Theme.left(Theme.muted("Student registration")));
        box.add(Theme.left(Theme.fieldLabel("Full name")));
        box.add(Theme.left(regName));
        box.add(Theme.left(Theme.fieldLabel("Student code")));
        box.add(Theme.left(regCode));
        box.add(Theme.left(Theme.fieldLabel("Username")));
        box.add(Theme.left(regUser));
        box.add(Theme.left(Theme.fieldLabel("Password (min 4 characters)")));
        box.add(Theme.left(regPass));

        regError.setForeground(Theme.DANGER);
        regError.setFont(Theme.font(Font.PLAIN, 12));
        box.add(Box.createVerticalStrut(10));
        box.add(Theme.left(regError));
        JButton create = Theme.button("Create account", Theme.Kind.PRIMARY);
        create.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        create.addActionListener(e -> doRegister());
        box.add(Theme.left(create));
        JButton back = Theme.button("Back to sign in", Theme.Kind.GHOST);
        back.addActionListener(e -> cards.show(formArea, "login"));
        box.add(Box.createVerticalStrut(8));
        box.add(Theme.left(back));

        wrap.add(box);
        return wrap;
    }

    // ------------------------------------------------------------ actions
    private void doLogin() {
        try {
            User user = auth.login(loginUser.getText(), new String(loginPass.getPassword()));
            dispose();
            openDashboardFor(user);
        } catch (IllegalArgumentException ex) {
            loginError.setText(ex.getMessage());
        }
    }

    private void doRegister() {
        try {
            auth.registerStudent(regName.getText(), regCode.getText(), regUser.getText(),
                    new String(regPass.getPassword()));
            loginUser.setText(regUser.getText().trim());
            loginPass.setText("");
            loginError.setText(" ");
            regName.setText("");
            regCode.setText("");
            regUser.setText("");
            regPass.setText("");
            regError.setText(" ");
            cards.show(formArea, "login");
            Theme.info(this, "Account created. You can sign in now.");
        } catch (IllegalArgumentException ex) {
            regError.setText(ex.getMessage());
        }
    }

    /** Picks the right dashboard for the logged-in user. */
    public static void openDashboardFor(User user) {
        BaseDashboard dashboard;
        if (user instanceof Admin) {
            dashboard = new AdminDashboard(user);
        } else if (user instanceof Instructor) {
            dashboard = new InstructorDashboard((Instructor) user);
        } else {
            dashboard = new StudentDashboard(user);
        }
        dashboard.open();
    }
}
