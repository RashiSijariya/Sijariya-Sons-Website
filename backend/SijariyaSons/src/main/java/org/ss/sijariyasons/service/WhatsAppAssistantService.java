package org.ss.sijariyasons.service;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.ss.sijariyasons.model.*;
import org.ss.sijariyasons.repository.*;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class WhatsAppAssistantService {

    private static final Logger log = LoggerFactory.getLogger(WhatsAppAssistantService.class);

    private final FaqRepository faqRepository;
    private final ChatSessionRepository sessionRepository;
    private final WhatsAppEnquiryRepository enquiryRepository;
    private final ConversationLogRepository logRepository;

    public WhatsAppAssistantService(FaqRepository faqRepository,
                                    ChatSessionRepository sessionRepository,
                                    WhatsAppEnquiryRepository enquiryRepository,
                                    ConversationLogRepository logRepository) {
        this.faqRepository = faqRepository;
        this.sessionRepository = sessionRepository;
        this.enquiryRepository = enquiryRepository;
        this.logRepository = logRepository;
    }

    @PostConstruct
    public void seedApprovedFaqs() {
        if (faqRepository.count() == 0) {
            faqRepository.saveAll(List.of(
                new FaqEntry("Hours", "time,timing,open,close,hour,sunday",
                    "What are Sijariya Sons store timings?",
                    "Sijariya Sons (Jawahar Ganj, Gadarwara) is open Mon–Sat from 11:00 AM to 9:00 PM, and Sunday from 11:00 AM to 7:30 PM."),
                new FaqEntry("Delivery", "deliver,delivery,home,colony,ward,shipping",
                    "Do you offer home delivery in Gadarwara?",
                    "Yes! Free same-day delivery across Jawahar Ganj, Rajiv Ward, Station Road & nearby Gadarwara colonies on orders above ₹500."),
                new FaqEntry("Location", "address,location,where,map,jawahar",
                    "Where is the store located?",
                    "We are at Jawahar Ganj, Rajiv Ward, Gadarwara, Madhya Pradesh 487551. Call us at 088394 24190."),
                new FaqEntry("Products", "atta,dal,oil,ghee,tea,price,rate,kirana",
                    "What daily essentials do you stock?",
                    "We stock MP Sharbati Wheat Atta, unpolished pulses, rice, cold-pressed oils, spices, tea, dairy/ghee, and monthly home care kits.")
            ));
        }
    }

    public Map<String, Object> handleIncomingMessage(String phoneNumber, String rawMessage) {
        String phone = (phoneNumber == null || phoneNumber.isBlank()) ? "UNKNOWN" : phoneNumber.trim();
        String msg = (rawMessage == null) ? "" : rawMessage.trim();
        String lower = msg.toLowerCase();

        ChatSession session = sessionRepository.findById(phone).orElseGet(() -> {
            ChatSession s = new ChatSession();
            s.setPhoneNumber(phone);
            return s;
        });

        try {
            // 1. Opt-out / Opt-in Compliance
            if (lower.equals("stop") || lower.equals("unsubscribe")) {
                session.setOptedOut(true);
                session.setStage("OPTED_OUT");
                session.setUpdatedAt(LocalDateTime.now());
                sessionRepository.save(session);
                String reply = "You have been unsubscribed from Sijariya Sons WhatsApp messages. Reply START anytime to re-enable.";
                recordLog(phone, msg, reply, "OPT_OUT");
                return buildResponse(reply, "OPTED_OUT", true);
            }

            if (session.isOptedOut()) {
                if (lower.equals("start")) {
                    session.setOptedOut(false);
                    session.setStage("MENU");
                    sessionRepository.save(session);
                    String reply = "Welcome back to Sijariya Sons, Gadarwara! How can we help you today?";
                    recordLog(phone, msg, reply, "OPT_IN");
                    return buildResponse(reply, "MENU", false);
                }
                return buildResponse("Messaging is paused due to opt-out. Reply START to resume.", "OPTED_OUT", true);
            }

            // 2. Explicit Human Handoff
            if (lower.contains("staff") || lower.contains("human") || lower.contains("owner") || lower.contains("agent")) {
                session.setHumanHandoffActive(true);
                session.setStage("HUMAN_HANDOFF");
                session.setUpdatedAt(LocalDateTime.now());
                sessionRepository.save(session);
                String reply = "Connecting you to our Jawahar Ganj counter staff. Automated replies are paused while a team member reviews your message.";
                recordLog(phone, msg, reply, "HANDOFF_OPEN");
                return buildResponse(reply, "HUMAN_HANDOFF", true);
            }

            if (session.isHumanHandoffActive() && !lower.equals("bot") && !lower.equals("menu")) {
                recordLog(phone, msg, "[Queued for human staff]", "HANDOFF_MESSAGE");
                return buildResponse("Your note has been added to our counter desk inbox. (Reply MENU to return to automated assistant)", "HUMAN_HANDOFF", true);
            }

            // 3. Multi-step Order & Booking Capture Journey
            if ("AWAITING_ITEMS".equals(session.getStage())) {
                session.setDraftItems(msg);
                session.setStage("AWAITING_DELIVERY_OR_SLOT");
                sessionRepository.save(session);
                String reply = "BOOKING".equals(session.getDraftType())
                    ? "Noted your list. What time would you like to collect it at our Jawahar Ganj counter?"
                    : "Got your items! Please share your Gadarwara delivery address (or type PICKUP for counter collection).";
                recordLog(phone, msg, reply, "JOURNEY_STEP");
                return buildResponse(reply, session.getStage(), false);
            }

            if ("AWAITING_DELIVERY_OR_SLOT".equals(session.getStage())) {
                session.setDraftDestinationOrSlot(msg);
                session.setStage("AWAITING_CONFIRMATION");
                sessionRepository.save(session);
                String label = "BOOKING".equals(session.getDraftType()) ? "Pickup Booking" : "Grocery Order";
                String reply = String.format(
                    "Please review your %s:\n• Items: %s\n• Address/Slot: %s\n\nReply YES to submit for human confirmation, or CANCEL to discard.",
                    label, session.getDraftItems(), session.getDraftDestinationOrSlot()
                );
                recordLog(phone, msg, reply, "JOURNEY_REVIEW");
                return buildResponse(reply, session.getStage(), false);
            }

            if ("AWAITING_CONFIRMATION".equals(session.getStage())) {
                if (lower.equals("yes") || lower.equals("confirm")) {
                    String reqId = "REQ-" + (1000 + new Random().nextInt(9000));
                    WhatsAppEnquiry enquiry = new WhatsAppEnquiry();
                    enquiry.setId(reqId);
                    enquiry.setPhoneNumber(phone);
                    enquiry.setType(session.getDraftType());
                    enquiry.setItems(session.getDraftItems());
                    enquiry.setDestinationOrSlot(session.getDraftDestinationOrSlot());
                    enquiryRepository.save(enquiry);

                    session.setStage("MENU");
                    session.setDraftItems(null);
                    session.setDraftDestinationOrSlot(null);
                    sessionRepository.save(session);

                    String reply = "Thank you! Request " + reqId + " is now with our Sijariya Sons counter staff for stock & bill confirmation.";
                    recordLog(phone, msg, reply, "CAPTURED_REQUEST");
                    return buildResponse(reply, "MENU", false);
                } else {
                    session.setStage("MENU");
                    sessionRepository.save(session);
                    String reply = "Enquiry cancelled. How else can we help you today?";
                    recordLog(phone, msg, reply, "JOURNEY_CANCELLED");
                    return buildResponse(reply, "MENU", false);
                }
            }

            // 4. Start Order or Pickup Booking
            if (lower.contains("pickup") || lower.contains("book") || lower.contains("slot")) {
                session.setHumanHandoffActive(false);
                session.setDraftType("BOOKING");
                session.setStage("AWAITING_ITEMS");
                sessionRepository.save(session);
                String reply = "Let's reserve a counter pickup slot. Please type the items and quantities you need.";
                recordLog(phone, msg, reply, "JOURNEY_START");
                return buildResponse(reply, "AWAITING_ITEMS", false);
            }

            if (lower.contains("order") || lower.contains("buy") || lower.contains("need")) {
                session.setHumanHandoffActive(false);
                session.setDraftType("ORDER");
                session.setStage("AWAITING_ITEMS");
                sessionRepository.save(session);
                String reply = "Happy to help with your grocery order! Please list the items and quantities (e.g., 5kg Sharbati Atta, 2kg Toor Dal).";
                recordLog(phone, msg, reply, "JOURNEY_START");
                return buildResponse(reply, "AWAITING_ITEMS", false);
            }

            // 5. Approved FAQ Store Lookup
            for (FaqEntry faq : faqRepository.findByActiveTrue()) {
                for (String kw : faq.getKeywords().split(",")) {
                    if (lower.contains(kw.trim().toLowerCase())) {
                        session.setHumanHandoffActive(false);
                        session.setStage("MENU");
                        sessionRepository.save(session);
                        recordLog(phone, msg, faq.getApprovedAnswer(), "FAQ_MATCH");
                        return buildResponse(faq.getApprovedAnswer(), "MENU", false);
                    }
                }
            }

            // 6. Safe Fallback
            String fallback = "Welcome to Sijariya Sons, Gadarwara! Ask about store timings, home delivery, product rates, or reply 'Place Order', 'Book Pickup', or 'Talk to staff'.";
            recordLog(phone, msg, fallback, "FALLBACK");
            return buildResponse(fallback, "MENU", false);

        } catch (Exception ex) {
            log.error("WhatsApp Assistant error for {}: {}", phone, ex.getMessage(), ex);
            recordLog(phone, msg, "Error handled gracefully", "ERROR");
            return buildResponse("Sorry, our automated desk hit a temporary snag. Please call 088394 24190 or reply STAFF.", "ERROR", true);
        }
    }

    private void recordLog(String phone, String inbound, String outbound, String eventType) {
        ConversationLog entry = new ConversationLog();
        entry.setPhoneNumber(phone);
        entry.setInboundMessage(inbound);
        entry.setOutboundReply(outbound);
        entry.setEventType(eventType);
        logRepository.save(entry);
    }

    private Map<String, Object> buildResponse(String reply, String stage, boolean systemNotice) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("reply", reply);
        map.put("stage", stage);
        map.put("systemNotice", systemNotice);
        return map;
    }
}
