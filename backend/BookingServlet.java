import java.sql.*;

public class BookingServlet {

public static void saveBooking(

String fullName,
String email,
String phone,
String date,
String time,
String doctor,
String reminderDate,
String reminderTime

)throws Exception{

Connection con =
DBConnection.getConnection();

PreparedStatement ps =
con.prepareStatement(

"INSERT INTO bookings(full_name,email,phone,appointment_date,appointment_time,doctor,reminder_date,reminder_time) VALUES(?,?,?,?,?,?,?,?)"

);

ps.setString(1,fullName);

ps.setString(2,email);

ps.setString(3,phone);

ps.setString(4,date);

ps.setString(5,time);

ps.setString(6,doctor);

ps.setString(7,reminderDate);

ps.setString(8,reminderTime);

ps.executeUpdate();

con.close();

System.out.println(
"Booking saved"
);

}

}