package chat;



import java.io.Serializable;
import java.util.Date;


public class Message implements Serializable {
    private static final long serialVersionUID = 1L;
    private String sender;
    private String content;
    private Date date;

    public Message(String sender, String content, Date date) {
        this.sender = sender;
        this.content = content;
        this.date = date;
    }

    public String getSender() { return sender; }
    public String getContent() { return content; }
    public Date getDate() { return date; }

    @Override
    public String toString() {
        return "[" + date + "] " + sender + ": " + content;
    }
}