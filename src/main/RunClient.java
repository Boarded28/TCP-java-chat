package main;

import java.net.InetSocketAddress;

import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.jline.utils.InfoCmp;

import client.Client;


public class RunClient {
    
    private static Client client;
    private static String help = """
            List of commands:
            /help - list of commands
            /exit - disconnect your socket
            /online - number of online users
            """;

    public static void main(String[] args) {
        
        try {
            Terminal terminal = TerminalBuilder.builder().build();
            LineReader reader = LineReaderBuilder.builder().terminal(terminal).build();

            while (true) {
                reader.printAbove("====== Connect to Server ======");
                init(reader);
                run(terminal, reader);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void init(LineReader reader) {        

        String ip = reader.readLine("Enter ip: ");
        int port;
        while (true) {
            try {
                port = Integer.parseInt(reader.readLine("Enter port: "));
                break;
            } catch (NumberFormatException e) {
                reader.printAbove("[System]: Must be a four digit number (ex. 7777)");
            }
        }
        InetSocketAddress server = new InetSocketAddress(ip, port);
        client = new Client();
        client.bindServer(server);
        client.start();
    }

    public static void run(Terminal terminal, LineReader reader) {       
        try {
            while (!client.get().isConnected()) Thread.sleep(100);            
        } catch (Exception e) {
            reader.printAbove("[System]: Could not connect to the server.");    
        }        
        reader.printAbove("[System]: Your device has connected to the server.");                
        try {
            String username = reader.readLine("Enter your username (leave blank for default): ");
            client.send(username);

            terminal.puts(InfoCmp.Capability.clear_screen);
            terminal.flush();

            if (username == null || username.isBlank()) reader.printAbove("Your username is set to: Guest_" + "?");
            else reader.printAbove("Your username is set to: " + username);
            reader.printAbove("type /help for the list of commands");
            reader.printAbove("========= WELCOME TO THE CHAT =========");
            // receive thread to read messages in the background
            Thread receive = new Thread(() -> {
                while (true) {
                    try {
                        String read = client.receive();
                        if (read != null) {                            
                            reader.printAbove(read);
                        } else {
                            break;
                        }
                    } catch (Exception e) {
                        break;
                    }
                }
            });                        

            // thread to send messages
            Thread send = new Thread(() -> {
                outer:
                while (true) {
                    try {
                        String line = reader.readLine("You: ");
                        switch (line.toLowerCase()) {
                            case "/help" -> {
                                reader.printAbove("\u001B[32m"+help);
                            }

                            case "/exit" -> {
                                client.send("has disconnected.");

                                terminal.puts(InfoCmp.Capability.clear_screen);
                                terminal.flush();
                                
                                reader.printAbove("\u001B[31m[System]: You have disconnected to the server.");
                                client.disconnect();
                                break outer;
                            }

                            case "/online" -> {
                                reader.printAbove("\\u001B[32m[System]: command currently unavailable");
                            }

                            default -> {
                                client.send(line);
                            }
                        }
                    } catch (Exception e) {
                        reader.printAbove("[Server]: failed to send your message");
                        break;
                    }
                }
            });

            send.start();
            receive.start();            
            send.join();
            receive.join();
        } catch (Exception e) {
            System.out.println("Couldn't create terminal: " + e.getMessage());
        }        
    }
}
