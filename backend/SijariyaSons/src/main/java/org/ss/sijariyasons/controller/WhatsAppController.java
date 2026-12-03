package org.ss.sijariyasons.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.ss.sijariyasons.model.ConversationLog;
import org.ss.sijariyasons.model.FaqEntry;
import org.ss.sijariyasons.model.WhatsAppEnquiry;
import org.ss.sijariyasons.repository.ConversationLogRepository;
import org.ss.sijariyasons.repository.FaqRepository;
import org.ss.sijariyasons.repository.WhatsAppEnquiryRepository;
import org.ss.sijariyasons.service.WhatsAppAssistantService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/whatsapp")
@CrossOrigin(origins = "*")
public class WhatsAppController {

    private final WhatsAppAssistantService assistantService;
    private final WhatsAppEnquiryRepository enquiryRepository;
    private final ConversationLogRepository logRepository;
    private final FaqRepository faqRepository;

    @Value("${whatsapp.verify.token:sijariya_sons_verify_2026}")
    private String verifyToken;

    public WhatsAppController(WhatsAppAssistantService assistantService,
                              WhatsAppEnquiryRepository enquiryRepository,
                              ConversationLogRepository logRepository,
                              FaqRepository faqRepository) {
        this.assistantService = assistantService;
        this.enquiryRepository = enquiryRepository;
        this.logRepository = logRepository;
        this.faqRepository = faqRepository;
    }

    // Step 3: Simulated Chat Endpoint for Frontend Prototype
    @PostMapping("/simulate")
    public ResponseEntity<Map<String, Object>> simulateChat(@RequestBody Map<String, String> payload) {
        String phone = payload.getOrDefault("phoneNumber", "+91 98260 44120");
        String message = payload.getOrDefault("message", "");
        return ResponseEntity.ok(assistantService.handleIncomingMessage(phone, message));
    }

    // Step 4: Meta WhatsApp Cloud API Webhook Verification (Test & Live Environment)
    @GetMapping("/webhook")
    public ResponseEntity<String> verifyWebhook(
            @RequestParam(name = "hub.mode", required = false) String mode,
            @RequestParam(name = "hub.verify_token", required = false) String token,
            @RequestParam(name = "hub.challenge", required = false) String challenge) {
        if ("subscribe".equals(mode) && verifyToken.equals(token)) {
            return ResponseEntity.ok(challenge);
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Invalid verify token");
    }

    // Step 4: Meta WhatsApp Cloud API Incoming Message Webhook
    @PostMapping("/webhook")
    @SuppressWarnings("unchecked")
    public ResponseEntity<Map<String, Object>> receiveWebhook(@RequestBody Map<String, Object> body) {
        try {
            List<Map<String, Object>> entries = (List<Map<String, Object>>) body.get("entry");
            if (entries != null && !entries.isEmpty()) {
                List<Map<String, Object>> changes = (List<Map<String, Object>>) entries.get(0).get("changes");
                Map<String, Object> value = (Map<String, Object>) changes.get(0).get("value");
                List<Map<String, Object>> messages = (List<Map<String, Object>>) value.get("messages");
                if (messages != null && !messages.isEmpty()) {
                    Map<String, Object> msgObj = messages.get(0);
                    String from = (String) msgObj.get("from");
                    Map<String, Object> textObj = (Map<String, Object>) msgObj.get("text");
                    String text = textObj != null ? (String) textObj.get("body") : "";
                    return ResponseEntity.ok(assistantService.handleIncomingMessage(from, text));
                }
            }
            return ResponseEntity.ok(Map.of("status", "ignored_non_message_event"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("status", "logged_error", "detail", e.getMessage()));
        }
    }

    // Step 5: Staff Desk Endpoints (Human Handoff, Confirmations, Logs, FAQs)
    @GetMapping("/requests")
    public List<WhatsAppEnquiry> getCapturedRequests() {
        return enquiryRepository.findAllByOrderByCreatedAtDesc();
    }

    @PostMapping("/requests/{id}/confirm")
    public ResponseEntity<WhatsAppEnquiry> confirmRequest(@PathVariable String id) {
        return enquiryRepository.findById(id).map(req -> {
            req.setStatus("CONFIRMED");
            return ResponseEntity.ok(enquiryRepository.save(req));
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/logs")
    public List<ConversationLog> getConversationLogs() {
        return logRepository.findTop50ByOrderByTimestampDesc();
    }

    @GetMapping("/faqs")
    public List<FaqEntry> getApprovedFaqs() {
        return faqRepository.findByActiveTrue();
    }
}
