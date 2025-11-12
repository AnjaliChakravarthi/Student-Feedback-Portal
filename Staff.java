package model1;
import java.io.Serializable;
public class FeedBack implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String studentName;
    private String subject;
    private String comments;
    private int rating;
    // Constructor for new feedback (no id)
    public FeedBack(String studentName, String subject, int rating, String comments) {
        this.studentName = studentName;
        this.subject = subject;
        this.rating = rating;
        this.comments = comments;
    }

    // Constructor when reading from DB (with id)
    public FeedBack(int id, String studentName, String subject, int rating, String comments) {
        this(studentName, subject, rating, comments);
        this.id = id;
   // Getters
    public int getId() { return id; }
    public String getStudentName() { return studentName; }
    public String getSubject() { return subject; }
    public String getComments() { return comments; }
    public int getRating() { return rating; }
    @Override
    public String toString() {
        return studentName + " | " + subject + " | " + rating + " | " + comments;
    }
}

