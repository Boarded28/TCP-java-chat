package server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private Socket client;
    private String username;
    private String color;
    private String serverColor = "\u001B[32m";
    private String endColor = "\u001B[0m";
    private int id;
    private Server server;

    private PrintWriter sender;
    private BufferedReader receiver;

    private Thread thread;
    
    public ClientHandler(Socket client, Server server, int id, String color) {
        try {
            sender = new PrintWriter(new OutputStreamWriter(client.getOutputStream()));
            receiver = new BufferedReader(new InputStreamReader(client.getInputStream()));     
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.client = client;
        this.server = server;
        this.id = id;
        this.color = color;
        thread = new Thread(this);        
    }

    @Override
    public void run() {
        try {
            setUsername(receiver.readLine());
        } catch (Exception e) {
            System.out.println(serverColor + "[System]: error in setting username" + endColor);
        }

        while (true) {    
            try {
                String data = receiver.readLine();
                if (data != null) {
                    server.broadcast(this, username, data  + endColor);
                    System.out.printf("%n%s[%s]: %s", color, username, data  + endColor);
                } else {
                    server.disconnect(this);
                    break;
                }
            } catch (Exception e) {
                String data = "has disconnected";
                try {
                    server.broadcast(this, color + username, data  + endColor);
                    System.out.printf("%n\u001B[32m[%s]: %s", username, data  + endColor);
                    server.disconnect(this);                    
                } catch (Exception ex) {}
                break;
            }
        }
    }

    public void start() {
        thread.start();
    }
    
    
    // functionalities
    public void send(String message) {
        sender.println(message);
        sender.flush();
    }

    public void disconnect() {
        try {
            client.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void setUsername(String username) {
        if (username == null || username.isBlank()) this.username = "Guest_"+id;
        else this.username = username;        
    }

    public String getUsername() {
        if (username == null) return "NULL_USERNAME";
        return username;
    }

    public String getColor() {
        return color;
    }
}
