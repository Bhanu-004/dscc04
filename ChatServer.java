import java.net.*;
import java.io.*;
import java.util.*;
class ChatServer {
static Set<PrintWriter> clients = new HashSet<>();
public static void main(String[] args) throws Exception {
ServerSocket ss = new ServerSocket(5123);
System.out.println("Chat server started...");
while (true) {
Socket s = ss.accept();
PrintWriter out = new PrintWriter(s.getOutputStream(), true);
synchronized (clients) { clients.add(out); }
new Thread(() -> {
try {
BufferedReader in = new BufferedReader(
new InputStreamReader(s.getInputStream()));
String msg;
while ((msg = in.readLine()) != null &&
!msg.equalsIgnoreCase("quit")) {
synchronized (clients) {
for (PrintWriter c : clients) c.println(msg);
}
}
} catch (Exception e) {
System.out.println("Client disconnected.");
} finally {
synchronized (clients) { clients.remove(out); }
try { s.close(); } catch (Exception e) {}
}
}).start();
}
}
}