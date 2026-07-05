package chat;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;
import java.util.Date;
import java.util.List;


public class ClientHandler implements Runnable {
    private Socket socket;
    private ObjectInputStream input;
    private ObjectOutputStream output;
    private String username;
    private List<ClientHandler> clients;

    public ClientHandler(Socket socket, List<ClientHandler> clients) {
        this.socket = socket;
        this.clients = clients;
        try {
            output = new ObjectOutputStream(socket.getOutputStream());
            input = new ObjectInputStream(socket.getInputStream());
        } catch (IOException e) { e.printStackTrace(); }
    }

    @Override
    public void run() {
        try {
            // گرفتن نام کاربری
            Message nameMsg = (Message) input.readObject();
            this.username = nameMsg.getSender();
            System.out.println(username + " وارد چت شد.");

            // اطلاع به بقیه
            Server.broadcast(new Message("SERVER", username + " به جمع ما پیوست!", new Date()), this);

            while (true) {
                Message received = (Message) input.readObject();
                if (received.getContent().equalsIgnoreCase("#exit")) {
                    break;
                }
                Server.broadcast(received, this);
            }

        } catch (SocketException e) {
            System.out.println("ارتباط با " + username + " قطع شد.");
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        } finally {
            if (username != null) {
                Server.broadcast(new Message("SERVER", username + " از چت خارج شد.", new Date()), this);
                Server.removeClient(this);
            }
            try { socket.close(); } catch (IOException e) { e.printStackTrace(); }
        }
    }

    public void sendMessage(Message message) {
        try {
            output.writeObject(message);
            output.flush();
        } catch (IOException e) { e.printStackTrace(); }
    }
}
