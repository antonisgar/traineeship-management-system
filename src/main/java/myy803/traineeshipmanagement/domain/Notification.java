package myy803.traineeshipmanagement.domain;

import jakarta.persistence.*;

@Entity
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String datetime;

    @ManyToOne
    @JoinColumn(name = "sender_username", referencedColumnName = "username")
    private User sender;

    @ManyToOne
    @JoinColumn(name = "receiver_username", referencedColumnName = "username")
    private User receiver;

    private String message;

    public Notification() {}

    public Notification(String theDatetime,User theSender, User theReceiver, String theMessage) {
        this.datetime = theDatetime;
    	this.sender = theSender;
        this.receiver = theReceiver;
        this.message = theMessage;
    }

    public int getId() {
        return this.id;
    }

    public String getDatetime() {
        return this.datetime;
    }

    public void setDatetime(String newDatetime) {
        this.datetime = newDatetime;
    }

    public User getSender() {
        return this.sender;
    }

    public void setSender(User newSender) {
        this.sender = newSender;
    }

    public User getReceiver() {
        return this.receiver;
    }

    public void setReceiver(User newReceiver) {
        this.receiver = newReceiver;
    }

    public String getMessage() {
        return this.message;
    }

    public void setMessage(String newMessage) {
        this.message = newMessage;
    }
}
