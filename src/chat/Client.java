package chat;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Date;
import java.util.Scanner;

public class Client {
    private static final String SERVER_IP = "127.0.0.1";
    private static final int PORT = 6000;
    private Socket socket;
    private ObjectInputStream input;
    private ObjectOutputStream output;
    private String username;
    private boolean running = true;

    public Client(String username) {
        this.username = username;
        try {
            socket = new Socket(SERVER_IP, PORT);
            output = new ObjectOutputStream(socket.getOutputStream());
            input = new ObjectInputStream(socket.getInputStream());
            output.writeObject(new Message(username, "JOIN", new Date()));
            output.flush();
        } catch (IOException e) { e.printStackTrace(); System.exit(1); }
    }

    private void startReceiving() {
        new Thread(() -> {
            while (running) {
                try {
                    Message msg = (Message) input.readObject();
                    if (msg != null) System.out.println(msg.toString());
                } catch (IOException | ClassNotFoundException e) {
                    if (running) {
                        System.out.println("ارتباط با سرور قطع شد.");
                        running = false;
                    }
                    break;
                }
            }
        }).start();
    }

    private void startSending() {
        Scanner scanner = new Scanner(System.in);
        while (running) {
            String line = scanner.nextLine();
            if (line.equalsIgnoreCase("#exit")) {
                running = false;
                try {
                    output.writeObject(new Message(username, "#exit", new Date()));
                    output.flush();
                } catch (IOException e) { e.printStackTrace(); }
                break;
            } else {
                try {
                    output.writeObject(new Message(username, line, new Date()));
                    output.flush();
                } catch (IOException e) { e.printStackTrace(); running = false; }
            }
        }
        scanner.close();
        closeConnection();
    }

    private void closeConnection() {
        try { if (socket != null) socket.close(); } catch (IOException e) { e.printStackTrace(); }
        System.out.println("خارج شدید.");
        System.exit(0);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("نام کاربری خود را وارد کنید: ");
        String username = scanner.nextLine();
        scanner.close();

        Client client = new Client(username);
        client.startReceiving();
        client.startSending();
    }
}