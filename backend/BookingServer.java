import com.sun.net.httpserver.*;
import java.net.*;
import java.io.*;
import java.sql.*;
import org.json.JSONObject;

public class BookingServer {

public static void main(String[] args) throws Exception {

HttpServer server =
HttpServer.create(
new InetSocketAddress(9090),
0
);

/* BOOKING */

server.createContext("/booking", exchange -> {

try{

exchange.getResponseHeaders().add("Access-Control-Allow-Origin","*");
exchange.getResponseHeaders().add("Access-Control-Allow-Methods","POST, OPTIONS");
exchange.getResponseHeaders().add("Access-Control-Allow-Headers","*");

if(exchange.getRequestMethod().equals("OPTIONS")){
exchange.sendResponseHeaders(204,-1);
return;
}

String body =
new String(
exchange.getRequestBody().readAllBytes()
);

JSONObject obj =
new JSONObject(body);

String fullName=obj.getString("fullName");
String email=obj.getString("email");
String phone=obj.getString("phone");
String date=obj.getString("date");
String time=obj.getString("time");
String doctor=obj.getString("doctor");
String reminderDate=obj.getString("reminderDate");
String reminderTime=obj.getString("reminderTime");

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

if(reminderDate.isEmpty())
ps.setNull(7,Types.DATE);
else
ps.setString(7,reminderDate);

if(reminderTime.isEmpty())
ps.setNull(8,Types.TIME);
else
ps.setString(8,reminderTime);

ps.executeUpdate();

con.close();

String response =
"Booking Saved Successfully";

exchange.sendResponseHeaders(
200,
response.length()
);

OutputStream os =
exchange.getResponseBody();

os.write(
response.getBytes()
);

os.close();

}catch(Exception e){

e.printStackTrace();

}

});

/* CANCEL */

server.createContext("/cancel", exchange -> {

try{

exchange.getResponseHeaders().add(
"Access-Control-Allow-Origin",
"*"
);

exchange.getResponseHeaders().add(
"Access-Control-Allow-Methods",
"POST, OPTIONS"
);

exchange.getResponseHeaders().add(
"Access-Control-Allow-Headers",
"*"
);

if(
exchange.getRequestMethod()
.equals("OPTIONS")
){
exchange.sendResponseHeaders(
204,
-1
);
return;
}

String body =
new String(
exchange.getRequestBody()
.readAllBytes()
);

JSONObject obj =
new JSONObject(body);

int id =
obj.getInt("id");

Connection con =
DBConnection.getConnection();

PreparedStatement ps =
con.prepareStatement(
"DELETE FROM bookings WHERE id=?"
);

ps.setInt(
1,
id
);

int rows =
ps.executeUpdate();

con.close();

String response;

if(rows>0){

response =
"Cancelled Successfully";

}
else{

response =
"No Booking Found";

}

exchange.sendResponseHeaders(
200,
response.length()
);

OutputStream os =
exchange.getResponseBody();

os.write(
response.getBytes()
);

os.close();

}catch(Exception e){

e.printStackTrace();

}

});
/* LOGIN */

server.createContext("/login", exchange -> {

try{

exchange.getResponseHeaders().add("Access-Control-Allow-Origin","*");
exchange.getResponseHeaders().add("Access-Control-Allow-Methods","POST,GET,OPTIONS");
exchange.getResponseHeaders().add("Access-Control-Allow-Headers","*");

if(exchange.getRequestMethod().equals("GET")){

String response =
"Login API Running";

exchange.sendResponseHeaders(
200,
response.length()
);

OutputStream os =
exchange.getResponseBody();

os.write(
response.getBytes()
);

os.close();

return;

}

if(exchange.getRequestMethod().equals("OPTIONS")){

exchange.sendResponseHeaders(
204,
-1
);

return;

}

String body =
new String(
exchange.getRequestBody().readAllBytes()
);

JSONObject obj =
new JSONObject(body);

String email =
obj.getString("email");

String password =
obj.getString("password");

Connection con =
DBConnection.getConnection();

PreparedStatement ps =
con.prepareStatement(
"SELECT * FROM users WHERE email=? AND password=?"
);

ps.setString(1,email);
ps.setString(2,password);

ResultSet rs =
ps.executeQuery();

String response =
rs.next()
?
"Login Success"
:
"Invalid";

con.close();

exchange.sendResponseHeaders(
200,
response.length()
);

OutputStream os =
exchange.getResponseBody();

os.write(
response.getBytes()
);

os.close();

}catch(Exception e){

e.printStackTrace();

}

});

/* MY BOOKINGS */

server.createContext("/mybookings", exchange -> {

try{

exchange.getResponseHeaders().add(
"Access-Control-Allow-Origin",
"*"
);

String email =
exchange
.getRequestURI()
.getQuery()
.split("=")[1];

Connection con =
DBConnection.getConnection();

PreparedStatement ps =
con.prepareStatement(
"SELECT * FROM bookings WHERE email=?"
);

ps.setString(
1,
email
);

ResultSet rs =
ps.executeQuery();

StringBuilder response =
new StringBuilder();
while(rs.next()){

response.append(
"<div style='border:1px solid #ccc;padding:15px;margin:10px;border-radius:10px'>"
);

response.append(
"<b>Name:</b> "
+
rs.getString("full_name")
+
"<br>"
);

response.append(
"<b>Doctor:</b> "
+
rs.getString("doctor")
+
"<br>"
);

response.append(
"<b>Date:</b> "
+
rs.getString("appointment_date")
+
"<br><br>"
);

response.append(
"<button onclick='cancelBooking("
+
rs.getInt("id")
+
")'>Delete</button>"
);

response.append(
"</div>"
);

}

if(response.length()==0){

response.append(
"No appointments found"
);

}

exchange.sendResponseHeaders(
200,
response.toString().getBytes().length
);

OutputStream os =
exchange.getResponseBody();

os.write(
response.toString().getBytes()
);

os.close();

con.close();

}catch(Exception e){

e.printStackTrace();

}

});
server.createContext("/register", exchange -> {

try{

exchange.getResponseHeaders().add(
"Access-Control-Allow-Origin",
"*"
);

exchange.getResponseHeaders().add(
"Access-Control-Allow-Methods",
"POST, OPTIONS"
);

exchange.getResponseHeaders().add(
"Access-Control-Allow-Headers",
"*"
);

if(
exchange.getRequestMethod()
.equals("OPTIONS")
){

exchange.sendResponseHeaders(
204,
-1
);

return;

}

String body =
new String(
exchange
.getRequestBody()
.readAllBytes()
);

JSONObject obj =
new JSONObject(
body
);

String email =
obj.getString(
"email"
);

String password =
obj.getString(
"password"
);

Connection con =
DBConnection.getConnection();

PreparedStatement ps =
con.prepareStatement(

"INSERT INTO users(email,password) VALUES(?,?)"

);

ps.setString(
1,
email
);

ps.setString(
2,
password
);

ps.executeUpdate();

con.close();

String response =
"Registered";

exchange.sendResponseHeaders(
200,
response.length()
);

OutputStream os =
exchange.getResponseBody();

os.write(
response.getBytes()
);

os.close();

}catch(Exception e){

e.printStackTrace();

}

});

server.createContext("/changePassword", exchange -> {

try{

exchange.getResponseHeaders().add(
"Access-Control-Allow-Origin",
"*"
);

exchange.getResponseHeaders().add(
"Access-Control-Allow-Methods",
"POST, OPTIONS"
);

exchange.getResponseHeaders().add(
"Access-Control-Allow-Headers",
"*"
);

if(
exchange.getRequestMethod()
.equals("OPTIONS")
){

exchange.sendResponseHeaders(
204,
-1
);

return;

}

String body =
new String(
exchange
.getRequestBody()
.readAllBytes()
);

JSONObject obj =
new JSONObject(
body
);

String email =
obj.getString(
"email"
);

String currentPass =
obj.getString(
"currentPass"
);

String newPass =
obj.getString(
"newPass"
);

Connection con =
DBConnection.getConnection();

PreparedStatement check =
con.prepareStatement(

"SELECT * FROM users WHERE email=? AND password=?"

);

check.setString(
1,
email
);

check.setString(
2,
currentPass
);

ResultSet rs =
check.executeQuery();

String response;

if(rs.next()){

PreparedStatement update =
con.prepareStatement(

"UPDATE users SET password=? WHERE email=?"

);

update.setString(
1,
newPass
);

update.setString(
2,
email
);

update.executeUpdate();

response =
"Password Updated";

}else{

response =
"Current Password Wrong";

}

con.close();

exchange.sendResponseHeaders(
200,
response.length()
);

OutputStream os =
exchange.getResponseBody();

os.write(
response.getBytes()
);

os.close();

}catch(Exception e){

e.printStackTrace();

}

});
server.createContext("/contact", exchange -> {

try{

exchange.getResponseHeaders().add(
"Access-Control-Allow-Origin",
"*"
);

exchange.getResponseHeaders().add(
"Access-Control-Allow-Methods",
"POST,GET,OPTIONS"
);

exchange.getResponseHeaders().add(
"Access-Control-Allow-Headers",
"*"
);

if(exchange.getRequestMethod().equals("GET")){

String response =
"Contact API Running";

exchange.sendResponseHeaders(
200,
response.length()
);

OutputStream os =
exchange.getResponseBody();

os.write(
response.getBytes()
);

os.close();

return;

}

if(exchange.getRequestMethod().equals("OPTIONS")){

exchange.sendResponseHeaders(
204,
-1
);

return;

}

String body =
new String(
exchange
.getRequestBody()
.readAllBytes()
);

if(body.isEmpty()){

exchange.sendResponseHeaders(
400,
0
);

exchange.close();

return;

}

JSONObject obj =
new JSONObject(body);

String name =
obj.getString("name");

String email =
obj.getString("email");

String message =
obj.getString("message");

Connection con =
DBConnection.getConnection();

PreparedStatement ps =
con.prepareStatement(

"INSERT INTO contact_messages(name,email,message) VALUES(?,?,?)"

);

ps.setString(1,name);
ps.setString(2,email);
ps.setString(3,message);

ps.executeUpdate();

con.close();

String response =
"Message Sent";

exchange.sendResponseHeaders(
200,
response.length()
);

OutputStream os =
exchange.getResponseBody();

os.write(
response.getBytes());

os.close();

}catch(Exception e){

e.printStackTrace();

}

});
server.start();

System.out.println(
"Server running on http://localhost:9090"
);

}

}