import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.sql.SQLException;
import java.util.List;

public class ViewBooksForm extends JFrame {
    private JTable booksTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JButton searchButton, refreshButton;
    private JLabel imageDisplayLabel;
    private BookDAO bookDAO;

    public ViewBooksForm() {
        bookDAO = new BookDAO();
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadBooks();
        setIconImage(new ImageIcon("images/app_icon.png").getImage());
        setTitle("View Books");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    private void initializeComponents() {

        String[] columnNames = {"ID", "Title", "Author", "Genre", "ISBN", "Quantity", "Price"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        booksTable = new JTable(tableModel);
        booksTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);


        searchField = new JTextField(20);
        searchButton = new JButton("Search");
        refreshButton = new JButton("Refresh");


        imageDisplayLabel = new JLabel("Select a book to view image");
        imageDisplayLabel.setPreferredSize(new Dimension(200, 250));
        imageDisplayLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        imageDisplayLabel.setHorizontalAlignment(SwingConstants.CENTER);
    }

    private void setupLayout() {
        setLayout(new BorderLayout());


        JPanel searchPanel = new JPanel(new FlowLayout());
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(new JScrollPane(booksTable), BorderLayout.CENTER);

        JPanel imagePanel = new JPanel(new BorderLayout());
        imagePanel.setBorder(BorderFactory.createTitledBorder("Book Image"));
        imagePanel.add(imageDisplayLabel, BorderLayout.CENTER);


        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, mainPanel, imagePanel);
        splitPane.setResizeWeight(0.7);

        add(searchPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
    }

    private void setupEventHandlers() {
        searchButton.addActionListener(e -> searchBooks());
        refreshButton.addActionListener(e -> loadBooks());


        booksTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = booksTable.getSelectedRow();
                if (selectedRow != -1) {
                    displayBookImage(selectedRow);
                }
            }
        });


        searchField.addActionListener(e -> searchBooks());
    }

    private void loadBooks() {
        try {
            List<Book> books = bookDAO.getAllBooks();
            updateTable(books);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading books: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchBooks() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadBooks();
            return;
        }

        try {
            List<Book> books = bookDAO.searchBooks(keyword);
            updateTable(books);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error searching books: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTable(List<Book> books) {

        tableModel.setRowCount(0);


        for (Book book : books) {
            Object[] rowData = {
                    book.getBookId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getGenre(),
                    book.getIsbn(),
                    book.getQuantity(),
                    String.format("₹%.2f", book.getPrice())
            };
            tableModel.addRow(rowData);
        }
    }

    private void displayBookImage(int selectedRow) {
        try {
            int bookId = (Integer) tableModel.getValueAt(selectedRow, 0);
            List<Book> books = bookDAO.getAllBooks();

            Book selectedBook = books.stream()
                    .filter(book -> book.getBookId() == bookId)
                    .findFirst()
                    .orElse(null);

            if (selectedBook != null && selectedBook.getImagePath() != null) {
                File imageFile = new File(selectedBook.getImagePath());
                if (imageFile.exists()) {
                    ImageIcon imageIcon = new ImageIcon(selectedBook.getImagePath());
                    Image image = imageIcon.getImage().getScaledInstance(180, 230, Image.SCALE_SMOOTH);
                    imageDisplayLabel.setIcon(new ImageIcon(image));
                    imageDisplayLabel.setText("");
                } else {
                    imageDisplayLabel.setIcon(null);
                    imageDisplayLabel.setText("Image not found");
                }
            } else {
                imageDisplayLabel.setIcon(null);
                imageDisplayLabel.setText("No image available");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading book image: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
