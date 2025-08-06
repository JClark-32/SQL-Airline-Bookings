import  java.sql.*;
import java.util.Scanner;

public class main {
    public static void main(String[] args) {
        String DB_URL = "jdbc:mysql://localhost/airline";
        String USER = "jacob";
        String PASS = "3130jc17";
        Scanner scanner = new Scanner(System.in);

        Connection conn = create_connection(DB_URL, USER, PASS);

        //commented out because it deletes existing table on running
        //create_table(conn);

        System.out.println("Welcome to Falcon Airlines Booking System\nWould you like to:\n1: Create a new booking\n2: View your bookings\n3: Delete a booking");
        String choice = scanner.nextLine();
        if (choice.equals("1")){
            insert_booking(conn);
        }
        if(choice.equals("2")){
            System.out.println("Retrieving Bookings, May take a second");
            view_bookings(conn);
        }
        if (choice.equals("3")){
            delete_booking(conn);
        }
        else System.out.println("Invalid Entry, please run again");


        try {
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static Connection create_connection(String DB_URL, String USER, String PASS) {
        Connection dbConnection = null;
        try {
            //Register a driver
            Class.forName("com.mysql.jdbc.Driver");

            //Establish the connection
            dbConnection = DriverManager.getConnection(DB_URL, USER, PASS);

            System.out.println("Connection established!!");

            return dbConnection;
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
        return dbConnection;
    }
    public static void create_table(Connection conn){
        String deleteQuery = "DROP TABLE IF EXISTS BOOKINGS";
        String query = """
                CREATE TABLE Bookings (Booking_id int NOT NULL,
                PassengerId int NOT NULL,
                Plane_no int not null,
                DepartureAirport varchar(120) NOT NULL,
                DestinationAirport varchar(120) NOT NULL,
                Foreign key (passengerID) REFERENCES passenger(passengerID),
                Foreign key (DepartureAirport) REFERENCES current_location(airport_name),
                Foreign key (DestinationAirport) REFERENCES destination(airport_name),
                Foreign key (plane_no) REFERENCES plane(plane_no),
                primary key (Booking_id))""";
        try {
            Statement stmt = conn.createStatement();
            stmt.executeUpdate(deleteQuery);
            stmt.executeUpdate(query);
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public static void insert_booking(Connection conn){
        Scanner scanner = new Scanner(System.in);
        String getCount = "Select count(*) from bookings;";


        System.out.println("What airport would you like to go to");
        int plane_no;
        String destination = scanner.nextLine();
        String query = "INSERT INTO Bookings"+
                "(Booking_id, PassengerId, Plane_no, DepartureAirport, DestinationAirport)"+
                "VALUES (?, ?, ?, ?, ?)";

        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(getCount);
            rs.next();

            int count = rs.getInt(1);
            int newDbNumber = count + 1;

            if (destination.equals("John F. Kennedy International Airport")){
                plane_no = 200;
            }
            else {
                plane_no = 400;
            }
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, newDbNumber);
            pstmt.setInt(2, 1);
            pstmt.setInt(3, plane_no);
            pstmt.setString(4, "Indianapolis International Airport");
            pstmt.setString(5, destination);

            pstmt.executeUpdate();

            stmt.close();

            System.out.println("Your booking has been completed, please run again to do another task");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public static void view_bookings(Connection conn){
        String query = "Select * FROM Bookings";
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()){
                System.out.println("BookingId:" + rs.getInt("Booking_id"));
                System.out.println("Plane_no:" + rs.getInt("Plane_no"));
                System.out.println("DepartureAirport:" + rs.getString("DepartureAirport"));
                System.out.println("DestinationAirport:" + rs.getString("DestinationAirport"));
            }
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("task has been completed, please run again to do another task");
    }
    public static void delete_booking(Connection conn){
        Scanner scanner = new Scanner(System.in);
        System.out.println("What is the id number for the booking you wish to delete");
        int answer = Integer.parseInt(scanner.nextLine());
        try {
            PreparedStatement pstmt = conn.prepareStatement("DELETE FROM bookings where Booking_id = ?");
            pstmt.setInt(1, answer);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("Booking successfully deleted, please run again to do another task");

    }
}
