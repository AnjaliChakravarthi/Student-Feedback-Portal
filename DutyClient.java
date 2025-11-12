package client;
import model1.FeedBack;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class FeedbackClient {
    private String host = "localhost";
    private int port = 6000;

    public FeedbackClient() {}
    public FeedbackClient(String host, int port) { this.host = host; this.port = port; }

    // static convenience (used by UI)
    public static String sendFeedback(FeedBack fb) {
        return new FeedbackClient().sendFeedbackInstance(fb);
    }

    public String sendFeedbackInstance(FeedBack fb) {
        try (Socket socket = new Socket(host, port);
             ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream ois = new ObjectInputStream(socket.getInputStream())) {
            oos.writeObject(fb);
            oos.flush();
            Object resp = ois.readObject();
            return resp == null ? "No response" : resp.toString();
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }
}

