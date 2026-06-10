package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;

public class Server implements Runnable {

    private Thread thread;
    private ServerSocket server;

    private ArrayBlockingQueue<ClientHandler> slots;

    private String colors[] = {
        "\u001B[33m", // yellow
        "\u001B[34m", // blue
        "\u001B[35m", // magenta
        "\u001B[36m", // cyan
    };

    private String endColor = "\u001B[0m";

    private int 
    port = 3141, // default port
    cap = 5, // default cap
    defUsernameNum = 0; // 0 on runtime, increments per user connection

    public Server() {
        thread = new Thread(this);
        slots = new ArrayBlockingQueue<>(cap);
        System.out.println("[Server]: initializing...");
    }

    @Override
    public void run() {
        try {            
            while (true) {
                Socket client = server.accept();
                String color = colors[(int)(Math.random() * colors.length)];
                ClientHandler handler = new ClientHandler(client, this, defUsernameNum, color);
                if (slots.offer(handler, 5, TimeUnit.SECONDS)) {
                    defUsernameNum++;
                    handler.start();
                    System.out.printf("%n[Server]: %s - established connection", client.getInetAddress());
                    handler.send("[Server]: Welcome to the chat server!");
                } else {
                    client.close();
                }
            }
        } catch (Exception e) {
            System.out.println("[Server]: Internal server error - unable to run!\n" + e.getMessage());
        }
    }

    public void start() throws IOException {
        server = new ServerSocket(port);
        thread.start();
        if (thread.isAlive()) System.out.printf("[Server]: running - listening in port %d", port);
    }


    // functionalities
    public void broadcast(ClientHandler SourceClient, String username, String message) {
        for (ClientHandler handler : slots) {
            if (!handler.equals(SourceClient)) {
                String m = String.format("%s[%s]: %s", handler.getColor(), username, message + endColor);
                handler.send(m);
            }
        }
    }

    public void disconnect(ClientHandler handler) {
        handler.disconnect();
        slots.remove(handler);
    }


    public String getUsersOnline() {
        return String.format("\n[Server]: Current Online %d/%d", cap-slots.remainingCapacity(), cap);
    }

    // setters
    public void setPort(int port) {
        this.port = port;
    }

    public void setCapacity(int cap) {
        this.cap = cap;
    }    
}