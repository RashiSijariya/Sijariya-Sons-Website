package org.ss.sijariyasons.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "whatsapp_enquiries")
public class WhatsAppEnquiry {
    @Id
    private String id; // e.g., REQ-4821

    private String phoneNumber;
    private String type; // ORDER or BOOKING

    @Column(length = 1500)
    private String items;

    @Column(length = 500)
    private String destinationOrSlot;

    private String status = "PENDING_HUMAN_CONFIRMATION";
    private LocalDateTime createdAt = LocalDateTime.now();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getItems() { return items; }
    public void setItems(String items) { this.items = items; }
    public String getDestinationOrSlot() { return destinationOrSlot; }
    public void setDestinationOrSlot(String destinationOrSlot) { this.destinationOrSlot = destinationOrSlot; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
