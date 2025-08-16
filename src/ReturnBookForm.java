import javax.swing.*;
import java.awt.*;
import java.awt.print.*;
import java.sql.Date;
import java.sql.*;
import java.text.SimpleDateFormat;

public class ReturnBookForm extends JFrame implements Printable {
    private JTextField issueIdField;
    private JTextField actualReturnDateField;
    private JTextField fineAmountField;
    private JButton returnButton;
    private String printText;

    private ReturnDAO returnDAO;

    public ReturnBookForm() {
        returnDAO = new ReturnDAO();
        setIconImage(new ImageIcon("images/app_icon.png").getImage());
        setTitle("Return Book");
        setSize(400, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initializeUI();
    }

    private void initializeUI() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));

        panel.add(new JLabel("Issue ID:"));
        issueIdField = new JTextField();
        panel.add(issueIdField);

        panel.add(new JLabel("Actual Return Date (yyyy-MM-dd):"));
        actualReturnDateField = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        panel.add(actualReturnDateField);

        panel.add(new JLabel("Fine Amount:"));
        fineAmountField = new JTextField("0.0");
        panel.add(fineAmountField);

        returnButton = new JButton("Return Book");
        panel.add(returnButton);

        add(panel);

        returnButton.addActionListener(e -> returnBookAndShowDetails());
    }

    private void returnBookAndShowDetails() {
        try {
            int issueId = Integer.parseInt(issueIdField.getText().trim());
            Date actualReturnDate = Date.valueOf(actualReturnDateField.getText().trim());
            double fineAmount = Double.parseDouble(fineAmountField.getText().trim());


            returnDAO.returnBook(issueId, actualReturnDate, fineAmount);


            ReturnDetails details = fetchReturnDetails(issueId);

            printText = "Library Management System\n\n" +
                    "Book Return Receipt\n" +
                    "---------------------\n" +
                    "Issue ID: " + issueId + "\n" +
                    "Book ID: " + details.bookId + "\n" +
                    "Book Title: " + details.bookTitle + "\n" +
                    "Member ID: " + details.memberId + "\n" +
                    "Member Name: " + details.memberName + "\n" +
                    "Issue Date: " + details.issueDate + "\n" +
                    "Actual Return Date: " + actualReturnDate.toString() + "\n" +
                    "Fine Amount: ₹" + fineAmount + "\n";

            JTextArea textArea = new JTextArea(printText);
            textArea.setEditable(false);
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(400, 300));

            int option = JOptionPane.showOptionDialog(this, scrollPane,
                    "Return Successful - Receipt",
                    JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE,
                    null, new String[]{"Print", "Close"}, "Close");

            if (option == JOptionPane.YES_OPTION) {
                printReceipt();
            }

            clearForm();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numeric values.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Enter dates in yyyy-MM-dd format.", "Date Format Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Unexpected error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }


    private ReturnDetails fetchReturnDetails(int issueId) throws SQLException {
        ReturnDetails details = new ReturnDetails();
        String sql = "SELECT ib.book_id, ib.member_id, ib.issue_date, b.title, m.name " +
                "FROM issued_books ib " +
                "JOIN books b ON ib.book_id = b.book_id " +
                "JOIN members m ON ib.member_id = m.member_id " +
                "WHERE ib.issue_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, issueId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                details.bookId = rs.getInt("book_id");
                details.memberId = rs.getInt("member_id");
                details.issueDate = rs.getDate("issue_date").toString();
                details.bookTitle = rs.getString("title");
                details.memberName = rs.getString("name");
            }
        }
        return details;
    }

    private void clearForm() {
        issueIdField.setText("");
        actualReturnDateField.setText(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        fineAmountField.setText("0.0");
    }

    private void printReceipt() {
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


    private static class ReturnDetails {
        int bookId;
        int memberId;
        String bookTitle;
        String memberName;
        String issueDate;
    }
}
