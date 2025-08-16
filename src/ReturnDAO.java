import java.sql.*;

public class ReturnDAO {

    public void returnBook(int issueId, Date actualReturnDate, double fineAmount) throws SQLException {
        String updateIssuedBooks = "UPDATE issued_books SET status='RETURNED' WHERE issue_id = ?";
        String insertReturnedBooks = "INSERT INTO returned_books (issue_id, actual_return_date, fine_amount) VALUES (?, ?, ?)";
        String selectBookId = "SELECT book_id FROM issued_books WHERE issue_id = ?";
        String updateBooksQty = "UPDATE books SET quantity = quantity + 1 WHERE book_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psUpdateIssued = conn.prepareStatement(updateIssuedBooks);
                 PreparedStatement psInsertReturned = conn.prepareStatement(insertReturnedBooks);
                 PreparedStatement psSelectBookId = conn.prepareStatement(selectBookId);
                 PreparedStatement psUpdateBookQty = conn.prepareStatement(updateBooksQty)) {


                psUpdateIssued.setInt(1, issueId);
                psUpdateIssued.executeUpdate();


                psInsertReturned.setInt(1, issueId);
                psInsertReturned.setDate(2, actualReturnDate);
                psInsertReturned.setDouble(3, fineAmount);
                psInsertReturned.executeUpdate();

                psSelectBookId.setInt(1, issueId);
                ResultSet rs = psSelectBookId.executeQuery();
                if (rs.next()) {
                    int bookId = rs.getInt("book_id");
                    psUpdateBookQty.setInt(1, bookId);
                    psUpdateBookQty.executeUpdate();
                } else {
                    throw new SQLException("Issue ID not found.");
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
}
