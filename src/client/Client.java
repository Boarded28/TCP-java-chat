package client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketAddress;

public class Client implements Runnable {
    
    private Thread thread;
    private Socket client;    
    private PrintWriter sender;
    private BufferedReader reader;

    private SocketAddress server;

    public Client() {
        client = new Socket();
        thread = new Thread(this);
    }

    @Override
    public void run() {
        try {
            client.connect(server);
            sender = new PrintWriter(new OutputStreamWriter(client.getOutputStream()));
            reader = new BufferedReader(new InputStreamReader(client.getInputStream()));
        } catch (Exception e) {
            System.out.println("[Client]: error couldn't establish connection");
        }
    }

    public void start() {
        thread.start();
    }


    // functionalities
    public void send(String message) throws IOException {        
        sender.println(message);
        sender.flush();
    }

    public String receive() throws IOException {        
        return reader.readLine();
    }

    public void disconnect() throws IOException {
        client.close();
    }


    // setters
    public void bindServer(SocketAddress server) {
        this.server = server;
    }


    // getters
    public Socket get() {
        return client;
    }

}
