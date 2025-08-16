import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.print.*;
import java.sql.*;
import java.text.SimpleDateFormat;

public class IssueBookForm extends JFrame implements Printable {
    private JTextField bookIdField;
    private JTextField memberIdField;
    private JTextField issueDateField;
    private JTextField returnDateField;
    private JButton issueButton;
    private String printText;

    private IssueDAO issueDAO;

    public IssueBookForm() {
        issueDAO = new IssueDAO();
        setIconImage(new ImageIcon("images/app_icon.png").getImage());
        setTitle("Issue Book");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initializeUI();
    }

    private void initializeUI() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));

        panel.add(new JLabel("Book ID:"));
        bookIdField = new JTextField();
        panel.add(bookIdField);

        panel.add(new JLabel("Member ID:"));
        memberIdField = new JTextField();
        panel.add(memberIdField);

        panel.add(new JLabel("Issue Date (yyyy-MM-dd):"));
        issueDateField = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        panel.add(issueDateField);

        panel.add(new JLabel("Return Date (yyyy-MM-dd):"));
        returnDateField = new JTextField();
        panel.add(returnDateField);

        issueButton = new JButton("Issue Book");
        panel.add(issueButton);

        add(panel);

        issueButton.addActionListener(e -> issueBookAndShowDetails());
    }

    private void issueBookAndShowDetails() {
        try {
            int bookId = Integer.parseInt(bookIdField.getText().trim());
            int memberId = Integer.parseInt(memberIdField.getText().trim());
            Date issueDate = Date.valueOf(issueDateField.getText().trim());
            Date returnDate = Date.valueOf(returnDateField.getText().trim());

            int issueId = issueDAO.issueBook(bookId, memberId, issueDate, returnDate);

            String bookTitle = fetchBookTitle(bookId);
            String memberName = fetchMemberName(memberId);

            printText = "Library Management System\n\n" +
                    "Book Issue Details\n" +
                    "-------------------\n" +
                    "Issue ID: " + issueId + "\n" +
                    "Book ID: " + bookId + "\n" +
                    "Book Title: " + bookTitle + "\n" +
                    "Member ID: " + memberId + "\n" +
                    "Member Name: " + memberName + "\n" +
                    "Issue Date: " + issueDate.toString() + "\n" +
                    "Return Date: " + returnDate.toString() + "\n";

            JTextArea textArea = new JTextArea(printText);
            textArea.setEditable(false);
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(400, 250));

            int option = JOptionPane.showOptionDialog(this, scrollPane,
                    "Issue Successful - Details",
                    JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE,
                    null, new String[]{"Print", "Close"}, "Close");

            if (option == JOptionPane.YES_OPTION) {
                printDetails();
            }

            clearForm();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Book ID and Member ID should be valid numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Please enter dates in yyyy-MM-dd format.", "Date Format Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Unexpected error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String fetchBookTitle(int bookId) throws SQLException {
        String title = "";
        String sql = "SELECT title FROM books WHERE book_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, bookId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                title = rs.getString("title");
            }
        }
        return title;
    }

    private String fetchMemberName(int memberId) throws SQLException {
        String name = "";
        String sql = "SELECT name FROM members WHERE member_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, memberId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                name = rs.getString("name");
            }
        }
        return name;
    }

    private void clearForm() {
        bookIdField.setText("");
        memberIdField.setText("");
        issueDateField.setText(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        returnDateField.setText("");
    }

    // Printing implementation
    private void printDetails() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable(this);

        boolean doPrint = job.printDialog();
        if (doPrint) {
            try {
                job.print();
            } catch (PrinterException e) {
                JOptionPane.showMessageDialog(this, "Print failed: " + e.getMessage(), "Print Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    @Override
    public int print(Graphics g, PageFormat pf, int pageIndex) throws PrinterException {
        if (pageIndex > 0) {
            return NO_SUCH_PAGE;
        }
        Graphics2D g2d = (Graphics2D) g;
        g2d.translate(pf.getImageableX(), pf.getImageableY());
        for (String line : printText.split("\n")) {
            g.drawString(line, 100, 100 + 15 * java.util.Arrays.asList(printText.split("\n")).indexOf(line));
        }
        return PAGE_EXISTS;
    }
}
