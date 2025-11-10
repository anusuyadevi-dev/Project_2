package Airline_Reservation_UITest;
import java.sql.*;
import java.util.Scanner;

public class AirlineReservationUITest {

	    static final String URL = "jdbc:mysql://localhost:3306/airline_db";
	    static final String USER = "root";  // your MySQL username
	    static final String PASSWORD = "root";  // your MySQL password

	    static Connection conn;
	    static Scanner sc = new Scanner(System.in);

	    public static void main(String[] args) {
	        try {
	            // Load JDBC driver and connect
	            Class.forName("com.mysql.cj.jdbc.Driver");
	            conn = DriverManager.getConnection(URL, USER, PASSWORD);
	            System.out.println("✅ Connected to Airline Database!");

	            while (true) {
	                System.out.println("\n===== AIRLINE RESERVATION SYSTEM =====");
	                System.out.println("1. Add Flight");
	                System.out.println("2. View Flights");
	                System.out.println("3. Register Passenger");
	                System.out.println("4. Book Ticket");
	                System.out.println("5. View Bookings");
	                System.out.println("6. Cancel Booking");
	                System.out.println("7. Exit");
	                System.out.print("Enter choice: ");

	                int choice = sc.nextInt();

	                switch (choice) {
	                    case 1 -> addFlight();
	                    case 2 -> viewFlights();
	                    case 3 -> registerPassenger();
	                    case 4 -> bookTicket();
	                    case 5 -> viewBookings();
	                    case 6 -> cancelBooking();
	                    case 7 -> {
	                        System.out.println("👋 Exiting system. Goodbye!");
	                        conn.close();
	                        System.exit(0);
	                    }
	                    default -> System.out.println("❌ Invalid choice!");
	                }
	            }

	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }

	    // 1️⃣ Add Flight
	    static void addFlight() {
	        try {
	            sc.nextLine();
	            System.out.print("Enter flight number: ");
	            String flightNo = sc.nextLine();
	            System.out.print("Enter source: ");
	            String source = sc.nextLine();
	            System.out.print("Enter destination: ");
	            String destination = sc.nextLine();
	            System.out.print("Enter departure time: ");
	            String dep = sc.nextLine();
	            System.out.print("Enter arrival time: ");
	            String arr = sc.nextLine();
	            System.out.print("Enter available seats: ");
	            int seats = sc.nextInt();

	            String query = "INSERT INTO flights(flight_no, source, destination, departure_time, arrival_time, seats_available) VALUES(?, ?, ?, ?, ?, ?)";
	            PreparedStatement pst = conn.prepareStatement(query);
	            pst.setString(1, flightNo);
	            pst.setString(2, source);
	            pst.setString(3, destination);
	            pst.setString(4, dep);
	            pst.setString(5, arr);
	            pst.setInt(6, seats);
	            pst.executeUpdate();

	            System.out.println("🛩️ Flight added successfully!");
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }

	    // 2️⃣ View Flights
	    static void viewFlights() {
	        try {
	            String query = "SELECT * FROM flights";
	            Statement st = conn.createStatement();
	            ResultSet rs = st.executeQuery(query);

	            System.out.println("\n--- Available Flights ---");
	            while (rs.next()) {
	                System.out.println("Flight ID: " + rs.getInt("flight_id") +
	                        " | Flight No: " + rs.getString("flight_no") +
	                        " | From: " + rs.getString("source") +
	                        " | To: " + rs.getString("destination") +
	                        " | Departure: " + rs.getString("departure_time") +
	                        " | Arrival: " + rs.getString("arrival_time") +
	                        " | Seats: " + rs.getInt("seats_available"));
	            }
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }

	    // 3️⃣ Register Passenger
	    static void registerPassenger() {
	        try {
	            sc.nextLine();
	            System.out.print("Enter passenger name: ");
	            String name = sc.nextLine();
	            System.out.print("Enter email: ");
	            String email = sc.nextLine();
	            System.out.print("Enter phone: ");
	            String phone = sc.nextLine();

	            String query = "INSERT INTO passengers(name, email, phone) VALUES(?, ?, ?)";
	            PreparedStatement pst = conn.prepareStatement(query);
	            pst.setString(1, name);
	            pst.setString(2, email);
	            pst.setString(3, phone);
	            pst.executeUpdate();

	            System.out.println("👤 Passenger registered successfully!");
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }

	    // 4️⃣ Book Ticket
	    static void bookTicket() {
	        try {
	            System.out.print("Enter passenger ID: ");
	            int passengerId = sc.nextInt();
	            System.out.print("Enter flight ID: ");
	            int flightId = sc.nextInt();
	            System.out.print("Enter number of seats to book: ");
	            int seats = sc.nextInt();

	            // Check flight availability
	            String checkQuery = "SELECT seats_available FROM flights WHERE flight_id = ?";
	            PreparedStatement checkPst = conn.prepareStatement(checkQuery);
	            checkPst.setInt(1, flightId);
	            ResultSet rs = checkPst.executeQuery();

	            if (rs.next()) {
	                int availableSeats = rs.getInt("seats_available");

	                if (availableSeats >= seats) {
	                    // Book ticket
	                    String bookQuery = "INSERT INTO bookings(passenger_id, flight_id, seats_booked) VALUES(?, ?, ?)";
	                    PreparedStatement bookPst = conn.prepareStatement(bookQuery);
	                    bookPst.setInt(1, passengerId);
	                    bookPst.setInt(2, flightId);
	                    bookPst.setInt(3, seats);
	                    bookPst.executeUpdate();

	                    // Update available seats
	                    String updateQuery = "UPDATE flights SET seats_available = seats_available - ? WHERE flight_id = ?";
	                    PreparedStatement updatePst = conn.prepareStatement(updateQuery);
	                    updatePst.setInt(1, seats);
	                    updatePst.setInt(2, flightId);
	                    updatePst.executeUpdate();

	                    System.out.println("✅ Booking successful! " + seats + " seats booked.");
	                } else {
	                    System.out.println("⚠️ Not enough seats available!");
	                }
	            } else {
	                System.out.println("❌ Flight not found!");
	            }
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }

	    // 5️⃣ View Bookings
	    static void viewBookings() {
	        try {
	            String query = """
	                    SELECT b.booking_id, p.name AS passenger, f.flight_no, f.source, f.destination,
	                           b.seats_booked, b.booking_date
	                    FROM bookings b
	                    JOIN passengers p ON b.passenger_id = p.passenger_id
	                    JOIN flights f ON b.flight_id = f.flight_id
	                    ORDER BY b.booking_date DESC
	                    """;
	            Statement st = conn.createStatement();
	            ResultSet rs = st.executeQuery(query);

	            System.out.println("\n--- Booking Records ---");
	            while (rs.next()) {
	                System.out.println("Booking ID: " + rs.getInt("booking_id") +
	                        " | Passenger: " + rs.getString("passenger") +
	                        " | Flight: " + rs.getString("flight_no") +
	                        " | From: " + rs.getString("source") +
	                        " | To: " + rs.getString("destination") +
	                        " | Seats: " + rs.getInt("seats_booked") +
	                        " | Date: " + rs.getTimestamp("booking_date"));
	            }
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }

	    // 6️⃣ Cancel Booking
	    static void cancelBooking() {
	        try {
	            System.out.print("Enter booking ID to cancel: ");
	            int bookingId = sc.nextInt();

	            // Get booking info
	            String getQuery = "SELECT flight_id, seats_booked FROM bookings WHERE booking_id = ?";
	            PreparedStatement getPst = conn.prepareStatement(getQuery);
	            getPst.setInt(1, bookingId);
	            ResultSet rs = getPst.executeQuery();

	            if (rs.next()) {
	                int flightId = rs.getInt("flight_id");
	                int seats = rs.getInt("seats_booked");

	                // Delete booking
	                String delQuery = "DELETE FROM bookings WHERE booking_id = ?";
	                PreparedStatement delPst = conn.prepareStatement(delQuery);
	                delPst.setInt(1, bookingId);
	                delPst.executeUpdate();

	                // Update flight seats
	                String updateSeats = "UPDATE flights SET seats_available = seats_available + ? WHERE flight_id = ?";
	                PreparedStatement upPst = conn.prepareStatement(updateSeats);
	                upPst.setInt(1, seats);
	                upPst.setInt(2, flightId);
	                upPst.executeUpdate();

	                System.out.println("🗑️ Booking cancelled successfully!");
	            } else {
	                System.out.println("❌ Booking not found!");
	            }
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }
	}
