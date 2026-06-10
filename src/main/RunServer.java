package main;

import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.jline.utils.InfoCmp;

import server.Server;

public class RunServer {
    
    private static String color = "\u001B[32m";
    private static String endColor = "\u001B[0m";
    public static void main(String[] args) {
        Server server = new Server();
        System.out.println(color);
        try {
            Terminal terminal = TerminalBuilder.builder().build();
            LineReader reader = LineReaderBuilder.builder().terminal(terminal).build();            

            while (true) {                
                String data = reader.readLine("Set the server port (leave blank for default - 3141): ");
                if (!data.isBlank()) {
                    try {
                        server.setPort(Integer.parseInt(data));
                        break;
                    } catch (NumberFormatException e) {
                        reader.printAbove("[System]: Must be a four digit number (ex. 7777)");
                    }
                } else {
                    break;
                }
            }
            while (true) {
                String data = reader.readLine("Set the server capacity (leave blank for default - 5): ");
                if (!data.isBlank()) {
                    try {
                        server.setCapacity(Integer.parseInt(data));
                        break;
                    } catch (NumberFormatException e) {
                        reader.printAbove("[System]: Must be a number (ex. 67)");
                    }
                } else {
                    break;
                }
            }            
            reader.printAbove("================================");

            terminal.puts(InfoCmp.Capability.clear_screen);
            terminal.flush();

            reader.printAbove("============ SERVER ============");
            server.start();
        } catch (Exception e) {
            System.out.println("[ERROR]: Server could not start.");
            e.printStackTrace();
        }
        System.out.println(endColor);
    }

}
