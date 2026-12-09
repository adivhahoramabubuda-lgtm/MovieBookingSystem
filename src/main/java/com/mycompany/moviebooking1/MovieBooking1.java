/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.moviebooking1;

/**
 *
 * @author Admin
 */
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.UUID;

public class MovieBooking1 extends JFrame {

    // =========================
    // COLOURS
    // =========================
    private final Color BACKGROUND = new Color(12, 12, 16);
    private final Color CARD = new Color(25, 25, 32);
    private final Color CARD_LIGHT = new Color(35, 35, 44);
    private final Color WHITE = new Color(245, 245, 245);
    private final Color GREY = new Color(170, 170, 180);
    private final Color RED = new Color(190, 30, 55);
    private final Color GOLD = new Color(220, 170, 70);
    private final Color GREEN = new Color(50, 170, 90);
    private final Color VIP = new Color(230, 170, 50);
    private final Color ACCESSIBLE = new Color(70, 150, 220);

    // =========================
    // VARIABLES
    // =========================
    private final JPanel contentPanel;
    private JPanel navBar;

    private final  ArrayList<Movie> movies;
    private Movie selectedMovie;
    private Showtime selectedShowtime;
    private final ArrayList<String> selectedSeats;
    private Customer currentCustomer;
    private ArrayList<User> users;
    private User currentUser;
    private final String USERS_FILE = "users.dat";
    private ArrayList<Booking> bookings;
    private final String BOOKING_FILE = "bookings.dat";
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private JLabel seatSummaryLabel;
    // =========================
    // CONSTRUCTOR
    // =========================
    public MovieBooking1() {

        movies = new ArrayList<>();
        bookings = new ArrayList<>();
        users = new ArrayList<>();
        selectedSeats = new ArrayList<>();

        createMovies();

        loadBookings();
        loadUsers();
        restoreBookedSeats();

        setTitle("CineMax Movie Booking");
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(BACKGROUND);

        add(contentPanel, BorderLayout.CENTER);

        showLoginPage();
    }

    // =========================
    // MAIN APPLICATION
    // =========================
    private void initMainApplication() {

        createNavigationBar();
        showHomePage();
    }

    // =========================
    // LOGIN PAGE
    // =========================
    private void showLoginPage() {

        JPanel page = new JPanel(new GridBagLayout());
        page.setBackground(BACKGROUND);

        JPanel box = new JPanel();
        box.setBackground(CARD);
        box.setBorder(new EmptyBorder(35, 45, 35, 45));
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("CINEMAX", SwingConstants.CENTER);
        logo.setForeground(GOLD);
        logo.setFont(new Font("Arial", Font.BOLD, 26));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel( "CUSTOMER LOGIN",SwingConstants.CENTER );

        title.setForeground(WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        box.add(logo);
        box.add(Box.createVerticalStrut(6));
        box.add(title);
        box.add(Box.createVerticalStrut(25));

        JTextField usernameField = createInputField("Username");

        JPasswordField passwordField = new JPasswordField();
        passwordField.setMaximumSize(new Dimension(400, 40));
        passwordField.setForeground(WHITE);
        passwordField.setBackground(CARD_LIGHT);
        passwordField.setCaretColor(WHITE);
        passwordField.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10) );

        box.add(createLabel("Username"));
        box.add(usernameField);
        box.add(Box.createVerticalStrut(12));

        box.add(createLabel("Password"));
        box.add(passwordField);
        box.add(Box.createVerticalStrut(25));

        JButton loginButton = createButton("LOG IN");
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginButton.addActionListener(e -> {

            String username = usernameField.getText().trim();
            String password =new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {

                showError( "Please enter both username and password." );
                return;
            }

            User found = findUser(username);

            if (found == null ||  !found.getPasswordHash().equals(hashPassword(password))) {

                showError( "Incorrect username or password."  );
                return;
            }

            currentUser = found;

            initMainApplication();
        });

        box.add(loginButton);
        box.add(Box.createVerticalStrut(15));

        JButton registerButton =
                new JButton( "Don't have an account? Register here"  );
        registerButton.setBorderPainted(false);
        registerButton.setContentAreaFilled(false);
        registerButton.setForeground(GOLD);
        registerButton.setFocusPainted(false);
        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        registerButton.addActionListener( e -> showRegisterPage()  );
        box.add(registerButton);
        page.add(box);
        setContent(page);
    }
    // =========================
    // REGISTER PAGE
    // =========================
    private void showRegisterPage() {

        JPanel page = new JPanel(new GridBagLayout());
        page.setBackground(BACKGROUND);

        JPanel box = new JPanel();
        box.setBackground(CARD);
        box.setBorder(new EmptyBorder(30, 45, 30, 45));
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JLabel title = new JLabel(  "CREATE ACCOUNT", SwingConstants.CENTER);

        title.setForeground(WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        box.add(title);
        box.add(Box.createVerticalStrut(20));

        JTextField nameField = createInputField("Name");
        JTextField surnameField = createInputField("Surname");
        JTextField usernameField = createInputField("Username");
        JPasswordField passwordField = new JPasswordField();
        JPasswordField confirmField = new JPasswordField();

        for (JPasswordField pf : new JPasswordField[]{  passwordField, confirmField }) {
            pf.setMaximumSize( new Dimension(400, 40) );
            pf.setForeground(WHITE);
            pf.setBackground(CARD_LIGHT);
            pf.setCaretColor(WHITE);

            pf.setBorder( BorderFactory.createEmptyBorder(8, 10, 8, 10  ) );
        }

        box.add(createLabel("Name"));
        box.add(nameField);
        box.add(Box.createVerticalStrut(10));

        box.add(createLabel("Surname"));
        box.add(surnameField);
        box.add(Box.createVerticalStrut(10));

        box.add(createLabel("Choose a Username"));
        box.add(usernameField);
        box.add(Box.createVerticalStrut(10));

        box.add( createLabel("Choose a Password (min 6 characters)" ) );

        box.add(passwordField);
        box.add(Box.createVerticalStrut(10));

        box.add(createLabel("Confirm Password"));
        box.add(confirmField);
        box.add(Box.createVerticalStrut(20));

        JButton createButton =  createButton("CREATE ACCOUNT");

        createButton.setAlignmentX(Component.CENTER_ALIGNMENT );

        createButton.addActionListener(e -> {

            String name = nameField.getText().trim();

            String surname = surnameField.getText().trim();

            String username = usernameField.getText().trim();

            String password =  new String(passwordField.getPassword());

            String confirm =  new String(confirmField.getPassword());

            if (!name.matches("[a-zA-Z]+")) {

                showError( "Name must contain letters only." );
                return;
            }

            if (!surname.matches("[a-zA-Z]+")) {

                showError( "Surname must contain letters only."  );
                return;
            }

            if (username.length() < 3) {

                showError( "Username must be at least 3 characters long."  );
                return;
            }

            if (findUser(username) != null) {

                showError( "That username is already taken.");
                return;
            }

            if (password.length() < 6) {

                showError("Password must be at least 6 characters long." );
                return;
            }

            if (!password.equals(confirm)) {

                showError(  "Passwords do not match."  );
                return;
            }

            User newUser = new User( username, hashPassword(password), name, surname );
           users.add(newUser);
          saveUsers();

            JOptionPane.showMessageDialog( this, "Account created successfully. You can now log in.", "Registration Successful",  JOptionPane.INFORMATION_MESSAGE  );
   showLoginPage();
        });

        box.add(createButton);

        box.add(Box.createVerticalStrut(10));

        JButton backButton = new JButton( "Already have an account? Log in" );

        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setForeground(GOLD);
        backButton.setFocusPainted(false);
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT );

        backButton.addActionListener(  e -> showLoginPage() );

        box.add(backButton);
        page.add(box);
        setContent(page);
    }
    // =========================
    // LOGOUT
    // =========================
    private void logout() {

        currentUser = null;
        currentCustomer = null;

        selectedSeats.clear();

        if (navBar != null) {
            remove(navBar);
            navBar = null;
        }

        revalidate();
        repaint();
        showLoginPage();
    }
    // =========================
    // FIND USER
    // =========================
    private User findUser(String username) {

        for (User u : users) {

            if (u.getUsername() .equalsIgnoreCase(username)) {
                return u;
            }
        }
        return null;
    }

    // =========================
    // PASSWORD HASH
    // =========================
    private String hashPassword(String password) {

        try {MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(  password.getBytes("UTF-8")  );

            StringBuilder sb = new StringBuilder();

            for (byte b : hash) {

                sb.append( String.format("%02x", b));
            }
            return sb.toString();

        } catch (NoSuchAlgorithmException | UnsupportedEncodingException ex) {

            throw new RuntimeException("Unable to secure password.", ex );
        }
    }
    
    // =========================
    // LOAD USERS
    // =========================
    @SuppressWarnings("unchecked")
    private void loadUsers() {

        File file = new File(USERS_FILE);

        if (!file.exists()) {
            return;
        }

        try (
                ObjectInputStream ois =  new ObjectInputStream( new FileInputStream(file) ) ) {

            users = (ArrayList<User>) ois.readObject();

        } catch (Exception e) {
            users = new ArrayList<>();
        }
    }
    // =========================
    // SAVE USERS
    // =========================
    private void saveUsers() {

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USERS_FILE  ) ) ) {
            oos.writeObject(users);
        } catch (IOException e) {
        }
    }
    // =========================================================
    // MOVIES
    // =========================================================
    private void createMovies() {

        movies.add(
                new Movie( "Avengers: Endgame","Action / Adventure", 181, "The Avengers must come together one final time to reverse the events that changed the universe.", "posters/avengers.png"  ) );
        movies.add( new Movie("The Batman", "Action / Crime",176, "Batman investigates a series of crimes that reveal a dark conspiracy within Gotham.", "posters/batman.png"  ) );
        movies.add(  new Movie("Avatar", "Science Fiction", 162, "A marine enters the world of Pandora and becomes involved in a battle for its future.", "posters/avatar.png" ));
        movies.add(new Movie( "Interstellar", "Science Fiction / Drama",  169, "A group of explorers travel through a wormhole searching for a new home for humanity.", "posters/interstellar.png"  ) );
        movies.add(  new Movie( "Jurassic World","Action / Adventure", 124,"A dinosaur theme park descends into chaos when a genetically modified dinosaur escapes.", "posters/jurassic.png") );
    }
    // =========================================================
    // NAVIGATION BAR
    // =========================================================
    private void createNavigationBar() {

        if (navBar != null) {
            return;
        }

        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(new Color(8, 8, 10));
        nav.setBorder(new EmptyBorder(12, 25, 12, 25) );

        JLabel logo =new JLabel("CINEMAX");
        logo.setFont(new Font( "Arial",Font.BOLD,25  )  );
        logo.setForeground(GOLD);
        nav.add( logo,BorderLayout.WEST  );

        JPanel buttons =new JPanel(  new FlowLayout(FlowLayout.RIGHT, 10, 0 )   );
        buttons.setOpaque(false);
        JLabel welcome = new JLabel();
        welcome.setForeground(GREY);
        welcome.setFont(new Font( "Arial", Font.PLAIN, 13 ) );
        welcome.setBorder(  new EmptyBorder( 0, 0, 0, 15  ) );

        JButton homeButton =  createButton("HOME");
        JButton bookingsButton = createButton("MY BOOKINGS");
        JButton cancelButton =  createButton("CANCEL BOOKING");
        JButton logoutButton = createButton("LOG OUT");
        homeButton.addActionListener(   e -> showHomePage());
        bookingsButton.addActionListener( e -> showBookingsPage() );
        cancelButton.addActionListener(  e -> showCancelBookingPage() );
        logoutButton.addActionListener( e -> logout() );
        
        buttons.add(welcome);
        buttons.add(homeButton);
        buttons.add(bookingsButton);
        buttons.add(cancelButton);
        buttons.add(logoutButton);

        if (currentUser != null) {

            welcome.setText( "Signed in as " + currentUser.getName() + " " + currentUser.getSurname());
        }
        nav.add(buttons, BorderLayout.EAST  );
        add(  nav, BorderLayout.NORTH );
        navBar = nav;
    }
    // =========================================================
    // HOME PAGE
    // =========================================================
    private void showHomePage() {

        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BACKGROUND);

        page.setBorder(  new EmptyBorder(30, 40, 30, 40 ) );
        JLabel title = new JLabel( "<html><center>"+ "WELCOME TO "+ "<font color='#DCAA46'>CINEMAX</font>"+ "<br>"+ "<font size='4'>"+ "Experience movies like never before"+ "</font>"+ "</center></html>",SwingConstants.CENTER);
        title.setForeground(WHITE);
        title.setFont(new Font(  "Arial",  Font.BOLD, 30));

        page.add(title, BorderLayout.NORTH);
        JPanel movieGrid = new JPanel( new GridLayout(1,5,20,0 )  );
        movieGrid.setBackground(BACKGROUND);
        for (Movie movie : movies) {
            movieGrid.add( createMovieCard(movie) );
        }
        page.add(movieGrid,BorderLayout.CENTER);
        JLabel instruction =  new JLabel("Select a movie to view details and book your seats.",SwingConstants.CENTER );
        instruction.setForeground(GREY);
        instruction.setFont(  new Font("Arial",Font.PLAIN,15 ) );
        page.add(  instruction, BorderLayout.SOUTH );
        setContent(page);
    }
    // =========================================================
    // MOVIE CARD
    // =========================================================
    private JPanel createMovieCard(Movie movie) {

        JPanel card =  new JPanel(  new BorderLayout(0, 10) );
        card.setBackground(CARD);
        card.setBorder( new EmptyBorder( 12, 12, 12, 12)  );
        JComponent poster = createPoster( movie,180,260 );
        card.add(  poster,  BorderLayout.CENTER );
        JLabel title =  new JLabel(  movie.getTitle(),  SwingConstants.CENTER  );
        title.setForeground(WHITE);
        title.setFont( new Font( "Arial",  Font.BOLD,  15 ) );
        card.add(title,BorderLayout.NORTH );
        JButton button =createButton("VIEW MOVIE");
        button.addActionListener(e -> {
            selectedMovie = movie;
            showMovieDetailsPage();
       });
        card.add( button, BorderLayout.SOUTH  );
        return card;
    }
    // =========================================================
    // CREATE POSTER
    // =========================================================
    private JComponent createPoster(Movie movie, int width, int height  ) {

        ImageIcon icon = loadPoster( movie.getPosterPath() );
        if (icon != null) {
            Image image = icon.getImage();
            Image resized = image.getScaledInstance( width , height,  Image.SCALE_SMOOTH );
            JLabel label = new JLabel( new ImageIcon(resized) );
            label.setHorizontalAlignment( SwingConstants.CENTER );
            return label;
        }

        // FALLBACK IF IMAGE CANNOT BE FOUND
        JPanel fallback = new JPanel(new BorderLayout() );
        fallback.setPreferredSize(  new Dimension(  width,  height) );
        fallback.setBackground(CARD_LIGHT );
        JLabel movieTitle = new JLabel( "<html><center>" + "🎬<br><br>" + movie.getTitle() + "<br><br>" + "POSTER IMAGE" + "</center></html>", SwingConstants.CENTER );
        movieTitle.setForeground(WHITE);
        movieTitle.setFont(new Font( "Arial", Font.BOLD, 15 ));
        fallback.add( movieTitle, BorderLayout.CENTER);
        return fallback;
    }
    // =========================================================
    // LOAD POSTER
    // =========================================================
    private ImageIcon loadPoster(String path) {
String resourcePath;
if (path.startsWith("/")) {
            resourcePath = path;
        } else {
            resourcePath = "/" + path;
        }
        java.net.URL imgURL =getClass().getResource( resourcePath );
        if (imgURL != null) {

            System.out.println("Poster loaded: "+ resourcePath );
            return new ImageIcon(imgURL);
        }
        System.out.println(  "Poster NOT FOUND: "  + resourcePath  );
        return null;
    }
    // =========================================================
    // MOVIE DETAILS
    // =========================================================
    private void showMovieDetailsPage() {

        JPanel page =   new JPanel(  new BorderLayout( 30, 20  )  );
        page.setBackground(BACKGROUND);
        page.setBorder( new EmptyBorder( 35, 50, 35, 50) );
        JLabel heading =new JLabel( selectedMovie.getTitle() );
        heading.setForeground(WHITE);
        heading.setFont( new Font( "Arial", Font.BOLD, 32 ));
        page.add( heading,  BorderLayout.NORTH );
        JPanel center =new JPanel( new BorderLayout( 30, 0));
        center.setOpaque(false);
        center.add(createPoster( selectedMovie, 300, 420  ),  BorderLayout.WEST );
        JPanel details =new JPanel();
        details.setOpaque(false);
        details.setLayout( new BoxLayout( details, BoxLayout.Y_AXIS ) );
        JLabel genre = createDetailLabel("GENRE: "+ selectedMovie.getGenre());

        JLabel duration =createDetailLabel( "DURATION: " + selectedMovie.getDuration() + " minutes"  );
        JLabel standard =  createDetailLabel( "STANDARD SEAT: R60" );
        JLabel vip = createDetailLabel( "VIP SEAT: R100"  );

        JLabel accessible = createDetailLabel( "ACCESSIBLE SEAT (back-row corners): R60"  );
        JTextArea description = new JTextArea( selectedMovie.getDescription() );

        description.setWrapStyleWord(true);
        description.setLineWrap(true);
        description.setEditable(false);
        description.setBackground(BACKGROUND);
        description.setForeground(GREY);

        description.setFont( new Font("Arial",Font.PLAIN,17 ) );
        details.add(genre);
        details.add(  Box.createVerticalStrut(15)  );
        details.add(duration);
        details.add(Box.createVerticalStrut(15)  );
        details.add(standard);
        details.add(Box.createVerticalStrut(10));
        details.add(vip);
        details.add(Box.createVerticalStrut(10) );
        details.add(accessible);
        details.add( Box.createVerticalStrut(30)  );
        details.add(description);
        center.add(details,BorderLayout.CENTER );
        page.add(center,BorderLayout.CENTER );
        JButton continueButton =createButton( "CHOOSE DATE & SHOWTIME"  );
        continueButton.addActionListener(  e -> showDateShowtimePage() );
        page.add(  continueButton,  BorderLayout.SOUTH );
        setContent(page);
    }
    // =========================================================
    // DETAIL LABEL
    // =========================================================
    private JLabel createDetailLabel(String text) {

        JLabel label = new JLabel(text);
        label.setForeground(WHITE);
        label.setFont( new Font("Arial",Font.BOLD,18  )  );
        return label;
    }
    // =========================================================
    // DATE AND SHOWTIME PAGE
    // =========================================================
    private void showDateShowtimePage() {

        JPanel page =new JPanel(new GridBagLayout() );
        page.setBackground(BACKGROUND);
        JPanel box =  new JPanel();
        box.setBackground(CARD);
        box.setBorder( new EmptyBorder( 35, 45, 35, 45));
        box.setLayout(new BoxLayout( box, BoxLayout.Y_AXIS) );
        JLabel title =new JLabel(  "CHOOSE DATE & SHOWTIME" );
        title.setForeground(WHITE);
        title.setFont( new Font( "Arial", Font.BOLD,28) );
        title.setAlignmentX( Component.CENTER_ALIGNMENT  );
        box.add(title);
        box.add( Box.createVerticalStrut(30) );
        JLabel dateLabel = new JLabel(  "Movie Date (DD/MM/YYYY)"  );
        dateLabel.setForeground(WHITE);
        JTextField dateField =  new JTextField();
        dateField.setMaximumSize( new Dimension( 350 , 40) );
        dateField.setAlignmentX(Component.CENTER_ALIGNMENT );
        box.add(dateLabel);
        box.add( Box.createVerticalStrut(8) );
        box.add(dateField);
        box.add(  Box.createVerticalStrut(25) );
        JLabel showtimeLabel =new JLabel("Select Showtime" );
        showtimeLabel.setForeground(WHITE);
        String[] times = {  "10:00","13:00","16:00","19:00","21:30" };
        JComboBox<String> showtimeBox =new JComboBox<>(times);
        showtimeBox.setMaximumSize(new Dimension(  350,  40));
        showtimeBox.setAlignmentX( Component.CENTER_ALIGNMENT);
        box.add(showtimeLabel);
        box.add( Box.createVerticalStrut(8));
        box.add(showtimeBox);
        box.add( Box.createVerticalStrut(35));
        JButton continueButton = createButton("CONTINUE");
        continueButton.setAlignmentX( Component.CENTER_ALIGNMENT );
        continueButton.addActionListener(e -> {
            try {
                LocalDate date = LocalDate.parse( dateField  .getText()  .trim(),dateFormatter);
                if (date.isBefore(  LocalDate.now() )) {
                    showError("The movie date cannot be in the past." );
                    return;
                }

                String time = (String) showtimeBox  .getSelectedItem();
                selectedShowtime =  selectedMovie .getOrCreateShowtime(  date,time );
                showCustomerInformationPage();
            } catch ( DateTimeParseException ex ) {
                showError("Please enter the date in DD/MM/YYYY format.");
            }
        });
        box.add(continueButton);
        page.add(box);
        setContent(page);
    }
    // =========================================================
    // CUSTOMER INFORMATION
    // =========================================================
    private void showCustomerInformationPage() {

        JPanel page = new JPanel( new GridBagLayout() );
        page.setBackground(BACKGROUND);
        JPanel box = new JPanel();
        box.setBackground(CARD);
        box.setBorder( new EmptyBorder( 30, 40, 30, 40 ) );
        box.setLayout(new BoxLayout(    box, BoxLayout.Y_AXIS  )  );
        JLabel title =   new JLabel( "CUSTOMER INFORMATION" );
        title.setForeground(WHITE);
        title.setFont( new Font( "Arial", Font.BOLD, 27  ) );
        title.setAlignmentX( Component.CENTER_ALIGNMENT );
        box.add(title);
        box.add( Box.createVerticalStrut(25)  );
        JTextField nameField = createInputField("Name");
        JTextField surnameField =  createInputField("Surname");
        JTextField phoneField =  createInputField( "Phone Number" );
        JTextField emailField = createInputField("Email Address"  );
        if (currentUser != null) {
            nameField.setText( currentUser.getName() );
            surnameField.setText(currentUser.getSurname() );
        }
        box.add(createLabel("Name"));
        box.add(nameField);
        box.add( Box.createVerticalStrut(12) );
        box.add(createLabel("Surname"));
        box.add(surnameField);
        box.add(  Box.createVerticalStrut(12) );
        box.add(createLabel("Phone Number"));
        box.add(phoneField);
        box.add(Box.createVerticalStrut(12) );
        box.add(createLabel("Email"));
        box.add(emailField);
        box.add(Box.createVerticalStrut(25) );
        JButton continueButton =  createButton(  "CONTINUE TO SEAT SELECTION");
        continueButton.setAlignmentX( Component.CENTER_ALIGNMENT );
        continueButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String surname =surnameField.getText().trim();
            String phone =  phoneField.getText().trim();
            String email = emailField.getText().trim();
            if (!name.matches("[a-zA-Z]+")) {
                showError("Name must contain letters only."  );
                return;
            }
            if (!surname.matches("[a-zA-Z]+")) {
                showError( "Surname must contain letters only." );
                return;
            }
            if (!phone.matches("0[0-9]{9}")) {
                showError( "Phone number must contain 10 digits and start with 0." );
                return;
            }
            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$" )) {
                showError( "Please enter a valid email address."  );
                return;
            }
            currentCustomer =  new Customer(name, surname, phone, email );
            selectedSeats.clear();
            showSeatSelectionPage();
        });
        box.add(continueButton);
        page.add(box);
        setContent(page);
    }
    // =========================================================
    // LABEL
    // =========================================================
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(WHITE);
        label.setFont( new Font(  "Arial",   Font.BOLD, 14) );
        label.setAlignmentX( Component.LEFT_ALIGNMENT  );
        return label;
    }
    // =========================================================
    // INPUT FIELD
    // =========================================================
    private JTextField createInputField(String placeholder ) {

        JTextField field = new JTextField();
        field.setMaximumSize( new Dimension( 400, 40  ) );
        field.setForeground(WHITE);
        field.setBackground(CARD_LIGHT);
        field.setCaretColor(WHITE);
        field.setBorder(BorderFactory.createEmptyBorder( 8, 10, 8, 10  ) );
        return field;
    }
    // =========================================================
    // SEAT SELECTION
    // =========================================================
    private void showSeatSelectionPage() {
        JPanel page = new JPanel( new BorderLayout(20, 20 ) );
        page.setBackground(BACKGROUND);
        page.setBorder(  new EmptyBorder(  20, 30, 20, 30 ));
        JLabel title = new JLabel( "SELECT YOUR SEATS",  SwingConstants.CENTER );
        title.setForeground(WHITE);
        title.setFont(new Font( "Arial", Font.BOLD, 27) );
        page.add( title,BorderLayout.NORTH);
        JPanel seatMap = new JPanel( new GridBagLayout() );
        seatMap.setBackground(CARD);
        seatMap.setBorder(new EmptyBorder(20, 25, 20, 25  ) );
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets( 5, 5, 5, 5  );
       
        gbc.gridx = 0;
        gbc.gridy = 0;

        seatMap.add(new JLabel(""), gbc );

        // COLUMN NUMBERS
        for (int col = 1;col <= 10;col++ ) {
            gbc.gridx = col;
            gbc.gridy = 0;
            gbc.insets = new Insets(5,col == 6 ? 18 : 5, 5, 5 );
            JLabel numberLabel =new JLabel(String.valueOf(col), SwingConstants.CENTER );
            numberLabel.setForeground(WHITE);
            numberLabel.setFont(new Font( "Arial", Font.BOLD, 20) );
            numberLabel.setPreferredSize(new Dimension( 48, 22 ));
            seatMap.add( numberLabel, gbc );
        }
        // SEATS
        for (int rowIndex = 0;rowIndex < 5;rowIndex++ ) {
            String rowLetter =  String.valueOf( (char)('A' + rowIndex) );
            gbc.gridx = 0;
            gbc.gridy = rowIndex + 1;
            gbc.insets =new Insets(5, 5,5,12  );
            JLabel rowLabel = new JLabel( rowLetter, SwingConstants.CENTER );
            rowLabel.setForeground(WHITE);
            rowLabel.setFont(new Font("Arial",Font.BOLD,20 ) );
            rowLabel.setPreferredSize( new Dimension(25, 40  ) );
            seatMap.add(  rowLabel, gbc);
            for ( int col = 1; col <= 10;col++ ) {
                Seat seat =selectedShowtime.getSeat( rowLetter + col );
                if (seat == null) {
                    continue;
                }
                gbc.gridx = col;
                gbc.gridy = rowIndex + 1;
                gbc.insets = new Insets(5,col == 6 ? 18 : 5,5,5 );
                JButton seatButton =new JButton( seat.getSeatNumber()  );
                seatButton.setFont( new Font( "Arial", Font.BOLD,20 ));
                seatButton.setFocusPainted(false);
                seatButton.setMargin( new Insets( 1,1,1,1));
             
                seatButton.setPreferredSize( new Dimension(80,75));
                seatButton.setMinimumSize(new Dimension(80,75));
                seatButton.setMaximumSize(new Dimension(80,75));
            
                if (seat.isAccessible()) {
                    seatButton.setText(seat.getSeatNumber()+ " \u267F");
                    seatButton.setToolTipText( "Accessible seat reserved for customers with disabilities"  );
                }
                if (seat.isBooked()) {
                    seatButton.setBackground(RED );
                    seatButton.setForeground(WHITE);
                    seatButton.setEnabled(false);
                }
                else if (seat.isAccessible()) {
                    seatButton.setBackground( ACCESSIBLE);

                    seatButton.setForeground(WHITE);
                    seatButton.addActionListener( new SeatButtonListener(seat,seatButton));
          }
                else if (seat.isVip()) {
                    seatButton.setBackground(VIP);
                             seatButton.setForeground( Color.BLACK);
                           seatButton.addActionListener(
                            new SeatButtonListener(seat,seatButton));              
 } 
                else {
                    seatButton.setBackground(GREEN);
                       seatButton.setForeground(Color.BLACK);
                    seatButton.addActionListener(new SeatButtonListener( seat,seatButton));
               }

                seatMap.add(seatButton, gbc);
            }
        }

        JPanel mapWrapper = new JPanel( new GridBagLayout());
        mapWrapper.setOpaque(false);
        mapWrapper.add(seatMap);
        // SCREEN
        JPanel screenPanel =  new JPanel( new BorderLayout());
                        screenPanel.setOpaque(false);

        JLabel screen =new JLabel( "SCREEN", SwingConstants.CENTER);
         screen.setOpaque(true);
        screen.setBackground(Color.WHITE);
        screen.setForeground(Color.BLACK);  

        screen.setFont(new Font( "Arial", Font.BOLD,25));
        screen.setBorder(BorderFactory.createEmptyBorder(10,100,10,100));
        screenPanel.add(screen,BorderLayout.CENTER);
        JPanel center = new JPanel( new BorderLayout(10,20));
        center.setOpaque(false);
        center.add(screenPanel, BorderLayout.NORTH);
        center.add(mapWrapper,   BorderLayout.CENTER);
        page.add(center ,BorderLayout.CENTER);
        
        // BOTTOM
        JPanel bottom = new JPanel( new BorderLayout(15,0));
            bottom.setOpaque(false);
        JLabel legend = new JLabel("<html>" + "\uD83D\uDFE2 Standard R60 &nbsp;&nbsp;" + "\uD83D\uDFE1 VIP R100 &nbsp;&nbsp;"+ "\uD83D\uDD35 Accessible R60 &nbsp;&nbsp;"+ "\uD83D\uDD34 Booked"+ "</html>");
     legend.setForeground(WHITE);
        bottom.add( legend, BorderLayout.WEST);
        JLabel selectedLabel =  new JLabel("Selected: 0 seats | Total: R0.00");
        selectedLabel.setForeground(WHITE);
        selectedLabel.setFont( new Font( "Arial", Font.BOLD, 16 )  );
        bottom.add( selectedLabel,  BorderLayout.CENTER);
        JButton continueButton =   createButton("CONTINUE TO PAYMENT" );
        continueButton.addActionListener(e -> {
            if (selectedSeats.isEmpty()) {
                showError("Please select at least one seat.");
               return;
            }
            showPaymentPage();
        });

        bottom.add(continueButton, BorderLayout.EAST);
        
        page.add(bottom,   BorderLayout.SOUTH);
        setContent(page);
        seatSummaryLabel = selectedLabel;
    }
    // =========================================================
    // SEAT BUTTON LISTENER
    // =========================================================
    private class SeatButtonListener
            implements ActionListener {

        private final Seat seat;
        private final JButton button;
        public SeatButtonListener( Seat seat,JButton button  ) {
            this.seat = seat;
            this.button = button;
        }

        @Override
        public void actionPerformed( ActionEvent e ) {
            String seatNumber =  seat.getSeatNumber();
            if (selectedSeats.contains( seatNumber)) {
                selectedSeats.remove( seatNumber);
                if (seat.isAccessible()) {
                    button.setBackground( ACCESSIBLE);
                    button.setForeground( WHITE);
                } 
                else if (seat.isVip()) {
                    button.setBackground(VIP);
                    button.setForeground( Color.BLACK);
                } 
                else {
                    button.setBackground( GREEN);
                 button.setForeground(Color.BLACK);
                }
            } 
            else {
                selectedSeats.add( seatNumber);
             button.setBackground(Color.YELLOW);
             button.setForeground( Color.BLACK);
            }
            updateSeatSummary();
        }
    }
    // =========================================================
    // UPDATE SEAT SUMMARY
    // =========================================================
    private void updateSeatSummary() {
        double total = calculateTotal();
        seatSummaryLabel.setText("Selected: "+ selectedSeats.size() + " seats | Total: R"  + " seats | Total: R"  + String.format( "%.2f",total));
    }
    // =========================================================
    // CALCULATE TOTAL
    // =========================================================
    private double calculateTotal() {
        double total = 0;
        for  ( String seatNumber :selectedSeats){
            Seat seat = selectedShowtime.getSeat(seatNumber);
           if (seat != null) {
                total += seat.getPrice();
            }
        }
        return total;
    }
    // =========================================================
    // PAYMENT PAGE
    // =========================================================
    private void showPaymentPage() {
        JPanel page = new JPanel( new GridBagLayout());
        page.setBackground(BACKGROUND);
        JPanel box =  new JPanel();
        box.setBackground(CARD);
        box.setBorder(  new EmptyBorder(30, 40, 30, 40  )  );
        box.setLayout( new BoxLayout(  box, BoxLayout.Y_AXIS ) );
        JLabel title =new JLabel("PAYMENT");
      title.setForeground(WHITE);
        title.setFont(new  Font("Arial", Font.BOLD,28));
         title.setAlignmentX(  Component.CENTER_ALIGNMENT );
        box.add(title);
        box.add( Box.createVerticalStrut(25) );
        JLabel bookingSummary = new JLabel(  "<html>" + "<b>Movie:</b> "+  selectedMovie.getTitle() + "<br>" + "<b>Date:</b> " + selectedShowtime .getDate() .format(dateFormatter)
                        + "<br>"  + "<b>Time:</b> " + selectedShowtime.getTime() + "<br>"  + "<b>Seats:</b> "  + String.join( ", ", selectedSeats )
                        + "<br>" + "<b>Total:</b> R" + String.format( "%.2f",  calculateTotal() ) + "</html>" );
        
        bookingSummary.setForeground(WHITE);
        bookingSummary.setAlignmentX( Component.CENTER_ALIGNMENT  );
        box.add(bookingSummary);
        box.add(Box.createVerticalStrut(25));
        JLabel paymentLabel =  new JLabel( "Payment Method");
        paymentLabel.setForeground(WHITE);
        paymentLabel.setAlignmentX(Component.CENTER_ALIGNMENT );
        box.add(paymentLabel);
        String[] paymentMethods = {  "Card","EFT", "Cash at Cinema" };
        JComboBox<String> paymentBox = new JComboBox<>( paymentMethods );
        paymentBox.setMaximumSize(new Dimension( 350, 40 ) );
        box.add(paymentBox);
        box.add(  Box.createVerticalStrut(20));
        JLabel cardLabel = new JLabel(  "Card Number");
        cardLabel.setForeground(WHITE);
        JTextField cardField =  new JTextField();
        cardField.setMaximumSize( new Dimension( 350,  40)  );
        JLabel cardHint =  new JLabel( "Enter 16 digits");
        cardHint.setForeground(GREY);
        box.add(cardLabel);
        box.add(cardField);
        box.add(Box.createVerticalStrut(15));
        box.add(cardHint);
        box.add(Box.createVerticalStrut(25));
        JButton payButton =  createButton(  "CONFIRM PAYMENT" );
        payButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        payButton.addActionListener(e -> {
            String method = (String)paymentBox .getSelectedItem();
            if ("Card".equals(method)) {
                String card =  cardField .getText()  .trim();
                if (!card.matches("[0-9]{16}"  )) {
                    showError( "Card number must contain exactly 16 digits.");
                     return;
                }
            }
            completeBooking(method);
        });
        box.add(payButton);
        page.add(box);
        setContent(page);
    }
    // =========================================================
    // COMPLETE BOOKING
    // =========================================================
    private void completeBooking( String paymentMethod ) {
        for ( String seatNumber : selectedSeats ) {
            if (!selectedShowtime .isSeatAvailable( seatNumber )) {
                showError("One of the selected seats has already been booked.");
                showSeatSelectionPage();
                return;
            }
        }

        selectedShowtime.bookSeats(  selectedSeats );
        String reference = "CMX-" + UUID.randomUUID() .toString() .substring( 0, 8 ) .toUpperCase();

        Booking booking = new Booking( reference, currentUser.getUsername(), currentCustomer,  selectedMovie.getTitle(), selectedShowtime.getDate(), selectedShowtime.getTime(), selectedSeats,
                        calculateTotal(), paymentMethod );

        bookings.add(booking);

        saveBookings();

        showTicketConfirmation(  booking );
    }

    // =========================================================
    // TICKET CONFIRMATION
    // =========================================================
    private void showTicketConfirmation( Booking booking ) {

        JPanel page = new JPanel( new GridBagLayout() );

        page.setBackground(BACKGROUND);

        JPanel ticket = new JPanel( new BorderLayout() );
        ticket.setBackground(new Color( 248, 248,  248 ));

        ticket.setBorder( BorderFactory.createCompoundBorder( BorderFactory.createLineBorder( GOLD,  3  ), new EmptyBorder( 25,  30,  25,  30 ) ) );

        JPanel header = new JPanel( new BorderLayout() );

        header.setOpaque(false);

        JLabel brand = new JLabel("CINEMAX TICKET", SwingConstants.CENTER );
        brand.setFont( new Font(  "Arial", Font.BOLD, 22 ));
        
        brand.setForeground(RED);

        header.add(brand, BorderLayout.CENTER );

        ticket.add( header, BorderLayout.NORTH );

        JPanel details = new JPanel( new GridLayout( 8,1,5,5));

        details.setOpaque(false);

        details.setBorder(new EmptyBorder(20,0,20,0));

        details.add( new JLabel("Reference: " + booking.getReference()));

        details.add(new JLabel( "Customer: " + booking .getCustomer() .getName() + " " + booking .getCustomer().getSurname()));

        details.add( new JLabel("Movie: " + booking.getMovieTitle()));

        details.add( new JLabel( "Date: " + booking .getDate() .format( dateFormatter)));
        
        details.add( new JLabel(  "Time: "  + booking.getTime()));

        details.add(new JLabel( "Seats: " + String.join(  ", ", booking.getSeats())));

        details.add( new JLabel("Total Paid: R" + String.format(  "%.2f",  booking.getTotalAmount())));

        details.add( new JLabel( "Payment Method: "  + booking  .getPaymentMethod()));
        
        ticket.add( details, BorderLayout.CENTER );
        JButton homeBtn = createButton("BACK TO HOME" );

        homeBtn.addActionListener(  e -> showHomePage());

        ticket.add( homeBtn, BorderLayout.SOUTH );
        page.add(ticket);
        setContent(page);
    }
    // =========================================================
    // MY BOOKINGS
    // =========================================================
    private void showBookingsPage() {

        JPanel page = new JPanel( new BorderLayout(15,15));

        page.setBackground(BACKGROUND);

        page.setBorder(new EmptyBorder( 25, 30, 25, 30));
     
        JLabel title = new JLabel(  "MY BOOKINGS", SwingConstants.CENTER  );
        title.setForeground(WHITE);
        title.setFont(new Font(  "Arial", Font.BOLD, 26));

        page.add( title,  BorderLayout.NORTH);

        String[] cols = {"Reference","Name","Movie" ,"Date","Time","Seats","Total"};
        
        DefaultTableModel model = new DefaultTableModel(cols,0);
   
        for ( Booking b :bookings){
            if ( currentUser == null ||!currentUser.getUsername().equalsIgnoreCase( b.getUsername())){
                continue;
            }
            model.addRow( new Object[]{b.getReference(), b.getCustomer().getName()+ " " + b.getCustomer().getSurname(), b.getMovieTitle(),
                            b.getDate().format( dateFormatter ),b.getTime(), String.join( ", ",  b.getSeats() ), "R"+ String.format( "%.2f", b.getTotalAmount() ) });
        }

        JTable table = new JTable(model);
        JScrollPane pane =  new JScrollPane(table);
        page.add( pane, BorderLayout.CENTER);
        setContent(page);
    }

    // =========================================================
    // CANCEL BOOKING
    // =========================================================
    private void showCancelBookingPage() {

        JPanel page =  new JPanel( new BorderLayout( 15, 15 ) );

        page.setBackground(BACKGROUND);

        page.setBorder(  new EmptyBorder(  25, 30, 25, 30 ) );

        JPanel headerArea = new JPanel();

        headerArea.setOpaque(false);

        headerArea.setLayout( new BoxLayout(  headerArea,  BoxLayout.Y_AXIS ) );
        JLabel title =  new JLabel( "CANCEL A BOOKING", SwingConstants.CENTER );

        title.setForeground(WHITE);

        title.setFont(new Font( "Arial", Font.BOLD, 26 ) );

        title.setAlignmentX( Component.CENTER_ALIGNMENT );
        JLabel info =
                new JLabel( "<html>"  + "<div style='text-align:center'>"  + "Only bookings on your own logged-in account are ever shown here."
                        + "<br>" + "Enter the Name and Surname used on the booking to verify it is yours,"   + "<br>"  + "then select it below to cancel." + "</div>" + "</html>",
                        SwingConstants.CENTER );

        info.setForeground(GREY);

        info.setAlignmentX(  Component.CENTER_ALIGNMENT );

        info.setBorder( new EmptyBorder( 8, 0, 15, 0  ) );
        headerArea.add(title);
        headerArea.add(info);

        JPanel formRow = new JPanel( new FlowLayout( FlowLayout.CENTER, 10, 0  ) );
        formRow.setOpaque(false);

        JLabel nameLbl = new JLabel("Name:");
        
        nameLbl.setForeground(WHITE);

        JTextField nameField = new JTextField();
        
        nameField.setPreferredSize( new Dimension( 150, 32 ));
        nameField.setForeground(WHITE);
        nameField.setBackground(CARD_LIGHT);
        nameField.setCaretColor(WHITE);

        JLabel surnameLbl = new JLabel("Surname:");
        surnameLbl.setForeground(WHITE);
        JTextField surnameField = new JTextField();

        surnameField.setPreferredSize(new Dimension( 150, 32 ) );

        surnameField.setForeground(WHITE);
        surnameField.setBackground(CARD_LIGHT);
        surnameField.setCaretColor(WHITE);

        JButton findButton = createButton( "FIND MY BOOKINGS" );
        formRow.add(nameLbl);
        formRow.add(nameField);
        formRow.add(surnameLbl);
        formRow.add(surnameField);
        formRow.add(findButton);

        headerArea.add(formRow);
        headerArea.add(  Box.createVerticalStrut(10) );
        page.add( headerArea, BorderLayout.NORTH);
        String[] cols = {"Reference", "Movie","Date", "Time","Seats", "Total" };

        DefaultTableModel model = new DefaultTableModel(cols,0 ) {
                    @Override
                    public boolean isCellEditable( int row, int col ) {
                        return false;
                    }
                };

        JTable table = new JTable(model);
        page.add(new JScrollPane(table), BorderLayout.CENTER);
        JButton cancelSelectedButton = createButton("CANCEL SELECTED BOOKING");

        cancelSelectedButton.setEnabled(false);

        page.add( cancelSelectedButton, BorderLayout.SOUTH );
        ArrayList<Booking> results = new ArrayList<>();
        findButton.addActionListener(e -> {
            
            String name = nameField .getText() .trim();
            String surname = surnameField.getText().trim();
            
            if (name.isEmpty() || surname.isEmpty() ) {
                showError( "Please enter both your name and surname to find your bookings.");
                return;
            }
            model.setRowCount(0);
            results.clear();
            for (Booking b :bookings) {
                boolean ownAccount = currentUser != null &&currentUser.getUsername() .equalsIgnoreCase( b.getUsername());
                boolean identityMatches = b.getCustomer() .getName() .equalsIgnoreCase( name) && b.getCustomer().getSurname() .equalsIgnoreCase( surname);

                if ( ownAccount && identityMatches) {
                    results.add(b);
                    model.addRow(new Object[]{b.getReference(), b.getMovieTitle(),  b.getDate() .format( dateFormatter ),  b.getTime(), String.join(  ", ", b.getSeats() ),
                                    "R" + String.format( "%.2f",  b.getTotalAmount() )}
                    );
                }
            }
            cancelSelectedButton.setEnabled( !results.isEmpty() );
            if (results.isEmpty()) {
                showError("No bookings on your account match that name and surname." );
            }
        });
        cancelSelectedButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                showError("Please select a booking from the list first." );
                return;
            }
            Booking toCancel = results.get(row);
            int confirm =  JOptionPane.showConfirmDialog( this, "Cancel booking " + toCancel.getReference() + " for "  + toCancel.getMovieTitle() + "?", "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
            if (confirm!= JOptionPane.YES_OPTION ) {
                return;
            }
            bookings.remove( toCancel);
            saveBookings();
            for ( Movie m :movies ) {
                if ( m.getTitle().equalsIgnoreCase( toCancel.getMovieTitle())) {
                    Showtime st = m.getOrCreateShowtime( toCancel.getDate(),toCancel.getTime());
                    st.unbookSeats( toCancel.getSeats() );
                }
            }
            JOptionPane.showMessageDialog(this, "Booking " + toCancel.getReference() + " has been cancelled.");
            showHomePage();
        });
        setContent(page);
    }
    // =========================================================
    // CREATE BUTTON
    // =========================================================
    private JButton createButton(String text) {

        JButton btn = new JButton(text);
        btn.setBackground(GOLD);
        btn.setForeground(Color.BLACK );
        btn.setFont(new Font("Arial",Font.BOLD,13));
        btn.setFocusPainted(false);
        return btn;
    }
    // =========================================================
    // ERROR
    // =========================================================
    private void showError(String msg ) {
        JOptionPane.showMessageDialog(this,msg,"Error",JOptionPane.ERROR_MESSAGE);
    }
    // =========================================================
    // SET CONTENT
    // =========================================================
    private void setContent(JPanel panel) {
        contentPanel.removeAll();
        contentPanel.add( panel,BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    // =========================================================
    // LOAD BOOKINGS
    // =========================================================
    @SuppressWarnings("unchecked")
    private void loadBookings() {
        File file = new File(BOOKING_FILE);
        if (!file.exists()) {
            return;
        }
        try ( ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            bookings =(ArrayList<Booking>) ois.readObject();
        } catch (Exception e) {
            bookings = new ArrayList<>();
        }
    }
    // =========================================================
    // SAVE BOOKINGS
    // =========================================================
    private void saveBookings() {

        try (  ObjectOutputStream oos =new ObjectOutputStream(new FileOutputStream(BOOKING_FILE ) ) ) {

            oos.writeObject(bookings);

        } catch (IOException e) {
        }
    }
    // =========================================================
    // RESTORE BOOKED SEATS
    // =========================================================
    private void restoreBookedSeats() {
        for (Booking b :  bookings) {
 for  (Movie m : movies ) {
    if ( m.getTitle() .equalsIgnoreCase( b.getMovieTitle() )
                ) {

                    Showtime st = m.getOrCreateShowtime(b.getDate(),  b.getTime()  );
                    st.bookSeats( b.getSeats()  );
                }
            }
        }
    }

    // =========================================================
    // MAIN
    // =========================================================
    public static void main(String[] args ) {
 SwingUtilities.invokeLater( () -> { 
     new MovieBooking1().setVisible(true);
                });
    }
}
// =============================================================
// MOVIE CLASS
// =============================================================
class Movie implements Serializable {

    private final String title;
    private final String genre;
    private final int duration;
    private final String description;
    private final String posterPath;
    private final ArrayList<Showtime> showtimes;
    
    public Movie( String title,  String genre, int duration, String description,String posterPath ) {
        this.title = title;
        this.genre = genre;
        this.duration = duration;
        this.description = description;
        this.posterPath = posterPath;
        this.showtimes =
        new ArrayList<>();
    }
    public String getTitle() {
        return title;
    }
    public String getGenre() {
        return genre;
    }
    public int getDuration() {
        return duration;
    }
    public String getDescription() {
        return description;
    }
    public String getPosterPath() {
        return posterPath;
    }
    public Showtime getOrCreateShowtime(LocalDate date,String time) {
        for (Showtime st : showtimes) {
            if ( st.getDate().equals(date) && st.getTime() .equals(time) ) {
                return st;
            }
        }
        Showtime newSt = new Showtime( date, time  );
       showtimes.add(newSt);
        return newSt;
    }
}
// =============================================================
// SHOWTIME CLASS
// =============================================================
class Showtime implements Serializable {
    private final LocalDate date;
    private final String time;
    private final ArrayList<Seat> seats;
    public Showtime(LocalDate date,String time ) {
     this.date = date;
        this.time = time;
       this.seats = new ArrayList<>();
       initializeSeats();
    }
    private void initializeSeats() {
        String[] rows = { "A", "B", "C","D","E"  };
        String backRow =rows[rows.length - 1];
       int seatsPerRow = 10;
        for ( String row : rows ) {
            for ( int i = 1;  i <= seatsPerRow;  i++ ) {
                boolean isVip = row.equals("D") || row.equals("E");
                double price = isVip ? 100.0 : 60.0;
                boolean isAccessible =row.equals(backRow)&&  ( i == 1 ||  i == seatsPerRow  );
                if (isAccessible) {
                    price = 60.0;
                }
                seats.add( new Seat( row + i, isVip && !isAccessible, isAccessible, price ) );
            }
        }
    }
    public LocalDate getDate() {
        return date;
    }
    public String getTime() {
        return time;
    }
    public ArrayList<Seat> getSeats() {
        return seats;
    }
    public Seat getSeat( String seatNumber) {
        for (Seat s : seats ) {
            if (s.getSeatNumber() .equalsIgnoreCase( seatNumber ) ) {
              return s;
            }
        }
        return null;
    }
    public boolean isSeatAvailable( String seatNumber) {
        Seat s = getSeat( seatNumber  );
        return s != null && !s.isBooked();
    }
    public void bookSeats( ArrayList<String> seatNumbers ) {
        for (String num :seatNumbers) {
            Seat s =getSeat(num);
            if (s != null) {
                s.setBooked(true);
            }
        }
    }

    public void unbookSeats(ArrayList<String> seatNumbers  ) {
        for (String num : seatNumbers ) {
            Seat s = getSeat(num);
            if (s != null) {
                s.setBooked(false);
            }
        }
    }
}
// =============================================================
// SEAT CLASS
// =============================================================
class Seat implements Serializable {
    private final String seatNumber;
    private final boolean isVip;
    private final boolean isAccessible;
    private final double price;
    private boolean booked;
    public Seat(String seatNumber,boolean isVip, boolean isAccessible, double price ) {
        this.seatNumber = seatNumber;
        this.isVip = isVip;
        this.isAccessible = isAccessible;
        this.price = price;
        this.booked = false;
    }
    public String getSeatNumber() {
        return seatNumber;
    }
    public boolean isVip() {
        return isVip;
    }
    public boolean isAccessible() {
        return isAccessible;
    }
    public double getPrice() {
        return price;
    }
    public boolean isBooked() {
        return booked;
    }
    public void setBooked(boolean booked) {
        this.booked = booked;
    }
}
// =============================================================
// CUSTOMER CLASS
// =============================================================
class Customer implements Serializable {
    private final String name;
    private final String surname;
    private final String phone;
    private final String email;
    public Customer( String name, String surname,String phone,  String email  ) {
        this.name = name;
        this.surname = surname;
        this.phone = phone;
        this.email = email;
    }
    public String getName() {
        return name;
    }
    public String getSurname() {
        return surname;
    }
    public String getPhone() {
        return phone;
    }
    public String getEmail() {
        return email;
    }
}
// =============================================================
// USER CLASS
// =============================================================
class User implements Serializable {

    private final String username;
    private final String passwordHash;
    private final String name;
    private final String surname;
    public User( String username,String passwordHash, String name, String surname ) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.name = name;
        this.surname = surname;
    }
    public String getUsername() {
        return username;
    }
    public String getPasswordHash() {
        return passwordHash;
    }
    public String getName() {
        return name;
    }
    public String getSurname() {
        return surname;
    }
}
// =============================================================
// BOOKING CLASS
// =============================================================
class Booking implements Serializable {
    private final String reference;
    private final String username;
    private final Customer customer;
    private final String movieTitle;
    private final LocalDate date;
    private final String time;
    private final ArrayList<String> seats;
    private final double totalAmount;
    private final String paymentMethod;
    public Booking(String reference , String username, Customer customer, String movieTitle, LocalDate date, String time, ArrayList<String> seats, double totalAmount,  String paymentMethod ) {
        this.reference = reference;
        this.username = username;
        this.customer = customer;
        this.movieTitle = movieTitle;
        this.date = date;
        this.time = time;
        this.seats =new ArrayList<>(seats  );
        this.totalAmount = totalAmount;
        this.paymentMethod =paymentMethod;
    }
    public String getReference() {
        return reference;
    }
    public String getUsername() {
        return username;
    }
    public Customer getCustomer() {
        return customer;
    }
    public String getMovieTitle() {
        return movieTitle;
    }
    public LocalDate getDate() {
        return date;
    }
    public String getTime() {
        return time;
    }
    public ArrayList<String> getSeats() {
        return seats;
    }
    public double getTotalAmount() {
        return totalAmount;
    }
    public String getPaymentMethod() {
        return paymentMethod;
    }
}
