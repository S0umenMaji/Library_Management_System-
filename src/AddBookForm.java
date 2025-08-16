import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;

public class AddBookForm extends JFrame {
    private JTextField titleField, authorField, genreField, isbnField, quantityField, priceField;
    private JLabel imageLabel;
    private JButton selectImageButton, addButton, clearButton;
    private String selectedImagePath;
    private BookDAO bookDAO;

    public AddBookForm() {
        bookDAO = new BookDAO();
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setIconImage(new ImageIcon("images/app_icon.png").getImage());
        setTitle("Add New Book");
        setSize(600, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    private void initializeComponents() {
        titleField = new JTextField(20);
        authorField = new JTextField(20);
        genreField = new JTextField(20);
        isbnField = new JTextField(20);
        quantityField = new JTextField(10);
        priceField = new JTextField(10);

        imageLabel = new JLabel("No image selected");
        imageLabel.setPreferredSize(new Dimension(150, 200));
        imageLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);

        selectImageButton = new JButton("Select Book Image");
        addButton = new JButton("Add Book");
        clearButton = new JButton("Clear");
    }

    private void setupLayout() {
        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);


        gbc.gridx = 0; gbc.gridy = 0;
        mainPanel.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(titleField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        mainPanel.add(new JLabel("Author:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(authorField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        mainPanel.add(new JLabel("Genre:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(genreField, gbc);


        gbc.gridx = 0; gbc.gridy = 3;
        mainPanel.add(new JLabel("ISBN:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(isbnField, gbc);


        gbc.gridx = 0; gbc.gridy = 4;
        mainPanel.add(new JLabel("Quantity:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(quantityField, gbc);


        gbc.gridx = 0; gbc.gridy = 5;
        mainPanel.add(new JLabel("Price:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(priceField, gbc);


        gbc.gridx = 0; gbc.gridy = 6;
        mainPanel.add(new JLabel("Book Image:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(imageLabel, gbc);

        gbc.gridx = 1; gbc.gridy = 7;
        mainPanel.add(selectImageButton, gbc);


        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(clearButton);

        add(mainPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void setupEventHandlers() {
        selectImageButton.addActionListener(e -> selectImage());

        addButton.addActionListener(e -> {
            try {
                addBook();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error adding book: " + ex.getMessage(),
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        clearButton.addActionListener(e -> clearForm());
    }

    private void selectImage() {
        JFileChooser fileChooser = new JFileChooser();
        FileNameExtensionFilter filter = new FileNameExtensionFilter(
                "Image files", "jpg", "jpeg", "png", "gif");
        fileChooser.setFileFilter(filter);

        int returnValue = fileChooser.showOpenDialog(this);
        if (returnValue == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            selectedImagePath = selectedFile.getAbsolutePath();

            // Display image preview
            ImageIcon imageIcon = new ImageIcon(selectedImagePath);
            Image image = imageIcon.getImage().getScaledInstance(150, 200, Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(image));
            imageLabel.setText("");
        }
    }

    private void addBook() throws SQLException {

        if (titleField.getText().trim().isEmpty() ||
                authorField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Title and Author are required fields!",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {

            String imagePath = null;
            if (selectedImagePath != null) {
                imagePath = copyImageToResourceFolder(selectedImagePath);
            }

            Book book = new Book(
                    titleField.getText().trim(),
                    authorField.getText().trim(),
                    genreField.getText().trim(),
                    isbnField.getText().trim(),
                    Integer.parseInt(quantityField.getText().trim()),
                    Double.parseDouble(priceField.getText().trim()),
                    imagePath
            );

            bookDAO.addBook(book);

            JOptionPane.showMessageDialog(this,
                    "Book added successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            clearForm();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter valid numbers for quantity and price!",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private String copyImageToResourceFolder(String sourcePath) {
        try {

            Path imageDir = Paths.get("images");
            if (!Files.exists(imageDir)) {
                Files.createDirectories(imageDir);
            }


            String fileName = System.currentTimeMillis() + "_" +
                    Paths.get(sourcePath).getFileName().toString();
            Path destPath = imageDir.resolve(fileName);


            Files.copy(Paths.get(sourcePath), destPath, StandardCopyOption.REPLACE_EXISTING);

            return destPath.toString();
        } catch (IOException e) {
            e.printStackTrace();
            return sourcePath;
        }
    }

    private void clearForm() {
        titleField.setText("");
        authorField.setText("");
        genreField.setText("");
        isbnField.setText("");
        quantityField.setText("");
        priceField.setText("");
        imageLabel.setIcon(null);
        imageLabel.setText("No image selected");
        selectedImagePath = null;
    }
}
