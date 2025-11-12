package server;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import dao.FeedbackDAO;
import model1.FeedBack;

public class ClientHandler extends Thread {
    private final Socket socket;

    public ClientHandler(Socket socket) { this.socket = socket; }

    @Override
    public void run() {
        try (ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
             ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream())) {

            Object obj = ois.readObject();
            if (obj instanceof FeedBack) {
                FeedBack fb = (FeedBack) obj;
                boolean saved = FeedbackDAO.saveFeedback(fb);
                oos.writeObject(saved ? "SUCCESS: Feedback saved." : "ERROR: Could not save feedback.");
            } else {
                oos.writeObject("ERROR: Expected FeedBack object.");
            }
            oos.flush();
        } catch (Exception e) {
            System.err.println("[ClientHandler] error: " + e.getMessage());
        } finally {
            try { if (socket != null && !socket.isClosed()) socket.close(); } catch (Exception ignored) {}
        }
    }
}
package server;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;

public class FeedbackServer {
    private ServerSocket serverSocket;
    private volatile boolean running = false;

    // start server; will try small port range
    public void startServer(int requestedPort) throws IOException {
        final int MAX_OFFSET = 10;
        ServerSocket ss = null;
        for (int i = 0; i <= MAX_OFFSET; i++) {
            int p = requestedPort + i;
            try {
                ServerSocket tmp = new ServerSocket();
                tmp.setReuseAddress(true);
                tmp.bind(new InetSocketAddress(p));
                ss = tmp;
                System.out.println("[FeedbackServer] bound to port " + p);
                break;
            } catch (IOException ex) {
                System.out.println("[FeedbackServer] port " + p + " busy: " + ex.getMessage());
            }
        }
        if (ss == null) throw new IOException("Could not bind to any port in range " + requestedPort + "-" + (requestedPort + MAX_OFFSET));
        this.serverSocket = ss;
        this.running = true;

        Thread acceptThread = new Thread(() -> {
            while (running) {
                try {
                    Socket client = serverSocket.accept();
                    new ClientHandler(client).start();
                } catch (IOException e) {
                    if (running) System.err.println("[FeedbackServer] accept error: " + e.getMessage());
                }
            }
            try { if (serverSocket != null && !serverSocket.isClosed()) serverSocket.close(); } catch (IOException ignored) {}
        }, "FeedbackServer-AcceptThread");
        acceptThread.setDaemon(true);
        acceptThread.start();
    }

    public void stopServer() {
        running = false;
        try { if (serverSocket != null && !serverSocket.isClosed()) serverSocket.close(); } catch (IOException ignored) {}
    }

    // optional standalone
    public static void main(String[] args) {
        try {
            FeedbackServer s = new FeedbackServer();
            s.startServer(6000);
            System.out.println("[FeedbackServer] standalone running (port range 6000..6010)");
            synchronized (FeedbackServer.class) { FeedbackServer.class.wait(); }
        } catch (Exception e) { e.printStackTrace(); }
    }
}

