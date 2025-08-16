import java.sql.*;

public class IssueDAO {

    public int issueBook(int bookId, int memberId, Date issueDate, Date expectedReturnDate) throws SQLException {
        String sqlInsert = "INSERT INTO issued_books (book_id, member_id, issue_date, return_date, status) VALUES (?, ?, ?, ?, 'ISSUED')";
        String sqlUpdateBookQty = "UPDATE books SET quantity = quantity - 1 WHERE book_id = ? AND quantity > 0";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement psInsert = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement psUpdate = conn.prepareStatement(sqlUpdateBookQty)) {


                psInsert.setInt(1, bookId);
                psInsert.setInt(2, memberId);
                psInsert.setDate(3, issueDate);
                psInsert.setDate(4, expectedReturnDate);
                psInsert.executeUpdate();


                ResultSet rs = psInsert.getGeneratedKeys();
                int newIssueId = -1;
                if (rs.next()) {
                    newIssueId = rs.getInt(1);
                }


                psUpdate.setInt(1, bookId);
                int rowsUpdated = psUpdate.executeUpdate();

                if (rowsUpdated == 0) {
                    conn.rollback();
                    throw new SQLException("Book not available or out of stock");
                }

                conn.commit();
                return newIssueId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
}
