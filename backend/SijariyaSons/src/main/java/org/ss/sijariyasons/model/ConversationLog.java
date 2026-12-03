package org.ss.sijariyasons.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "whatsapp_conversation_logs")
public class ConversationLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String phoneNumber;

    @Column(length = 1500)
    private String inboundMessage;

    @Column(length = 2000)
    private String outboundReply;

    private String eventType; // FAQ_MATCH, CAPTURED_REQUEST, HANDOFF_OPEN, OPT_OUT, ERROR
    private LocalDateTime timestamp = LocalDateTime.now();

    public Long getId() { return id; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getInboundMessage() { return inboundMessage; }
    public void setInboundMessage(String inboundMessage) { this.inboundMessage = inboundMessage; }
    public String getOutboundReply() { return outboundReply; }
    public void setOutboundReply(String outboundReply) { this.outboundReply = outboundReply; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
