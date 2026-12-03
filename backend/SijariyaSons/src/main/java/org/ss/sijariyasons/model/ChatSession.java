package org.ss.sijariyasons.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "whatsapp_sessions")
public class ChatSession {
    @Id
    private String phoneNumber;

    private String stage = "MENU"; // MENU, AWAITING_ITEMS, AWAITING_DELIVERY_OR_SLOT, AWAITING_CONFIRMATION, HUMAN_HANDOFF, OPTED_OUT
    private String draftType; // ORDER or BOOKING

    @Column(length = 1000)
    private String draftItems;

    @Column(length = 500)
    private String draftDestinationOrSlot;

    private boolean optedOut = false;
    private boolean humanHandoffActive = false;
    private LocalDateTime updatedAt = LocalDateTime.now();

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getStage() { return stage; }
    public void setStage(String stage) { this.stage = stage; }
    public String getDraftType() { return draftType; }
    public void setDraftType(String draftType) { this.draftType = draftType; }
    public String getDraftItems() { return draftItems; }
    public void setDraftItems(String draftItems) { this.draftItems = draftItems; }
    public String getDraftDestinationOrSlot() { return draftDestinationOrSlot; }
    public void setDraftDestinationOrSlot(String draftDestinationOrSlot) { this.draftDestinationOrSlot = draftDestinationOrSlot; }
    public boolean isOptedOut() { return optedOut; }
    public void setOptedOut(boolean optedOut) { this.optedOut = optedOut; }
    public boolean isHumanHandoffActive() { return humanHandoffActive; }
    public void setHumanHandoffActive(boolean humanHandoffActive) { this.humanHandoffActive = humanHandoffActive; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
