import java.io.*;
import java.net.*;
import java.util.*;

public class Server {

    static ArrayList<Client> clients = new ArrayList<>();

    public static void main(String[] args) throws Exception {
// Server.java mein ServerSocket wali line replace karein
int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "5000"));
ServerSocket server = new ServerSocket(port);
        System.out.println("Server started");

        while (true) {
            Socket socket = server.accept();
            Client c = new Client(socket);
            clients.add(c);
            new Thread(c).start();
        }
    }

    static class Client implements Runnable {
        Socket socket;
        BufferedReader in;
        PrintWriter out;
        String name;

        Client(Socket s) throws Exception {
            socket = s;
            in = new BufferedReader(new InputStreamReader(s.getInputStream()));
            out = new PrintWriter(s.getOutputStream(), true);
        }

        public void run() {
            try {
                name = in.readLine();
                System.out.println(name + " joined");
                sendAll(name + " joined");

                String msg;
                while ((msg = in.readLine()) != null) {
                    System.out.println(name + ": " + msg);
                    sendAll(name + ": " + msg);
                }
            } catch (Exception e) {
            }

            clients.remove(this);
            System.out.println(name + " left");
            sendAll(name + " left");
        }
    }

    static void sendAll(String msg) {
        for (Client c : clients) {
            c.out.println(msg);
        }
    }
}
