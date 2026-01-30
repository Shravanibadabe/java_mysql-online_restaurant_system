import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
public class OnlineRestaurantGUI {
    private DatabaseUtility dbUtility;
    private Map<String, Double> menu = new LinkedHashMap<>(); // Preserve insertion order
    private Map<String, Integer> currentOrderItems = new LinkedHashMap<>();
    private double totalAmount = 0.0;
    // CardLayout to switch between different panels
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel();

    public OnlineRestaurantGUI() {
        try {
            dbUtility = new DatabaseUtility();
            menu = dbUtility.getMenuItems();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Failed to connect to the database.\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        JFrame frame = new JFrame("Online Restaurant Management");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 700);
        frame.setLocationRelativeTo(null); // Center the frame on the screen
        mainPanel.setLayout(cardLayout);
        mainPanel.add(createWelcomePanel(), "Welcome");
        mainPanel.add(createMenuCardPanel(), "MenuCard");
        mainPanel.add(createOrderPanel(), "Order");
        frame.add(mainPanel);
        frame.setVisible(true);
    }
    private JPanel createWelcomePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBackground(new Color(50, 150, 50)); // Forest Green background
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel titleLabel = new JLabel("Welcome to Delicious Bites!");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 36));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridwidth = 1;
        panel.add(titleLabel, gbc);
        gbc.gridy++;
        JButton menuCardButton = new JButton("View Menu");
        styleButton(menuCardButton);
        panel.add(menuCardButton, gbc);
        gbc.gridy++;
        JButton placeOrderButton = new JButton("Place Order");
        styleButton(placeOrderButton);
        panel.add(placeOrderButton, gbc);
        menuCardButton.addActionListener(e -> cardLayout.show(mainPanel, "MenuCard"));
        placeOrderButton.addActionListener(e -> cardLayout.show(mainPanel, "Order"));
        return panel;
    }
    private JPanel createMenuCardPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(new Color(72, 61, 139)); // Dark Slate Blue background
        JLabel menuLabel = new JLabel("Our Menu", SwingConstants.CENTER);
        menuLabel.setFont(new Font("Serif", Font.BOLD, 36));
        menuLabel.setForeground(Color.WHITE);
        panel.add(menuLabel, BorderLayout.NORTH);
        // Create a table to display menu items
        String[] columnNames = {"Item", "Price (₹)"};
        Object[][] data = new Object[menu.size()][2];
        int index = 0;
        for (Map.Entry<String, Double> entry : menu.entrySet()) {
            data[index][0] = entry.getKey();
            data[index][1] = String.format("%.2f", entry.getValue());
            index++;
        }
        JTable menuTable = new JTable(data, columnNames);
        menuTable.setFont(new Font("Arial", Font.PLAIN, 18));
        menuTable.setRowHeight(30);
        menuTable.setEnabled(false);
        menuTable.setForeground(Color.BLACK);
        menuTable.setBackground(new Color(255, 255, 255)); // White background
        menuTable.setFillsViewportHeight(true);
        menuTable.getTableHeader().setForeground(Color.BLACK);
        menuTable.getTableHeader().setBackground(new Color(200, 200, 200));
        menuTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 18));
        JScrollPane scrollPane = new JScrollPane(menuTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scrollPane, BorderLayout.CENTER);
        JButton backButton = new JButton("Back");
        styleButton(backButton);
        backButton.setPreferredSize(new Dimension(150, 60));
        panel.add(backButton, BorderLayout.SOUTH);
        backButton.addActionListener(e -> cardLayout.show(mainPanel, "Welcome"));
        return panel;
    }
    // Creates the Order Panel for selecting menu items and entering customer details
    private JPanel createOrderPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(new Color(70, 130, 180)); // Steel Blue background
        JLabel orderLabel = new JLabel("Place Your Order", SwingConstants.CENTER);// Order Label
        orderLabel.setFont(new Font("Serif", Font.BOLD, 36));
        orderLabel.setForeground(Color.WHITE);
        panel.add(orderLabel, BorderLayout.NORTH);
        JPanel customerDetailsPanel = new JPanel(new GridBagLayout());
        customerDetailsPanel.setBackground(new Color(70, 130, 180)); // Match parent background
        customerDetailsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        customerDetailsPanel.add(nameLabel, gbc);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        JTextField nameField = new JTextField(20);
        nameField.setBackground(Color.WHITE);
        nameField.setForeground(Color.BLACK);
        customerDetailsPanel.add(nameField, gbc);
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel phoneLabel = new JLabel("Phone:");
        phoneLabel.setForeground(Color.WHITE);
        phoneLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        customerDetailsPanel.add(phoneLabel, gbc);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        JTextField phoneField = new JTextField(20);
        phoneField.setBackground(Color.WHITE);
        phoneField.setForeground(Color.BLACK);
        customerDetailsPanel.add(phoneField, gbc);
        panel.add(customerDetailsPanel, BorderLayout.NORTH);
        // Menu List
        DefaultListModel<String> menuListModel = new DefaultListModel<>();
        for (Map.Entry<String, Double> entry : menu.entrySet()) {
            menuListModel.addElement(entry.getKey() + " - ₹" + String.format("%.2f", entry.getValue()));
        }
        JList<String> menuList = new JList<>(menuListModel);
        menuList.setFont(new Font("Monospaced", Font.PLAIN, 18));
        menuList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        menuList.setForeground(Color.BLACK);
        menuList.setBackground(Color.WHITE);
        menuList.setFixedCellHeight(30);
        JScrollPane menuScrollPane = new JScrollPane(menuList);
        menuScrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.WHITE, 2),
                "Select Items",
                SwingConstants.CENTER,
                SwingConstants.TOP,
                new Font("Arial", Font.BOLD, 18),
                Color.WHITE));
        menuScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        panel.add(menuScrollPane, BorderLayout.CENTER);
        // Buttons Panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(70, 130, 180)); // Match parent background
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        // Add to Order and Quantity Spinner in the same row
        JPanel addItemPanel = new JPanel();
        addItemPanel.setBackground(new Color(70, 130, 180)); // Match parent background
        addItemPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));
        // Quantity Spinner
        JLabel quantityLabel = new JLabel("Quantity:");
        quantityLabel.setForeground(Color.WHITE);
        quantityLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        addItemPanel.add(quantityLabel);
        JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        Dimension spinnerSize = new Dimension(80, 40);
        quantitySpinner.setPreferredSize(spinnerSize);
        quantitySpinner.setFont(new Font("Arial", Font.PLAIN, 18));
        addItemPanel.add(quantitySpinner);
        JButton addButton = new JButton("Add to Order");
        styleButton(addButton);
        addButton.setPreferredSize(new Dimension(200, 60));
        addItemPanel.add(addButton);
        buttonPanel.add(addItemPanel);
        // Spacer
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        // Place Order Button
        JButton placeOrderButton = new JButton("Place Order");
        styleButton(placeOrderButton);
        placeOrderButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        placeOrderButton.setPreferredSize(new Dimension(220, 70));
        buttonPanel.add(placeOrderButton);
        // Back Button
        JButton backButton = new JButton("Back");
        styleButton(backButton);
        backButton.setPreferredSize(new Dimension(200, 60));
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        buttonPanel.add(backButton);  // Adding back button
        panel.add(buttonPanel, BorderLayout.SOUTH);
        // Back Button Action
        backButton.addActionListener(e -> cardLayout.show(mainPanel, "Welcome"));
        // Add Action Listeners
        addButton.addActionListener(e -> {
            String selectedItem = menuList.getSelectedValue();
            if (selectedItem != null) {
                String itemName = selectedItem.split(" - ₹")[0];
                int quantity = (int) quantitySpinner.getValue();
                double price = menu.get(itemName);
                currentOrderItems.put(itemName, currentOrderItems.getOrDefault(itemName, 0) + quantity);
                totalAmount += price * quantity;
                JOptionPane.showMessageDialog(panel, quantity + " x " + itemName + " added to order.",
                        "Item Added", JOptionPane.INFORMATION_MESSAGE);
                menuList.clearSelection();
                quantitySpinner.setValue(1);
            } else {
                JOptionPane.showMessageDialog(panel, "Please select an item from the menu.",
                        "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });
        placeOrderButton.addActionListener(e -> {
            String customerName = nameField.getText().trim();
            String customerPhone = phoneField.getText().trim();
            if (customerName.isEmpty() || customerPhone.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Please enter your name and phone number.",
                        "Incomplete Details", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (currentOrderItems.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Please add items to your order before placing it.",
                        "Empty Order", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                // Save the order in the database
                int orderId = dbUtility.saveOrder(customerName, customerPhone, totalAmount);

                // Save each order item
                for (Map.Entry<String, Integer> entry : currentOrderItems.entrySet()) {
                    String itemName = entry.getKey();
                    int quantity = entry.getValue();
                    double price = menu.get(itemName);
                    dbUtility.saveOrderItem(orderId, itemName, quantity, price * quantity);
                }

                JOptionPane.showMessageDialog(panel, "Your order has been placed successfully!",
                        "Order Successful", JOptionPane.INFORMATION_MESSAGE);

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(panel, "Failed to place the order.\n" + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            // Generate Bill
            StringBuilder billText = new StringBuilder();
            billText.append("Customer Name: ").append(customerName).append("\n");
            billText.append("Phone Number: ").append(customerPhone).append("\n\n");
            billText.append(String.format("%-30s %10s %15s\n", "Item", "Quantity", "Price (₹)"));
            billText.append("-------------------------------------------------------------\n");
            for (Map.Entry<String, Integer> entry : currentOrderItems.entrySet()) {
                String item = entry.getKey();
                int qty = entry.getValue();
                double price = menu.get(item) * qty;
                billText.append(String.format("%-30s %10d %15.2f\n", item, qty, price));
            }
            billText.append("-------------------------------------------------------------\n");
            billText.append(String.format("%-45s %15.2f\n", "Total Amount:", totalAmount));
            // Display Bill in a Dialog
            JTextArea billArea = new JTextArea(billText.toString());
            billArea.setFont(new Font("Monospaced", Font.PLAIN, 16));
            billArea.setEditable(false);
            billArea.setBackground(new Color(70, 130, 180)); // Match background
            billArea.setForeground(Color.WHITE);
            JScrollPane billScrollPane = new JScrollPane(billArea);
            billScrollPane.setOpaque(false);
            billScrollPane.getViewport().setOpaque(false);
            billScrollPane.setBorder(BorderFactory.createEmptyBorder());
            // Create a panel to hold the bill and add to dialog
            JPanel billPanel = new JPanel(new BorderLayout());
            billPanel.setBackground(new Color(70, 130, 180)); // Match background
            billPanel.add(billScrollPane, BorderLayout.CENTER);
            JOptionPane.showMessageDialog(panel, billPanel, "Your Bill",
                    JOptionPane.INFORMATION_MESSAGE);
            // Optionally, save the order to the database here
            // Reset Order
            currentOrderItems.clear();
            totalAmount = 0.0;
            nameField.setText("");
            phoneField.setText("");
        });
        return panel;
    }
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
        }
        SwingUtilities.invokeLater(OnlineRestaurantGUI::new);
    }
    // Database Utility Class
    class DatabaseUtility {
        private Connection connection;
        public DatabaseUtility() throws SQLException {
            // Database connection parameters
            String url = "jdbc:mysql://localhost:3306/restaurant_db";
            String user = "root";
            String password = "Shravani_@26";
            connection = DriverManager.getConnection(url, user, password);
        }
        public Map<String, Double> getMenuItems() throws SQLException {
            Map<String, Double> menuItems = new LinkedHashMap<>();
            String query = "SELECT item_name, price FROM menu"; // Change to your table name
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(query);
            while (resultSet.next()) {
                String itemName = resultSet.getString("item_name");
                double price = resultSet.getDouble("price");
                menuItems.put(itemName, price);
            }
            return menuItems;
        }
        public int saveOrder(String customerName, String phoneNumber, double totalAmount) throws SQLException {
            String query = "INSERT INTO orders (customer_name, phone_number, total_amount, order_time) VALUES (?, ?, ?, CURRENT_TIMESTAMP)";
            PreparedStatement preparedStatement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            preparedStatement.setString(1, customerName);
            preparedStatement.setString(2, phoneNumber);
            preparedStatement.setDouble(3, totalAmount);
            preparedStatement.executeUpdate();

            // Get the generated order ID
            ResultSet rs = preparedStatement.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1); // Return the newly inserted order ID
            } else {
                throw new SQLException("Failed to retrieve order ID.");
            }
        }
        public void saveOrderItem(int orderId, String itemName, int quantity, double price) throws SQLException {
            String query = "INSERT INTO order_items (order_id, item_name, quantity, price) VALUES (?, ?, ?, ?)";
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, orderId);
            preparedStatement.setString(2, itemName);
            preparedStatement.setInt(3, quantity);
            preparedStatement.setDouble(4, price);
            preparedStatement.executeUpdate();
        }
        public void close() throws SQLException {
            if (connection != null) {
                connection.close();
            }
        }
    }
    // Utility method to style buttons
    private void styleButton(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setPreferredSize(new Dimension(200, 60));
        button.setBackground(new Color(205, 90, 0)); // Dark Orange background
        button.setForeground(Color.BLUE); // White text
        button.setFocusPainted(false); // Remove focus border
        button.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(255, 140, 0)); // Dark on Orange hover
            }
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(205, 92, 0)); // Revert to Dark Orange
            }
        });
    }
}