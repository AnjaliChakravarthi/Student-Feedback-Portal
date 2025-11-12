package ui;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import client.FeedbackClient;
import model1.FeedBack;
import server.FeedbackServer;

public class FeedbackUI extends JFrame implements ActionListener {
    private JTextField txtName, txtSubject;
    private JTextArea txtComments;
    private JComboBox<Integer> ratingBox;
    private JButton btnSubmit, btnAdmin;

    private static final int SERVER_PORT = 6000;

    public FeedbackUI() {
        super("Student Feedback Portal");
        buildUI();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 360);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void buildUI() {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 8, 6, 8);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.weightx = 0.25;
        form.add(new JLabel("Student Name:"), c);
        c.gridx = 1; c.weightx = 0.75;
        txtName = new JTextField(); form.add(txtName, c);

        c.gridx = 0; c.gridy++;
        c.weightx = 0.25; form.add(new JLabel("Subject:"), c);
        c.gridx = 1; c.weightx = 0.75;
        txtSubject = new JTextField(); form.add(txtSubject, c);

        c.gridx = 0; c.gridy++;
        c.weightx = 0.25; form.add(new JLabel("Rating:"), c);
        c.gridx = 1; c.weightx = 0.75;
        ratingBox = new JComboBox<>(new Integer[]{1,2,3,4,5});
        form.add(ratingBox, c);

        c.gridx = 0; c.gridy++;
        c.weightx = 0.25; c.anchor = GridBagConstraints.NORTH;
        form.add(new JLabel("Comments:"), c);
        c.gridx = 1; c.weightx = 0.75;
        txtComments = new JTextArea(4, 20);
        txtComments.setLineWrap(true); txtComments.setWrapStyleWord(true);
        form.add(new JScrollPane(txtComments), c);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        btnSubmit = new JButton("Submit");
        btnAdmin  = new JButton("Admin Dashboard");
        buttons.add(btnSubmit);
        buttons.add(btnAdmin);

        btnSubmit.addActionListener(this);
        btnAdmin.addActionListener(e -> SwingUtilities.invokeLater(() -> new AdminUI()));

        getContentPane().setLayout(new BorderLayout(8, 8));
        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnSubmit) {
            submitFeedback();
        }
    }

    private void submitFeedback() {
        String name = txtName.getText().trim();
        String subject = txtSubject.getText().trim();
        int rating = (Integer) ratingBox.getSelectedItem();
        String comments = txtComments.getText().trim();

        if (name.isEmpty() || subject.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Student Name and Subject.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        FeedBack fb = new FeedBack(name, subject, rating, comments);

        // send to embedded server (the UI started it in main)
        String response = FeedbackClient.sendFeedback(fb);
        JOptionPane.showMessageDialog(this, response);
        if (response != null && response.toLowerCase().contains("success")) clearForm();
    }

    private void clearForm() {
        txtName.setText("");
        txtSubject.setText("");
        txtComments.setText("");
        ratingBox.setSelectedIndex(0);
    }

    // Run this class in Eclipse (Run As -> Java Application)
    public static void main(String[] args) {
        // start embedded server in background
        Thread serverStarter = new Thread(() -> {
            FeedbackServer server = new FeedbackServer();
            try {
                server.startServer(SERVER_PORT); // tries SERVER_PORT..SERVER_PORT+10
                System.out.println("[Embedded Server] started (requested port: " + SERVER_PORT + ")");
            } catch (Exception ex) {
                System.err.println("[Embedded Server] failed to start: " + ex.getMessage());
            }
        }, "Embedded-FeedbackServer-Starter");
        serverStarter.setDaemon(true);
        serverStarter.start();

        // short delay so server can bind before UI tries to connect
        try { Thread.sleep(250); } catch (InterruptedException ignored) {}

        SwingUtilities.invokeLater(() -> new FeedbackUI());
    }
}
