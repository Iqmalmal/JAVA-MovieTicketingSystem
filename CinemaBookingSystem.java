// Import necessary Java libraries for creating GUI components and handling events
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * CINEMA BOOKING SYSTEM
 * 
 * This is a complete cinema ticket booking application with a graphical user interface.
 * The system allows users to:
 * 1. Browse available movies with posters, genres, and prices
 * 2. Select a showtime for their chosen movie
 * 3. Choose seats from a visual seat map
 * 4. Get a receipt confirmation after booking
 * 
 * The application uses a card-based layout that switches between different screens/views.
 */
public class CinemaBookingSystem extends JFrame {
    
    // ===== DATA STORAGE =====
    // These arrays store all the movie information that will be displayed to users
    
    // Array of movie titles available for booking
    private String[] movies = {"Avengers: Endgame", "The Lion King", "Joker", "Spider-Man", "Frozen 2", "Fast & Furious"};
    
    // Corresponding genres for each movie (matches movie array by index)
    private String[] genres = {"Action", "Animation", "Drama", "Action", "Animation", "Action"};
    
    // Ticket prices for each movie in Malaysian Ringgit (RM)
    private double[] prices = {15.0, 12.0, 13.0, 14.0, 12.0, 15.0};
    
    // Available showtimes that users can choose from
    private String[] showtimes = {"14:00", "17:00", "20:00"};
    
    // File paths to movie poster images (these would be stored in a resources folder)
    private String[] posterImages = {
        "/images/avengers_endgame.jpg",
        "/images/lion_king.jpg", 
        "/images/joker.jpg",
        "/images/spiderman.jpg",
        "/images/frozen2.jpg",
        "/images/fast_furious.jpg"
    };
    
    // ===== SEAT MANAGEMENT =====
    // 2D array representing the cinema seats: 8 rows × 10 seats per row
    // true = seat is booked/occupied, false = seat is available
    private boolean[][] seats = new boolean[8][10];
    
    // List to store seats that the current user has selected (like "A1", "B5", etc.)
    private List<String> selectedSeats = new ArrayList<>();
    
    // ===== USER'S CURRENT SELECTION =====
    // Variables to track what the user has chosen during their booking process
    
    // Index of the movie the user selected (-1 means no movie selected yet)
    private int selectedMovieIndex = -1;
    
    // The showtime the user chose (empty string means no showtime selected)
    private String selectedShowtime = "";
    
    // ===== USER INTERFACE COMPONENTS =====
    // These are the different screens/views that users will see
    
    // Screen 1: Shows all available movies in a grid layout
    private JPanel movieView;
    
    // Screen 2: Shows the seat map where users can select their seats
    private JPanel seatView;
    
    // Screen 3: Shows the booking confirmation receipt
    private JPanel receiptView;
    
    // CardLayout allows us to switch between different screens easily
    private CardLayout cardLayout;
    private JPanel mainPanel;
    
    // ===== INTERACTIVE COMPONENTS =====
    // 2D array of buttons representing each seat in the cinema
    // Users click these buttons to select/deselect seats
    private JButton[][] seatButtons = new JButton[8][10];
    
    // Text area where the receipt will be displayed
    private JTextArea receiptArea;

    /**
     * CONSTRUCTOR - This runs when the application starts
     * Sets up the main window and initializes all components
     */
    public CinemaBookingSystem() {
        // Set up the main application window
        setTitle("Cinema Booking System");                    // Window title
        setSize(900, 700);                                   // Window dimensions
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);      // Close app when window is closed
        setLocationRelativeTo(null);                         // Center the window on screen
        
        // Initialize the system
        initializeSeats();     // Set up which seats are already booked
        createViews();         // Create all the different screens
        showMovieView();       // Start by showing the movie selection screen
    }

    /**
     * SEAT INITIALIZATION
     * Pre-books some seats to demonstrate that some seats are unavailable
     * In a real system, this data would come from a database
     */
    private void initializeSeats() {
        // Mark some seats as already booked for demonstration
        seats[0][0] = true; // Seat A1 is booked
        seats[0][9] = true; // Seat A10 is booked
        seats[3][4] = true; // Seat D5 is booked
        seats[3][5] = true; // Seat D6 is booked
        seats[6][7] = true; // Seat G8 is booked
    }

    /**
     * MAIN UI SETUP
     * Creates the card layout system that allows switching between different screens
     */
    private void createViews() {
        // CardLayout is like a deck of cards - only one "card" is visible at a time
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        
        // Create all three screens of the application
        createMovieView();     // Screen for selecting movies
        createSeatView();      // Screen for selecting seats
        createReceiptView();   // Screen for showing booking confirmation
        
        // Add each screen to the card layout with a name identifier
        mainPanel.add(movieView, "MOVIES");
        mainPanel.add(seatView, "SEATS");
        mainPanel.add(receiptView, "RECEIPT");
        
        // Add the main panel to the window
        add(mainPanel);
    }

    /**
     * MOVIE SELECTION SCREEN
     * Creates the first screen where users can see and select from available movies
     */
    private void createMovieView() {
        // Use BorderLayout: North (top), Center (middle), South (bottom)
        movieView = new JPanel(new BorderLayout());
        
        // ===== TOP SECTION: Title =====
        JLabel titleLabel = new JLabel("Select a Movie", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));  // Large, bold font
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));  // Add spacing
        movieView.add(titleLabel, BorderLayout.NORTH);
        
        // ===== MIDDLE SECTION: Movie Grid =====
        // GridLayout arranges movies in a 2×3 grid (2 rows, 3 columns)
        JPanel gridPanel = new JPanel(new GridLayout(2, 3, 20, 20));  // 20px spacing between items
        gridPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));  // Margin around grid
        
        // Create a panel for each movie and add it to the grid
        for (int i = 0; i < movies.length; i++) {
            JPanel moviePanel = createMoviePanel(i);
            gridPanel.add(moviePanel);
        }
        
        movieView.add(gridPanel, BorderLayout.CENTER);
        
        // ===== BOTTOM SECTION: Instructions =====
        JLabel instructionLabel = new JLabel("Click on a movie poster to select", SwingConstants.CENTER);
        instructionLabel.setFont(new Font("Arial", Font.ITALIC, 14));  // Italic font for instructions
        instructionLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));
        movieView.add(instructionLabel, BorderLayout.SOUTH);
    }

    /**
     * INDIVIDUAL MOVIE PANEL CREATOR
     * Creates a clickable panel for each movie showing poster, title, genre, and price
     */
    private JPanel createMoviePanel(int movieIndex) {
        // Main container for this movie's information
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createRaisedBevelBorder());  // 3D raised border effect
        panel.setBackground(Color.WHITE);
        
        // ===== MOVIE POSTER SECTION =====
        JLabel posterLabel = new JLabel();
        posterLabel.setPreferredSize(new Dimension(200, 250));  // Fixed size for consistent layout
        posterLabel.setOpaque(true);                            // Allow background color to show
        posterLabel.setBackground(new Color(220, 220, 220));    // Light gray background
        posterLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
        posterLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Try to load the actual movie poster image
        try {
            // Look for image file in the application's resources
            java.net.URL imageURL = getClass().getResource(posterImages[movieIndex]);
            if (imageURL != null) {
                // Image found - load and scale it to fit
                ImageIcon originalIcon = new ImageIcon(imageURL);
                
                // Resize image to fit the poster area nicely
                Image img = originalIcon.getImage();
                Image scaledImg = img.getScaledInstance(190, 240, Image.SCALE_SMOOTH);
                ImageIcon scaledIcon = new ImageIcon(scaledImg);
                
                posterLabel.setIcon(scaledIcon);
                posterLabel.setText(""); // Remove placeholder text when image loads
            } else {
                // Image file not found - throw exception to use fallback
                throw new Exception("Image not found");
            }
        } catch (Exception e) {
            // If image loading fails, show placeholder text instead
            posterLabel.setText("MOVIE POSTER");
            posterLabel.setFont(new Font("Arial", Font.BOLD, 16));
            System.out.println("Could not load image: " + posterImages[movieIndex]);
        }
        
        // ===== MOVIE DETAILS SECTION =====
        // Panel to hold movie title, genre, and price in vertical layout
        JPanel detailsPanel = new JPanel(new GridLayout(3, 1));  // 3 rows, 1 column
        detailsPanel.setBackground(Color.WHITE);
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));  // Padding
        
        // Movie title - bold and larger
        JLabel titleLabel = new JLabel(movies[movieIndex], SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        // Movie genre - smaller and gray
        JLabel genreLabel = new JLabel(genres[movieIndex], SwingConstants.CENTER);
        genreLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        genreLabel.setForeground(Color.GRAY);
        
        // Ticket price - bold and green to highlight
        JLabel priceLabel = new JLabel("RM" + String.format("%.2f", prices[movieIndex]), SwingConstants.CENTER);
        priceLabel.setFont(new Font("Arial", Font.BOLD, 16));
        priceLabel.setForeground(new Color(0, 120, 0));  // Dark green color
        
        // Add all detail labels to the details panel
        detailsPanel.add(titleLabel);
        detailsPanel.add(genreLabel);
        detailsPanel.add(priceLabel);
        
        // Assemble the complete movie panel
        panel.add(posterLabel, BorderLayout.CENTER);      // Poster takes up most space
        panel.add(detailsPanel, BorderLayout.SOUTH);      // Details go at bottom
        
        // ===== MAKE PANEL CLICKABLE =====
        // Change cursor to hand when hovering over the panel
        panel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add mouse interaction handlers
        panel.addMouseListener(new java.awt.event.MouseAdapter() {
            // When user clicks on this movie panel
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                selectMovie(movieIndex);  // Start the booking process for this movie
            }
            
            // When user hovers over the panel - highlight it
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                panel.setBackground(new Color(240, 240, 255));      // Light blue highlight
                detailsPanel.setBackground(new Color(240, 240, 255));
            }
            
            // When user stops hovering - return to normal color
            public void mouseExited(java.awt.event.MouseEvent evt) {
                panel.setBackground(Color.WHITE);
                detailsPanel.setBackground(Color.WHITE);
            }
        });
        
        return panel;
    }

    /**
     * MOVIE SELECTION HANDLER
     * Called when user clicks on a movie - stores their choice and shows showtime options
     */
    private void selectMovie(int movieIndex) {
        selectedMovieIndex = movieIndex;  // Remember which movie they chose
        showShowtimeDialog();             // Ask them to pick a showtime
    }

    /**
     * SHOWTIME SELECTION DIALOG
     * Shows a popup dialog where users can choose what time they want to watch the movie
     */
    private void showShowtimeDialog() {
        // Create a dropdown dialog with available showtimes
        String showtime = (String) JOptionPane.showInputDialog(
            this,                                              // Parent window
            "Select showtime for " + movies[selectedMovieIndex] + ":",  // Dialog message
            "Select Showtime",                                 // Dialog title
            JOptionPane.QUESTION_MESSAGE,                      // Dialog type (shows question icon)
            null,                                              // No custom icon
            showtimes,                                         // Array of choices
            showtimes[0]                                       // Default selection (first showtime)
        );
        
        // If user selected a showtime (didn't cancel the dialog)
        if (showtime != null) {
            selectedShowtime = showtime;  // Store their choice
            showSeatView();               // Move to seat selection screen
        }
    }

    /**
     * SEAT SELECTION SCREEN
     * Creates the screen where users can see and select their seats
     */
    private void createSeatView() {
        seatView = new JPanel(new BorderLayout());
        
        // ===== TOP SECTION: Navigation and Title =====
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        // Back button to return to movie selection
        JButton backButton = new JButton("< Back to Movies");
        backButton.addActionListener(e -> showMovieView());  // Lambda function for button click
        headerPanel.add(backButton, BorderLayout.WEST);
        
        // Screen title
        JLabel movieInfoLabel = new JLabel("Select Your Seats", SwingConstants.CENTER);
        movieInfoLabel.setFont(new Font("Arial", Font.BOLD, 20));
        headerPanel.add(movieInfoLabel, BorderLayout.CENTER);
        
        seatView.add(headerPanel, BorderLayout.NORTH);
        
        // ===== MIDDLE SECTION: Cinema Layout =====
        JPanel centerPanel = new JPanel(new BorderLayout());
        
        // Movie screen representation (black bar at top)
        JLabel screenLabel = new JLabel("SCREEN", SwingConstants.CENTER);
        screenLabel.setOpaque(true);                           // Allow background color
        screenLabel.setBackground(Color.BLACK);
        screenLabel.setForeground(Color.WHITE);                // White text on black background
        screenLabel.setPreferredSize(new Dimension(0, 40));    // Fixed height
        screenLabel.setFont(new Font("Arial", Font.BOLD, 16));
        centerPanel.add(screenLabel, BorderLayout.NORTH);
        
        // ===== SEAT GRID =====
        // GridLayout creates 8 rows × 10 columns of seat buttons
        JPanel seatPanel = new JPanel(new GridLayout(8, 10, 3, 3));  // 3px spacing between seats
        seatPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));  // Margins
        
        // Create individual seat buttons
        for (int i = 0; i < 8; i++) {      // 8 rows (A through H)
            for (int j = 0; j < 10; j++) { // 10 seats per row (1 through 10)
                // Generate seat name: A1, A2, B1, B2, etc.
                char row = (char) ('A' + i);              // Convert 0,1,2... to A,B,C...
                String seatNumber = row + String.valueOf(j + 1);  // Add seat number (1-10)
                
                // Create button for this seat
                seatButtons[i][j] = new JButton(seatNumber);
                seatButtons[i][j].setPreferredSize(new Dimension(50, 40));  // Consistent size
                seatButtons[i][j].setFont(new Font("Arial", Font.BOLD, 10));
                
                // Make variables final so they can be used in the lambda function
                final int rowIndex = i;
                final int colIndex = j;
                
                // Add click handler for this seat
                seatButtons[i][j].addActionListener(e -> toggleSeat(rowIndex, colIndex));
                
                // Add button to the grid
                seatPanel.add(seatButtons[i][j]);
            }
        }
        
        centerPanel.add(seatPanel, BorderLayout.CENTER);
        
        // ===== LEGEND SECTION =====
        // Shows what different seat colors mean
        JPanel legendPanel = new JPanel(new FlowLayout());
        legendPanel.add(createLegend("Available", Color.GREEN));  // Green = can be selected
        legendPanel.add(createLegend("Selected", Color.YELLOW));  // Yellow = user has chosen
        legendPanel.add(createLegend("Booked", Color.RED));       // Red = already taken
        centerPanel.add(legendPanel, BorderLayout.SOUTH);
        
        seatView.add(centerPanel, BorderLayout.CENTER);
        
        // ===== BOTTOM SECTION: Summary and Checkout =====
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        
        // Shows current selection and total price
        JLabel totalLabel = new JLabel("Selected: 0 seats - Total: MYR0.00", SwingConstants.CENTER);
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        bottomPanel.add(totalLabel, BorderLayout.CENTER);
        
        // Button to proceed to payment/receipt
        JButton proceedButton = new JButton("Proceed to Payment");
        proceedButton.setPreferredSize(new Dimension(200, 40));
        proceedButton.addActionListener(this::proceedToPayment);  // Method reference
        bottomPanel.add(proceedButton, BorderLayout.EAST);
        
        seatView.add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * LEGEND HELPER METHOD
     * Creates a small visual indicator showing what each seat color means
     */
    private JPanel createLegend(String text, Color color) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        // Small colored square to show the color
        JButton colorBox = new JButton();
        colorBox.setBackground(color);
        colorBox.setPreferredSize(new Dimension(20, 20));
        colorBox.setEnabled(false);  // Make it non-clickable
        
        // Add color box and descriptive text
        panel.add(colorBox);
        panel.add(new JLabel(text));
        return panel;
    }

    /**
     * RECEIPT/CONFIRMATION SCREEN
     * Creates the final screen showing booking confirmation and receipt
     */
    private void createReceiptView() {
        receiptView = new JPanel(new BorderLayout());
        
        // ===== TOP SECTION: Confirmation Header =====
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("Booking Confirmation", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 120, 0));  // Green color for success
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        
        receiptView.add(headerPanel, BorderLayout.NORTH);
        
        // ===== MIDDLE SECTION: Receipt Details =====
        // Text area to display the full receipt
        receiptArea = new JTextArea();
        receiptArea.setEditable(false);                           // Read-only
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 14));  // Fixed-width font for alignment
        receiptArea.setBackground(new Color(250, 250, 250));      // Light gray background
        receiptArea.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Wrap the text area in a scroll pane in case receipt is long
        JScrollPane scrollPane = new JScrollPane(receiptArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Your Receipt"));
        receiptView.add(scrollPane, BorderLayout.CENTER);
        
        // ===== BOTTOM SECTION: Action Buttons =====
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Button to start a new booking (resets everything)
        JButton newBookingButton = new JButton("New Booking");
        newBookingButton.setPreferredSize(new Dimension(150, 40));
        newBookingButton.addActionListener(e -> startNewBooking());
        
        // Button to close the application
        JButton exitButton = new JButton("Exit");
        exitButton.setPreferredSize(new Dimension(100, 40));
        exitButton.addActionListener(e -> System.exit(0));  // Terminate the program
        
        buttonPanel.add(newBookingButton);
        buttonPanel.add(exitButton);
        receiptView.add(buttonPanel, BorderLayout.SOUTH);
    }

    // ===== SCREEN NAVIGATION METHODS =====
    // These methods switch between different screens in the application
    
    /**
     * Switch to the movie selection screen
     */
    private void showMovieView() {
        cardLayout.show(mainPanel, "MOVIES");
    }

    /**
     * Switch to the seat selection screen
     * Also updates the seat display to show current status
     */
    private void showSeatView() {
        updateSeatDisplay();  // Refresh seat colors based on availability
        updateSeatInfo();     // Update the selection summary
        cardLayout.show(mainPanel, "SEATS");
    }

    /**
     * Switch to the receipt/confirmation screen
     * Also generates the receipt content
     */
    private void showReceiptView() {
        generateReceipt();    // Create the receipt text
        cardLayout.show(mainPanel, "RECEIPT");
    }

    /**
     * SEAT DISPLAY UPDATER
     * Updates the visual appearance of all seat buttons based on their current status
     */
    private void updateSeatDisplay() {
        // Loop through every seat in the cinema
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 10; j++) {
                JButton button = seatButtons[i][j];
                String seatNumber = button.getText();  // Get seat name (A1, B2, etc.)
                
                // Determine seat status and set appropriate color
                if (seats[i][j]) {
                    // Seat is permanently booked - show red and disable
                    button.setBackground(Color.RED);
                    button.setEnabled(false);
                } else if (selectedSeats.contains(seatNumber)) {
                    // User has selected this seat - show yellow
                    button.setBackground(Color.YELLOW);
                    button.setEnabled(true);
                } else {
                    // Seat is available - show green
                    button.setBackground(Color.GREEN);
                    button.setEnabled(true);
                }
            }
        }
    }

    /**
     * SEAT SELECTION TOGGLE
     * Called when user clicks on a seat button - adds or removes seat from selection
     */
    private void toggleSeat(int row, int col) {
        // Don't allow interaction with booked seats
        if (seats[row][col]) return;
        
        String seatNumber = seatButtons[row][col].getText();
        
        // Check if this seat is already selected by the user
        if (selectedSeats.contains(seatNumber)) {
            // Seat is selected - remove it from selection (deselect)
            selectedSeats.remove(seatNumber);
        } else {
            // Seat is not selected - add it to selection (select)
            selectedSeats.add(seatNumber);
        }
        
        // Update visual display and summary information
        updateSeatDisplay();
        updateSeatInfo();
    }

    /**
     * SELECTION SUMMARY UPDATER
     * Updates the text showing how many seats are selected and total cost
     */
    private void updateSeatInfo() {
        // Calculate total cost = number of seats × price per ticket
        double total = selectedSeats.size() * prices[selectedMovieIndex];
        
        // Find the total label in the seat view (it's in the bottom panel)
        JLabel totalLabel = (JLabel) ((JPanel) seatView.getComponent(2)).getComponent(0);
        
        // Update the label text with current selection info
        totalLabel.setText(String.format("Selected: %d seats - Total: MYR%.2f", 
                                        selectedSeats.size(), total));
    }

    /**
     * PAYMENT PROCESSING
     * Called when user clicks "Proceed to Payment" - finalizes the booking
     */
    private void proceedToPayment(ActionEvent e) {
        // Validation: Make sure user has selected at least one seat
        if (selectedSeats.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select at least one seat!");
            return;
        }
        
        // Mark all selected seats as permanently booked
        for (String seatNumber : selectedSeats) {
            // Convert seat name back to array coordinates
            char rowChar = seatNumber.charAt(0);       // Get row letter (A, B, C...)
            int row = rowChar - 'A';                   // Convert to number (0, 1, 2...)
            int col = Integer.parseInt(seatNumber.substring(1)) - 1;  // Get column number (0-9)
            
            // Mark this seat as booked in the seats array
            seats[row][col] = true;
        }
        
        // Show the confirmation receipt
        showReceiptView();
    }

    /**
     * RECEIPT GENERATOR
     * Creates the detailed receipt text showing all booking information
     */
    private void generateReceipt() {
        StringBuilder receipt = new StringBuilder();
        
        // ===== RECEIPT HEADER =====
        receipt.append("CINEMA TICKET RECEIPT\n");
        receipt.append("=====================================\n\n");
        
        // ===== MOVIE INFORMATION =====
        receipt.append("Movie: ").append(movies[selectedMovieIndex]).append("\n");
        receipt.append("Genre: ").append(genres[selectedMovieIndex]).append("\n");
        receipt.append("Showtime: ").append(selectedShowtime).append("\n");
        receipt.append("Date: Today\n\n");  // In real system, would show actual date
        
        // ===== SEAT INFORMATION =====
        receipt.append("Seats: ");
        // List all selected seats separated by commas
        for (int i = 0; i < selectedSeats.size(); i++) {
            receipt.append(selectedSeats.get(i));
            if (i < selectedSeats.size() - 1) {  // Add comma except after last seat
                receipt.append(", ");
            }
        }
        receipt.append("\n\n");
        
        // ===== PRICING BREAKDOWN =====
        receipt.append("Ticket Price: MYR").append(String.format("%.2f", prices[selectedMovieIndex])).append("\n");
        receipt.append("Number of Tickets: ").append(selectedSeats.size()).append("\n");
        receipt.append("Total Amount: MYR").append(String.format("%.2f", selectedSeats.size() * prices[selectedMovieIndex])).append("\n\n");
        
        // ===== RECEIPT FOOTER =====
        receipt.append("=====================================\n");
        receipt.append("Thank you for choosing our cinema!\n");
        receipt.append("Please arrive 15 minutes before showtime.\n");
        receipt.append("Enjoy your movie!");
        
        // Display the complete receipt in the text area
        receiptArea.setText(receipt.toString());
    }

    /**
     * NEW BOOKING RESET
     * Resets all user selections and returns to the movie selection screen
     * Called when user clicks "New Booking" button
     */
    private void startNewBooking() {
        // Clear all user selections
        selectedSeats.clear();          // Remove all selected seats
        selectedMovieIndex = -1;        // Reset movie selection
        selectedShowtime = "";          // Reset showtime selection
        
        // Return to the first screen
        showMovieView();
    }

    /**
     * MAIN METHOD - APPLICATION ENTRY POINT
     * This is where the program starts when you run it
     */
    public static void main(String[] args) {
        // SwingUtilities.invokeLater ensures the GUI is created on the correct thread
        // This is a Java Swing best practice for thread safety
        SwingUtilities.invokeLater(() -> {
            // Create a new instance of the cinema booking system and make it visible
            new CinemaBookingSystem().setVisible(true);
        });
    }
}