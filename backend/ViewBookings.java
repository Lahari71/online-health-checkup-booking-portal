import com.sun.net.httpserver.*;
import java.net.*;
import java.io.*;
import java.sql.*;

public class ViewBookings {

public static void main(String[] args) throws Exception {

HttpServer server = HttpServer.create(new InetSocketAddress(8081), 0);

server.createContext("/view", exchange -> {

try {

Connection con = DBConnection.getConnection();

Statement st = con.createStatement();

ResultSet rs = st.executeQuery("SELECT * FROM bookings");

StringBuilder sb = new StringBuilder();

sb.append("<h1>All Bookings</h1>");
sb.append("<table border='1'>");
sb.append("<tr><th>Name</th><th>Email</th><th>Phone</th><th>Date</th><th>Time</th><th>Doctor</th></tr>");

while(rs.next()) {

sb.append("<tr>")
.append("<td>").append(rs.getString("full_name")).append("</td>")
.append("<td>").append(rs.getString("email")).append("</td>")
.append("<td>").append(rs.getString("phone")).append("</td>")
.append("<td>").append(rs.getString("appointment_date")).append("</td>")
.append("<td>").append(rs.getString("appointment_time")).append("</td>")
.append("<td>").append(rs.getString("doctor")).append("</td>")
.append("</tr>");

}

sb.append("</table>");

byte[] response = sb.toString().getBytes();

exchange.sendResponseHeaders(200, response.length);

OutputStream os = exchange.getResponseBody();
os.write(response);
os.close();

con.close();

} catch(Exception e) {
e.printStackTrace();
}

});

server.start();

System.out.println("View server running on http://localhost:8081/view");

}

}