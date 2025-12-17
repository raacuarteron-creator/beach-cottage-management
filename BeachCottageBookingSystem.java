import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class BeachCottageBookingSystem {
    private static final String DB_URL = "jdbc:sqlite:beach_cottage.db";
    private static Connection connection = null;
    private static final Scanner scanner = new Scanner(System.in);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static User currentUser = null;
    
    static class User {
        private int id;
        private String username;
        private String password;
        private String email;
        private String phone;
        private String role;
        private String fullName;
        
        public User() {}
        
        public User(String username, String password, String email, String phone, String fullName, String role) {
            this.username = username;
            this.password = password;
            this.email = email;
            this.phone = phone;
            this.fullName = fullName;
            this.role = role;
        }
        
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        
        public boolean isAdmin() { return "ADMIN".equals(role); }
    }
    
    static class Cottage {
        private int id;
        private String name;
        private String type;
        private int capacity;
        private double pricePerNight;
        private boolean isAvailable;
        private boolean beachView;
        private boolean hasKitchen;
        private boolean hasWifi;
        
        public Cottage() {}
        
        public Cottage(String name, String type, int capacity, double pricePerNight,
                      boolean beachView, boolean hasKitchen, boolean hasWifi) {
            this.name = name;
            this.type = type;
            this.capacity = capacity;
            this.pricePerNight = pricePerNight;
            this.beachView = beachView;
            this.hasKitchen = hasKitchen;
            this.hasWifi = hasWifi;
            this.isAvailable = true;
        }
        
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public int getCapacity() { return capacity; }
        public void setCapacity(int capacity) { this.capacity = capacity; }
        public double getPricePerNight() { return pricePerNight; }
        public void setPricePerNight(double pricePerNight) { this.pricePerNight = pricePerNight; }
        public boolean isAvailable() { return isAvailable; }
        public void setAvailable(boolean available) { isAvailable = available; }
        public boolean hasBeachView() { return beachView; }
        public void setBeachView(boolean beachView) { this.beachView = beachView; }
        public boolean hasKitchen() { return hasKitchen; }
        public void setHasKitchen(boolean hasKitchen) { this.hasKitchen = hasKitchen; }
        public boolean hasWifi() { return hasWifi; }
        public void setHasWifi(boolean hasWifi) { this.hasWifi = hasWifi; }
        
        @Override
        public String toString() {
            return String.format("ID: %d | %s | Type: %s | Capacity: %d | Price/night: $%.2f | Available: %s\n" +
                               "Amenities: %s%s%s",
                    id, name, type, capacity, pricePerNight,
                    isAvailable ? "Yes" : "No",
                    beachView ? "Beach View " : "",
                    hasKitchen ? "Kitchen " : "",
                    hasWifi ? "WiFi" : "");
        }
    }
    
    static class Booking {
        private int id;
        private int cottageId;
        private int userId;
        private String guestName;
        private String guestEmail;
        private String guestPhone;
        private LocalDate checkInDate;
        private LocalDate checkOutDate;
        private int numberOfGuests;
        private double totalPrice;
        private String status;
        private LocalDate bookingDate;
        
        public Booking() {}
        
        public Booking(int cottageId, int userId, String guestName, String guestEmail, String guestPhone,
                      LocalDate checkInDate, LocalDate checkOutDate, int numberOfGuests) {
            this.cottageId = cottageId;
            this.userId = userId;
            this.guestName = guestName;
            this.guestEmail = guestEmail;
            this.guestPhone = guestPhone;
            this.checkInDate = checkInDate;
            this.checkOutDate = checkOutDate;
            this.numberOfGuests = numberOfGuests;
            this.status = "CONFIRMED";
            this.bookingDate = LocalDate.now();
        }
        
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public int getCottageId() { return cottageId; }
        public void setCottageId(int cottageId) { this.cottageId = cottageId; }
        public int getUserId() { return userId; }
        public void setUserId(int userId) { this.userId = userId; }
        public String getGuestName() { return guestName; }
        public void setGuestName(String guestName) { this.guestName = guestName; }
        public String getGuestEmail() { return guestEmail; }
        public void setGuestEmail(String guestEmail) { this.guestEmail = guestEmail; }
        public String getGuestPhone() { return guestPhone; }
        public void setGuestPhone(String guestPhone) { this.guestPhone = guestPhone; }
        public LocalDate getCheckInDate() { return checkInDate; }
        public void setCheckInDate(LocalDate checkInDate) { this.checkInDate = checkInDate; }
        public LocalDate getCheckOutDate() { return checkOutDate; }
        public void setCheckOutDate(LocalDate checkOutDate) { this.checkOutDate = checkOutDate; }
        public int getNumberOfGuests() { return numberOfGuests; }
        public void setNumberOfGuests(int numberOfGuests) { this.numberOfGuests = numberOfGuests; }
        public double getTotalPrice() { return totalPrice; }
        public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public LocalDate getBookingDate() { return bookingDate; }
        public void setBookingDate(LocalDate bookingDate) { this.bookingDate = bookingDate; }
        
        public long getNumberOfNights() {
            return java.time.temporal.ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        }
        
        @Override
        public String toString() {
            return String.format("Booking ID: %d\nCottage ID: %d\nGuest: %s (%s, %s)\n" +
                               "Dates: %s to %s (%d nights)\nGuests: %d\nTotal: $%.2f\nStatus: %s\nBooked on: %s",
                    id, cottageId, guestName, guestEmail, guestPhone,
                    checkInDate, checkOutDate, getNumberOfNights(),
                    numberOfGuests, totalPrice, status, bookingDate);
        }
    }
    
    private static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL);
        }
        return connection;
    }
    
    private static void initializeDatabase() {
        String[] createTables = {
            "CREATE TABLE IF NOT EXISTS users (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "username TEXT UNIQUE NOT NULL," +
            "password TEXT NOT NULL," +
            "email TEXT NOT NULL," +
            "phone TEXT," +
            "full_name TEXT NOT NULL," +
            "role TEXT NOT NULL DEFAULT 'USER'," +
            "created_at TEXT DEFAULT CURRENT_DATE)",
            
            "CREATE TABLE IF NOT EXISTS cottages (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "name TEXT NOT NULL," +
            "type TEXT NOT NULL," +
            "capacity INTEGER NOT NULL," +
            "price_per_night REAL NOT NULL," +
            "is_available BOOLEAN DEFAULT 1," +
            "beach_view BOOLEAN DEFAULT 0," +
            "has_kitchen BOOLEAN DEFAULT 0," +
            "has_wifi BOOLEAN DEFAULT 0)",
            
            "CREATE TABLE IF NOT EXISTS bookings (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "cottage_id INTEGER NOT NULL," +
            "user_id INTEGER NOT NULL," +
            "guest_name TEXT NOT NULL," +
            "guest_email TEXT NOT NULL," +
            "guest_phone TEXT NOT NULL," +
            "check_in_date TEXT NOT NULL," +
            "check_out_date TEXT NOT NULL," +
            "number_of_guests INTEGER NOT NULL," +
            "total_price REAL NOT NULL," +
            "status TEXT DEFAULT 'CONFIRMED'," +
            "booking_date TEXT DEFAULT CURRENT_DATE," +
            "FOREIGN KEY (cottage_id) REFERENCES cottages(id)," +
            "FOREIGN KEY (user_id) REFERENCES users(id))"
        };
        
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            for (String sql : createTables) {
                stmt.execute(sql);
            }
            
            String checkAdmin = "SELECT COUNT(*) FROM users WHERE username = 'admin'";
            ResultSet rs = stmt.executeQuery(checkAdmin);
            if (rs.next() && rs.getInt(1) == 0) {
                String insertAdmin = "INSERT INTO users (username, password, email, phone, full_name, role) " +
                                   "VALUES ('admin', 'admin123', 'admin@beachcottage.com', '1234567890', 'Administrator', 'ADMIN')";
                stmt.executeUpdate(insertAdmin);
            }
            
            String checkCottages = "SELECT COUNT(*) FROM cottages";
            rs = stmt.executeQuery(checkCottages);
            if (rs.next() && rs.getInt(1) == 0) {
                String insertCottages = "INSERT OR IGNORE INTO cottages (name, type, capacity, price_per_night, " +
                                      "beach_view, has_kitchen, has_wifi) VALUES " +
                                      "('Seaside Breeze', 'STANDARD', 4, 120.00, 1, 1, 1)," +
                                      "('Ocean View Villa', 'DELUXE', 6, 220.00, 1, 1, 1)," +
                                      "('Palm Cottage', 'STANDARD', 3, 95.00, 0, 1, 1)," +
                                      "('Beachfront Paradise', 'PREMIUM', 8, 350.00, 1, 1, 1)," +
                                      "('Sunset Retreat', 'DELUXE', 5, 180.00, 1, 1, 1)," +
                                      "('Cozy Cove', 'ECONOMY', 2, 65.00, 0, 0, 1)";
                stmt.executeUpdate(insertCottages);
            }
            
        } catch (SQLException e) {
            System.out.println("Error initializing database: " + e.getMessage());
        }
    }
    
    private static void register() {
        System.out.println("\n=== REGISTER ===");
        System.out.print("Username: ");
        String username = scanner.nextLine();
        
        System.out.print("Password: ");
        String password = scanner.nextLine();
        
        System.out.print("Full Name: ");
        String fullName = scanner.nextLine();
        
        System.out.print("Email: ");
        String email = scanner.nextLine();
        
        System.out.print("Phone: ");
        String phone = scanner.nextLine();
        
        String sql = "INSERT INTO users (username, password, email, phone, full_name, role) VALUES (?, ?, ?, ?, ?, 'USER')";
        
        try (Connection conn = getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, email);
            pstmt.setString(4, phone);
            pstmt.setString(5, fullName);
            
            pstmt.executeUpdate();
            System.out.println("Registration successful! You can now login.");
            
        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE constraint failed")) {
                System.out.println("Username already exists!");
            } else {
                System.out.println("Registration failed: " + e.getMessage());
            }
        }
    }
    
    private static boolean login() {
        System.out.println("\n=== LOGIN ===");
        System.out.print("Username: ");
        String username = scanner.nextLine();
        
        System.out.print("Password: ");
        String password = scanner.nextLine();
        
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        
        try (Connection conn = getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                currentUser = new User();
                currentUser.setId(rs.getInt("id"));
                currentUser.setUsername(rs.getString("username"));
                currentUser.setPassword(rs.getString("password"));
                currentUser.setEmail(rs.getString("email"));
                currentUser.setPhone(rs.getString("phone"));
                currentUser.setFullName(rs.getString("full_name"));
                currentUser.setRole(rs.getString("role"));
                
                System.out.println("Welcome, " + currentUser.getFullName() + "!");
                System.out.println("Role: " + currentUser.getRole());
                return true;
            } else {
                System.out.println("Invalid username or password!");
                return false;
            }
            
        } catch (SQLException e) {
            System.out.println("Login error: " + e.getMessage());
            return false;
        }
    }
    
    private static void logout() {
        currentUser = null;
        System.out.println("Logged out successfully!");
    }
    
    private static void changePassword() {
        System.out.println("\n=== CHANGE PASSWORD ===");
        System.out.print("Current Password: ");
        String currentPass = scanner.nextLine();
        
        System.out.print("New Password: ");
        String newPass = scanner.nextLine();
        
        System.out.print("Confirm New Password: ");
        String confirmPass = scanner.nextLine();
        
        if (!newPass.equals(confirmPass)) {
            System.out.println("New passwords don't match!");
            return;
        }
        
        String sql = "UPDATE users SET password = ? WHERE id = ? AND password = ?";
        
        try (Connection conn = getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, newPass);
            pstmt.setInt(2, currentUser.getId());
            pstmt.setString(3, currentPass);
            
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Password changed successfully!");
            } else {
                System.out.println("Current password is incorrect!");
            }
            
        } catch (SQLException e) {
            System.out.println("Error changing password: " + e.getMessage());
        }
    }
    
    private static void createCottage() {
        if (!currentUser.isAdmin()) {
            System.out.println("Access denied! Admin only.");
            return;
        }
        
        System.out.println("\n=== ADD NEW COTTAGE ===");
        System.out.print("Cottage Name: ");
        String name = scanner.nextLine();
        
        System.out.print("Type (STANDARD/DELUXE/PREMIUM/ECONOMY): ");
        String type = scanner.nextLine().toUpperCase();
        
        System.out.print("Capacity: ");
        int capacity = Integer.parseInt(scanner.nextLine());
        
        System.out.print("Price per night: ");
        double price = Double.parseDouble(scanner.nextLine());
        
        System.out.print("Has beach view? (y/n): ");
        boolean beachView = scanner.nextLine().equalsIgnoreCase("y");
        
        System.out.print("Has kitchen? (y/n): ");
        boolean kitchen = scanner.nextLine().equalsIgnoreCase("y");
        
        System.out.print("Has WiFi? (y/n): ");
        boolean wifi = scanner.nextLine().equalsIgnoreCase("y");
        
        String sql = "INSERT INTO cottages (name, type, capacity, price_per_night, " +
                    "beach_view, has_kitchen, has_wifi) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, name);
            pstmt.setString(2, type);
            pstmt.setInt(3, capacity);
            pstmt.setDouble(4, price);
            pstmt.setBoolean(5, beachView);
            pstmt.setBoolean(6, kitchen);
            pstmt.setBoolean(7, wifi);
            
            pstmt.executeUpdate();
            System.out.println("Cottage added successfully!");
        } catch (SQLException e) {
            System.out.println("Error adding cottage: " + e.getMessage());
        }
    }
    
    private static void readCottages() {
        System.out.println("\n=== ALL COTTAGES ===");
        String sql = "SELECT * FROM cottages ORDER BY name";
        
        try (Connection conn = getConnection(); 
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            boolean hasResults = false;
            while (rs.next()) {
                hasResults = true;
                Cottage cottage = new Cottage();
                cottage.setId(rs.getInt("id"));
                cottage.setName(rs.getString("name"));
                cottage.setType(rs.getString("type"));
                cottage.setCapacity(rs.getInt("capacity"));
                cottage.setPricePerNight(rs.getDouble("price_per_night"));
                cottage.setAvailable(rs.getBoolean("is_available"));
                cottage.setBeachView(rs.getBoolean("beach_view"));
                cottage.setHasKitchen(rs.getBoolean("has_kitchen"));
                cottage.setHasWifi(rs.getBoolean("has_wifi"));
                
                System.out.println(cottage);
                System.out.println("─".repeat(50));
            }
            
            if (!hasResults) {
                System.out.println("No cottages found.");
            }
        } catch (SQLException e) {
            System.out.println("Error reading cottages: " + e.getMessage());
        }
    }
    
    private static void updateCottage() {
        if (!currentUser.isAdmin()) {
            System.out.println("Access denied! Admin only.");
            return;
        }
        
        System.out.println("\n=== UPDATE COTTAGE ===");
        System.out.print("Enter Cottage ID to update: ");
        int id = Integer.parseInt(scanner.nextLine());
        
        Cottage cottage = getCottageById(id);
        if (cottage == null) {
            System.out.println("Cottage not found!");
            return;
        }
        
        System.out.println("\nCurrent details:");
        System.out.println(cottage);
        
        System.out.println("\nEnter new details (press Enter to keep current value):");
        
        System.out.print("Name [" + cottage.getName() + "]: ");
        String name = scanner.nextLine();
        if (name.isEmpty()) name = cottage.getName();
        
        System.out.print("Type [" + cottage.getType() + "]: ");
        String type = scanner.nextLine();
        if (type.isEmpty()) type = cottage.getType();
        
        System.out.print("Capacity [" + cottage.getCapacity() + "]: ");
        String capacityStr = scanner.nextLine();
        int capacity = capacityStr.isEmpty() ? cottage.getCapacity() : Integer.parseInt(capacityStr);
        
        System.out.print("Price per night [" + cottage.getPricePerNight() + "]: ");
        String priceStr = scanner.nextLine();
        double price = priceStr.isEmpty() ? cottage.getPricePerNight() : Double.parseDouble(priceStr);
        
        System.out.print("Available (y/n) [" + (cottage.isAvailable() ? "y" : "n") + "]: ");
        String availableStr = scanner.nextLine();
        boolean available = availableStr.isEmpty() ? cottage.isAvailable() : availableStr.equalsIgnoreCase("y");
        
        String sql = "UPDATE cottages SET name = ?, type = ?, capacity = ?, " +
                    "price_per_night = ?, is_available = ? WHERE id = ?";
        
        try (Connection conn = getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, name);
            pstmt.setString(2, type);
            pstmt.setInt(3, capacity);
            pstmt.setDouble(4, price);
            pstmt.setBoolean(5, available);
            pstmt.setInt(6, id);
            
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Cottage updated successfully!");
            } else {
                System.out.println("Failed to update cottage.");
            }
        } catch (SQLException e) {
            System.out.println("Error updating cottage: " + e.getMessage());
        }
    }
    
    private static void deleteCottage() {
        if (!currentUser.isAdmin()) {
            System.out.println("Access denied! Admin only.");
            return;
        }
        
        System.out.println("\n=== DELETE COTTAGE ===");
        System.out.print("Enter Cottage ID to delete: ");
        int id = Integer.parseInt(scanner.nextLine());
        
        String checkBookings = "SELECT COUNT(*) FROM bookings WHERE cottage_id = ? AND status = 'CONFIRMED'";
        try (Connection conn = getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(checkBookings)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                System.out.println("Cannot delete cottage with active bookings!");
                return;
            }
            
            String sql = "DELETE FROM cottages WHERE id = ?";
            try (PreparedStatement pstmt2 = conn.prepareStatement(sql)) {
                pstmt2.setInt(1, id);
                int rows = pstmt2.executeUpdate();
                if (rows > 0) {
                    System.out.println("Cottage deleted successfully!");
                } else {
                    System.out.println("Cottage not found!");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error deleting cottage: " + e.getMessage());
        }
    }
    
    private static Cottage getCottageById(int id) {
        String sql = "SELECT * FROM cottages WHERE id = ?";
        try (Connection conn = getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Cottage cottage = new Cottage();
                cottage.setId(rs.getInt("id"));
                cottage.setName(rs.getString("name"));
                cottage.setType(rs.getString("type"));
                cottage.setCapacity(rs.getInt("capacity"));
                cottage.setPricePerNight(rs.getDouble("price_per_night"));
                cottage.setAvailable(rs.getBoolean("is_available"));
                cottage.setBeachView(rs.getBoolean("beach_view"));
                cottage.setHasKitchen(rs.getBoolean("has_kitchen"));
                cottage.setHasWifi(rs.getBoolean("has_wifi"));
                return cottage;
            }
        } catch (SQLException e) {
            System.out.println("Error fetching cottage: " + e.getMessage());
        }
        return null;
    }
    
    private static void createBooking() {
        System.out.println("\n=== CREATE NEW BOOKING ===");
        
        System.out.println("\nAvailable Cottages:");
        String sql = "SELECT * FROM cottages WHERE is_available = 1 ORDER BY name";
        try (Connection conn = getConnection(); 
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            boolean hasAvailable = false;
            while (rs.next()) {
                hasAvailable = true;
                System.out.printf("ID: %d | %s | Type: %s | Capacity: %d | Price: $%.2f\n",
                        rs.getInt("id"), rs.getString("name"), rs.getString("type"),
                        rs.getInt("capacity"), rs.getDouble("price_per_night"));
            }
            
            if (!hasAvailable) {
                System.out.println("No available cottages at the moment.");
                return;
            }
            
            System.out.print("\nSelect Cottage ID: ");
            int cottageId = Integer.parseInt(scanner.nextLine());
            
            Cottage cottage = getCottageById(cottageId);
            if (cottage == null || !cottage.isAvailable()) {
                System.out.println("Cottage not available!");
                return;
            }
            
            System.out.print("Guest Name: ");
            String name = scanner.nextLine();
            
            System.out.print("Guest Email: ");
            String email = scanner.nextLine();
            
            System.out.print("Guest Phone: ");
            String phone = scanner.nextLine();
            
            System.out.print("Check-in Date (YYYY-MM-DD): ");
            LocalDate checkIn = LocalDate.parse(scanner.nextLine(), DATE_FORMATTER);
            
            System.out.print("Check-out Date (YYYY-MM-DD): ");
            LocalDate checkOut = LocalDate.parse(scanner.nextLine(), DATE_FORMATTER);
            
            if (checkOut.isBefore(checkIn) || checkOut.isEqual(checkIn)) {
                System.out.println("Check-out date must be after check-in date!");
                return;
            }
            
            System.out.print("Number of Guests: ");
            int guests = Integer.parseInt(scanner.nextLine());
            
            if (guests > cottage.getCapacity()) {
                System.out.println("Number of guests exceeds cottage capacity!");
                return;
            }
            
            String checkConflict = "SELECT COUNT(*) FROM bookings WHERE cottage_id = ? AND status = 'CONFIRMED' " +
                                  "AND ((check_in_date <= ? AND check_out_date > ?) OR " +
                                  "(check_in_date < ? AND check_out_date >= ?))";
            
            try (PreparedStatement pstmt = conn.prepareStatement(checkConflict)) {
                pstmt.setInt(1, cottageId);
                pstmt.setString(2, checkOut.toString());
                pstmt.setString(3, checkIn.toString());
                pstmt.setString(4, checkOut.toString());
                pstmt.setString(5, checkIn.toString());
                
                ResultSet conflictRs = pstmt.executeQuery();
                if (conflictRs.next() && conflictRs.getInt(1) > 0) {
                    System.out.println("Cottage already booked for selected dates!");
                    return;
                }
            }
            
            long nights = java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
            double totalPrice = nights * cottage.getPricePerNight();
            
            System.out.printf("\nBooking Summary:\nCottage: %s\nDates: %s to %s (%d nights)\n" +
                             "Guests: %d\nTotal Price: $%.2f\n", 
                             cottage.getName(), checkIn, checkOut, nights, guests, totalPrice);
            
            System.out.print("\nConfirm booking? (y/n): ");
            if (!scanner.nextLine().equalsIgnoreCase("y")) {
                System.out.println("Booking cancelled.");
                return;
            }
            
            String insertSQL = "INSERT INTO bookings (cottage_id, user_id, guest_name, guest_email, guest_phone, " +
                             "check_in_date, check_out_date, number_of_guests, total_price) " +
                             "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            
            try (PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
                pstmt.setInt(1, cottageId);
                pstmt.setInt(2, currentUser.getId());
                pstmt.setString(3, name);
                pstmt.setString(4, email);
                pstmt.setString(5, phone);
                pstmt.setString(6, checkIn.toString());
                pstmt.setString(7, checkOut.toString());
                pstmt.setInt(8, guests);
                pstmt.setDouble(9, totalPrice);
                
                pstmt.executeUpdate();
                System.out.println("Booking created successfully! Booking ID: " + getLastInsertId(conn));
            }
            
        } catch (SQLException | DateTimeParseException e) {
            System.out.println("Error creating booking: " + e.getMessage());
        }
    }
    
    private static void readBookings() {
        System.out.println("\n=== BOOKINGS ===");
        
        String sql;
        if (currentUser.isAdmin()) {
            System.out.println("1. View all bookings");
            System.out.println("2. View confirmed bookings");
            System.out.println("3. Search by guest name");
            System.out.print("Choose option: ");
            int choice = Integer.parseInt(scanner.nextLine());
            
            switch (choice) {
                case 1:
                    sql = "SELECT b.*, c.name as cottage_name, u.username as user_username " +
                         "FROM bookings b " +
                         "JOIN cottages c ON b.cottage_id = c.id " +
                         "JOIN users u ON b.user_id = u.id " +
                         "ORDER BY b.booking_date DESC";
                    break;
                case 2:
                    sql = "SELECT b.*, c.name as cottage_name, u.username as user_username " +
                         "FROM bookings b " +
                         "JOIN cottages c ON b.cottage_id = c.id " +
                         "JOIN users u ON b.user_id = u.id " +
                         "WHERE b.status = 'CONFIRMED' ORDER BY b.check_in_date";
                    break;
                case 3:
                    System.out.print("Enter guest name to search: ");
                    String guestName = scanner.nextLine();
                    sql = "SELECT b.*, c.name as cottage_name, u.username as user_username " +
                         "FROM bookings b " +
                         "JOIN cottages c ON b.cottage_id = c.id " +
                         "JOIN users u ON b.user_id = u.id " +
                         "WHERE b.guest_name LIKE '%" + guestName + "%' ORDER BY b.booking_date DESC";
                    break;
                default:
                    System.out.println("Invalid option!");
                    return;
            }
        } else {
            sql = "SELECT b.*, c.name as cottage_name " +
                 "FROM bookings b " +
                 "JOIN cottages c ON b.cottage_id = c.id " +
                 "WHERE b.user_id = " + currentUser.getId() + " ORDER BY b.booking_date DESC";
        }
        
        try (Connection conn = getConnection(); 
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            boolean hasResults = false;
            while (rs.next()) {
                hasResults = true;
                Booking booking = new Booking();
                booking.setId(rs.getInt("id"));
                booking.setCottageId(rs.getInt("cottage_id"));
                booking.setUserId(rs.getInt("user_id"));
                booking.setGuestName(rs.getString("guest_name"));
                booking.setGuestEmail(rs.getString("guest_email"));
                booking.setGuestPhone(rs.getString("guest_phone"));
                booking.setCheckInDate(LocalDate.parse(rs.getString("check_in_date")));
                booking.setCheckOutDate(LocalDate.parse(rs.getString("check_out_date")));
                booking.setNumberOfGuests(rs.getInt("number_of_guests"));
                booking.setTotalPrice(rs.getDouble("total_price"));
                booking.setStatus(rs.getString("status"));
                booking.setBookingDate(LocalDate.parse(rs.getString("booking_date")));
                
                System.out.println("\n" + booking);
                System.out.println("Cottage: " + rs.getString("cottage_name"));
                if (currentUser.isAdmin()) {
                    System.out.println("Booked by: " + rs.getString("user_username"));
                }
                System.out.println("─".repeat(50));
            }
            
            if (!hasResults) {
                System.out.println("No bookings found.");
            }
        } catch (SQLException e) {
            System.out.println("Error reading bookings: " + e.getMessage());
        }
    }
    
    private static void updateBooking() {
        System.out.println("\n=== UPDATE BOOKING ===");
        System.out.print("Enter Booking ID to update: ");
        int id = Integer.parseInt(scanner.nextLine());
        
        Booking booking = getBookingById(id);
        if (booking == null) {
            System.out.println("Booking not found!");
            return;
        }
        
        if (!currentUser.isAdmin() && booking.getUserId() != currentUser.getId()) {
            System.out.println("You can only update your own bookings!");
            return;
        }
        
        System.out.println("\nCurrent booking details:");
        System.out.println(booking);
        
        System.out.println("\nSelect field to update:");
        System.out.println("1. Status (CONFIRMED/CANCELLED/COMPLETED)");
        System.out.println("2. Check-in Date");
        System.out.println("3. Check-out Date");
        System.out.println("4. Number of Guests");
        System.out.print("Choose option: ");
        int choice = Integer.parseInt(scanner.nextLine());
        
        String sql = "";
        try (Connection conn = getConnection()) {
            switch (choice) {
                case 1:
                    System.out.print("Enter new status: ");
                    String status = scanner.nextLine().toUpperCase();
                    sql = "UPDATE bookings SET status = ? WHERE id = ?";
                    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                        pstmt.setString(1, status);
                        pstmt.setInt(2, id);
                        pstmt.executeUpdate();
                    }
                    break;
                    
                case 2:
                    System.out.print("Enter new check-in date (YYYY-MM-DD): ");
                    LocalDate newCheckIn = LocalDate.parse(scanner.nextLine(), DATE_FORMATTER);
                    sql = "UPDATE bookings SET check_in_date = ? WHERE id = ?";
                    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                        pstmt.setString(1, newCheckIn.toString());
                        pstmt.setInt(2, id);
                        pstmt.executeUpdate();
                    }
                    break;
                    
                case 3:
                    System.out.print("Enter new check-out date (YYYY-MM-DD): ");
                    LocalDate newCheckOut = LocalDate.parse(scanner.nextLine(), DATE_FORMATTER);
                    sql = "UPDATE bookings SET check_out_date = ? WHERE id = ?";
                    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                        pstmt.setString(1, newCheckOut.toString());
                        pstmt.setInt(2, id);
                        pstmt.executeUpdate();
                    }
                    break;
                    
                case 4:
                    System.out.print("Enter new number of guests: ");
                    int newGuests = Integer.parseInt(scanner.nextLine());
                    sql = "UPDATE bookings SET number_of_guests = ? WHERE id = ?";
                    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                        pstmt.setInt(1, newGuests);
                        pstmt.setInt(2, id);
                        pstmt.executeUpdate();
                    }
                    break;
                    
                default:
                    System.out.println("Invalid option!");
                    return;
            }
            
            System.out.println("Booking updated successfully!");
        } catch (SQLException | DateTimeParseException e) {
            System.out.println("Error updating booking: " + e.getMessage());
        }
    }
    
    private static void deleteBooking() {
        System.out.println("\n=== CANCEL/DELETE BOOKING ===");
        System.out.print("Enter Booking ID: ");
        int id = Integer.parseInt(scanner.nextLine());
        
        Booking booking = getBookingById(id);
        if (booking == null) {
            System.out.println("Booking not found!");
            return;
        }
        
        if (!currentUser.isAdmin() && booking.getUserId() != currentUser.getId()) {
            System.out.println("You can only cancel your own bookings!");
            return;
        }
        
        System.out.println("\nOptions:");
        System.out.println("1. Cancel booking (change status to CANCELLED)");
        if (currentUser.isAdmin()) {
            System.out.println("2. Delete booking permanently");
        }
        System.out.print("Choose option: ");
        int choice = Integer.parseInt(scanner.nextLine());
        
        try (Connection conn = getConnection()) {
            if (choice == 1) {
                String sql = "UPDATE bookings SET status = 'CANCELLED' WHERE id = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setInt(1, id);
                    int rows = pstmt.executeUpdate();
                    if (rows > 0) {
                        System.out.println("Booking cancelled successfully!");
                    } else {
                        System.out.println("Booking not found!");
                    }
                }
            } else if (choice == 2 && currentUser.isAdmin()) {
                String sql = "DELETE FROM bookings WHERE id = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setInt(1, id);
                    int rows = pstmt.executeUpdate();
                    if (rows > 0) {
                        System.out.println("Booking deleted permanently!");
                    } else {
                        System.out.println("Booking not found!");
                    }
                }
            } else {
                System.out.println("Invalid option!");
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private static Booking getBookingById(int id) {
        String sql = "SELECT * FROM bookings WHERE id = ?";
        try (Connection conn = getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Booking booking = new Booking();
                booking.setId(rs.getInt("id"));
                booking.setCottageId(rs.getInt("cottage_id"));
                booking.setUserId(rs.getInt("user_id"));
                booking.setGuestName(rs.getString("guest_name"));
                booking.setGuestEmail(rs.getString("guest_email"));
                booking.setGuestPhone(rs.getString("guest_phone"));
                booking.setCheckInDate(LocalDate.parse(rs.getString("check_in_date")));
                booking.setCheckOutDate(LocalDate.parse(rs.getString("check_out_date")));
                booking.setNumberOfGuests(rs.getInt("number_of_guests"));
                booking.setTotalPrice(rs.getDouble("total_price"));
                booking.setStatus(rs.getString("status"));
                booking.setBookingDate(LocalDate.parse(rs.getString("booking_date")));
                return booking;
            }
        } catch (SQLException e) {
            System.out.println("Error fetching booking: " + e.getMessage());
        }
        return null;
    }
    
    private static void manageUsers() {
        if (!currentUser.isAdmin()) {
            System.out.println("Access denied! Admin only.");
            return;
        }
        
        System.out.println("\n=== USER MANAGEMENT ===");
        System.out.println("1. View all users");
        System.out.println("2. Change user role");
        System.out.println("3. Delete user");
        System.out.print("Choose option: ");
        int choice = Integer.parseInt(scanner.nextLine());
        
        try (Connection conn = getConnection()) {
            switch (choice) {
                case 1:
                    String sql = "SELECT id, username, email, phone, full_name, role, created_at FROM users";
                    try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
                        System.out.printf("\n%-5s %-15s %-25s %-15s %-20s %-10s %-12s\n", 
                                "ID", "Username", "Email", "Phone", "Full Name", "Role", "Created");
                        System.out.println("-".repeat(110));
                        while (rs.next()) {
                            System.out.printf("%-5d %-15s %-25s %-15s %-20s %-10s %-12s\n",
                                    rs.getInt("id"),
                                    rs.getString("username"),
                                    rs.getString("email"),
                                    rs.getString("phone"),
                                    rs.getString("full_name"),
                                    rs.getString("role"),
                                    rs.getString("created_at"));
                        }
                    }
                    break;
                    
                case 2:
                    System.out.print("Enter User ID: ");
                    int userId = Integer.parseInt(scanner.nextLine());
                    System.out.print("Enter new role (ADMIN/USER): ");
                    String newRole = scanner.nextLine().toUpperCase();
                    
                    if (!newRole.equals("ADMIN") && !newRole.equals("USER")) {
                        System.out.println("Invalid role!");
                        break;
                    }
                    
                    String updateSql = "UPDATE users SET role = ? WHERE id = ?";
                    try (PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
                        pstmt.setString(1, newRole);
                        pstmt.setInt(2, userId);
                        int rows = pstmt.executeUpdate();
                        if (rows > 0) {
                            System.out.println("User role updated!");
                        } else {
                            System.out.println("User not found!");
                        }
                    }
                    break;
                    
                case 3:
                    System.out.print("Enter User ID to delete: ");
                    int deleteId = Integer.parseInt(scanner.nextLine());
                    
                    if (deleteId == currentUser.getId()) {
                        System.out.println("Cannot delete yourself!");
                        break;
                    }
                    
                    String checkBookings = "SELECT COUNT(*) FROM bookings WHERE user_id = ?";
                    try (PreparedStatement pstmt = conn.prepareStatement(checkBookings)) {
                        pstmt.setInt(1, deleteId);
                        ResultSet rs = pstmt.executeQuery();
                        if (rs.next() && rs.getInt(1) > 0) {
                            System.out.println("Cannot delete user with bookings!");
                            break;
                        }
                    }
                    
                    String deleteSql = "DELETE FROM users WHERE id = ?";
                    try (PreparedStatement pstmt = conn.prepareStatement(deleteSql)) {
                        pstmt.setInt(1, deleteId);
                        int rows = pstmt.executeUpdate();
                        if (rows > 0) {
                            System.out.println("User deleted!");
                        } else {
                            System.out.println("User not found!");
                        }
                    }
                    break;
                    
                default:
                    System.out.println("Invalid option!");
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private static void showReports() {
        if (!currentUser.isAdmin()) {
            System.out.println("Access denied! Admin only.");
            return;
        }
        
        System.out.println("\n=== REPORTS ===");
        System.out.println("1. Revenue Report");
        System.out.println("2. Occupancy Report");
        System.out.println("3. User Booking Statistics");
        System.out.print("Choose option: ");
        int choice = Integer.parseInt(scanner.nextLine());
        
        try (Connection conn = getConnection()) {
            switch (choice) {
                case 1:
                    String revenueSql = "SELECT " +
                            "SUM(CASE WHEN status = 'CONFIRMED' THEN total_price ELSE 0 END) as confirmed_revenue, " +
                            "SUM(CASE WHEN status = 'COMPLETED' THEN total_price ELSE 0 END) as completed_revenue, " +
                            "SUM(total_price) as total_revenue, " +
                            "COUNT(*) as total_bookings " +
                            "FROM bookings";
                    try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(revenueSql)) {
                        if (rs.next()) {
                            System.out.println("\n=== REVENUE REPORT ===");
                            System.out.printf("Confirmed Bookings Revenue: $%.2f\n", rs.getDouble("confirmed_revenue"));
                            System.out.printf("Completed Bookings Revenue: $%.2f\n", rs.getDouble("completed_revenue"));
                            System.out.printf("Total Revenue (all statuses): $%.2f\n", rs.getDouble("total_revenue"));
                            System.out.printf("Total Bookings: %d\n", rs.getInt("total_bookings"));
                        }
                    }
                    break;
                    
                case 2:
                    String occupancySql = "SELECT c.name, COUNT(b.id) as booking_count, " +
                            "SUM(CASE WHEN b.status = 'CONFIRMED' THEN 1 ELSE 0 END) as confirmed_count " +
                            "FROM cottages c LEFT JOIN bookings b ON c.id = b.cottage_id " +
                            "GROUP BY c.id ORDER BY booking_count DESC";
                    try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(occupancySql)) {
                        System.out.println("\n=== OCCUPANCY REPORT ===");
                        System.out.printf("%-25s %-15s %-15s\n", "Cottage", "Total Bookings", "Confirmed");
                        System.out.println("-".repeat(55));
                        while (rs.next()) {
                            System.out.printf("%-25s %-15d %-15d\n",
                                    rs.getString("name"),
                                    rs.getInt("booking_count"),
                                    rs.getInt("confirmed_count"));
                        }
                    }
                    break;
                    
                case 3:
                    String userStatsSql = "SELECT u.username, u.full_name, COUNT(b.id) as booking_count, " +
                            "SUM(b.total_price) as total_spent " +
                            "FROM users u LEFT JOIN bookings b ON u.id = b.user_id " +
                            "GROUP BY u.id ORDER BY total_spent DESC";
                    try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(userStatsSql)) {
                        System.out.println("\n=== USER STATISTICS ===");
                        System.out.printf("%-15s %-20s %-15s %-15s\n", "Username", "Full Name", "Bookings", "Total Spent");
                        System.out.println("-".repeat(65));
                        while (rs.next()) {
                            System.out.printf("%-15s %-20s %-15d $%-14.2f\n",
                                    rs.getString("username"),
                                    rs.getString("full_name"),
                                    rs.getInt("booking_count"),
                                    rs.getDouble("total_spent"));
                        }
                    }
                    break;
                    
                default:
                    System.out.println("Invalid option!");
            }
        } catch (SQLException e) {
            System.out.println("Error generating report: " + e.getMessage());
        }
    }
    
    private static void showUserProfile() {
        System.out.println("\n=== YOUR PROFILE ===");
        System.out.println("Username: " + currentUser.getUsername());
        System.out.println("Full Name: " + currentUser.getFullName());
        System.out.println("Email: " + currentUser.getEmail());
        System.out.println("Phone: " + currentUser.getPhone());
        System.out.println("Role: " + currentUser.getRole());
        
        try (Connection conn = getConnection()) {
            String sql = "SELECT COUNT(*) as booking_count, SUM(total_price) as total_spent " +
                       "FROM bookings WHERE user_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, currentUser.getId());
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    System.out.println("Total Bookings: " + rs.getInt("booking_count"));
                    System.out.println("Total Spent: $" + (rs.getDouble("total_spent") > 0 ? rs.getDouble("total_spent") : "0.00"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching profile: " + e.getMessage());
        }
    }
    
    private static int getLastInsertId(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT last_insert_rowid()")) {
            return rs.getInt(1);
        }
    }
    
    private static void showAuthMenu() {
        System.out.println("\n🏖️ BEACH COTTAGE BOOKING SYSTEM 🏖️");
        System.out.println("=" .repeat(40));
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("0. Exit");
        System.out.println("=" .repeat(40));
        System.out.print("Choose option: ");
    }
    
    private static void showUserMenu() {
        System.out.println("\n🏖️ BEACH COTTAGE BOOKING SYSTEM 🏖️");
        System.out.println("=" .repeat(40));
        System.out.println("Welcome, " + currentUser.getFullName() + "!");
        System.out.println("Role: " + currentUser.getRole());
        System.out.println("=" .repeat(40));
        System.out.println("1. View All Cottages");
        System.out.println("2. Create Booking");
        System.out.println("3. My Bookings");
        System.out.println("4. Update Booking");
        System.out.println("5. Cancel Booking");
        System.out.println("6. My Profile");
        System.out.println("7. Change Password");
        
        if (currentUser.isAdmin()) {
            System.out.println("\n--- ADMIN MENU ---");
            System.out.println("8. Manage Cottages");
            System.out.println("9. Manage Users");
            System.out.println("10. View Reports");
        }
        
        System.out.println("\n0. Logout");
        System.out.println("=" .repeat(40));
        System.out.print("Choose option: ");
    }
    
    private static void showCottageManagementMenu() {
        System.out.println("\n=== COTTAGE MANAGEMENT ===");
        System.out.println("1. Add New Cottage");
        System.out.println("2. Update Cottage");
        System.out.println("3. Delete Cottage");
        System.out.println("0. Back to Main Menu");
        System.out.print("Choose option: ");
    }
    
    public static void main(String[] args) {
        System.out.println("Initializing Beach Cottage Booking System...");
        
        try {
            Class.forName("org.sqlite.JDBC");
            initializeDatabase();
            
            boolean systemRunning = true;
            while (systemRunning) {
                if (currentUser == null) {
                    showAuthMenu();
                    int authChoice = Integer.parseInt(scanner.nextLine());
                    
                    switch (authChoice) {
                        case 1:
                            if (login()) {
                                boolean userLoggedIn = true;
                                while (userLoggedIn) {
                                    showUserMenu();
                                    int userChoice = Integer.parseInt(scanner.nextLine());
                                    
                                    switch (userChoice) {
                                        case 1:
                                            readCottages();
                                            break;
                                        case 2:
                                            createBooking();
                                            break;
                                        case 3:
                                            readBookings();
                                            break;
                                        case 4:
                                            updateBooking();
                                            break;
                                        case 5:
                                            deleteBooking();
                                            break;
                                        case 6:
                                            showUserProfile();
                                            break;
                                        case 7:
                                            changePassword();
                                            break;
                                        case 8:
                                            if (currentUser.isAdmin()) {
                                                showCottageManagementMenu();
                                                int cottageChoice = Integer.parseInt(scanner.nextLine());
                                                switch (cottageChoice) {
                                                    case 1:
                                                        createCottage();
                                                        break;
                                                    case 2:
                                                        updateCottage();
                                                        break;
                                                    case 3:
                                                        deleteCottage();
                                                        break;
                                                    case 0:
                                                        break;
                                                    default:
                                                        System.out.println("Invalid option!");
                                                }
                                            }
                                            break;
                                        case 9:
                                            if (currentUser.isAdmin()) {
                                                manageUsers();
                                            }
                                            break;
                                        case 10:
                                            if (currentUser.isAdmin()) {
                                                showReports();
                                            }
                                            break;
                                        case 0:
                                            logout();
                                            userLoggedIn = false;
                                            break;
                                        default:
                                            System.out.println("Invalid option!");
                                    }
                                }
                            }
                            break;
                        case 2:
                            register();
                            break;
                        case 0:
                            systemRunning = false;
                            System.out.println("Goodbye!");
                            break;
                        default:
                            System.out.println("Invalid option!");
                    }
                }
            }
        } catch (ClassNotFoundException e) {
            System.out.println("SQLite JDBC Driver not found!");
            System.out.println("Please add sqlite-jdbc.jar to your classpath.");
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number!");
        } finally {
            scanner.close();
            try {
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                System.out.println("Error closing connection: " + e.getMessage());
            }
        }
    }
}