import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LibraryManagementSystem extends JFrame {

    public LibraryManagementSystem() {
        initializeComponents();
        setIconImage(new ImageIcon("images/app_icon.png").getImage());
        setTitle("Library Management System");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private void initializeComponents() {

        BackgroundPanel bgPanel = new BackgroundPanel("images/download.jpeg");
        bgPanel.setLayout(new BorderLayout());


        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        JLabel titleLabel = new JLabel("Library Management System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 36));
        titleLabel.setForeground(Color.ORANGE);
        titlePanel.add(titleLabel);


        JPanel buttonPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        JButton addBookBtn = createStyledButton("Add New Book");
        JButton viewBooksBtn = createStyledButton("View All Books");
        JButton addMemberBtn = createStyledButton("Add New Member");
        JButton viewMembersBtn = createStyledButton("View All Members");
        JButton issueBookBtn = createStyledButton("Issue Book");
        JButton returnBookBtn = createStyledButton("Return Book");

        buttonPanel.add(addBookBtn);
        buttonPanel.add(viewBooksBtn);
        buttonPanel.add(addMemberBtn);
        buttonPanel.add(viewMembersBtn);
        buttonPanel.add(issueBookBtn);
        buttonPanel.add(returnBookBtn);


        addBookBtn.addActionListener(e -> new AddBookForm().setVisible(true));
        viewBooksBtn.addActionListener(e -> new ViewBooksForm().setVisible(true));
        addMemberBtn.addActionListener(e -> new AddMemberForm().setVisible(true));
        viewMembersBtn.addActionListener(e -> new ViewMembersForm().setVisible(true));
        issueBookBtn.addActionListener(e -> new IssueBookForm().setVisible(true));
        returnBookBtn.addActionListener(e -> new ReturnBookForm().setVisible(true));

        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        statusPanel.setOpaque(false);



        JLabel statusLabel = new JLabel("Soumen@2025");
        statusLabel.setForeground(Color.WHITE);

        statusPanel.add(statusLabel);


        bgPanel.add(titlePanel, BorderLayout.NORTH);
        bgPanel.add(buttonPanel, BorderLayout.CENTER);
        bgPanel.add(statusPanel, BorderLayout.SOUTH);

        setContentPane(bgPanel);
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        button.setPreferredSize(new Dimension(200, 50));
        button.setBackground(new Color(70, 130, 180));
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        return button;
    }

    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new LibraryManagementSystem().setVisible(true);
        });
    }
}
