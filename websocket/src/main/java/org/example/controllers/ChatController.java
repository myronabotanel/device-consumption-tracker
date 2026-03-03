package org.example.controllers;

import org.example.dtos.ChatMessage;
import org.example.dtos.ChatRequest;
import org.example.services.AiSupportService;
import org.example.services.ChatRuleEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ChatController.class);

    private final SimpMessagingTemplate messagingTemplate;
    private final AiSupportService aiSupportService;
    private final ChatRuleEngine ruleEngine;

    public ChatController(SimpMessagingTemplate messagingTemplate, AiSupportService aiSupportService) {
        this.messagingTemplate = messagingTemplate;
        this.aiSupportService = aiSupportService;
        this.ruleEngine = new ChatRuleEngine();
    }

    /**
     * User trimite mesaj
     * - Mode 1: Rule-based (useAi=false, sendToAdmin=false)
     * - Mode 2: AI Support (useAi=true, sendToAdmin=false)
     * - Mode 3: Admin Support (useAi=false, sendToAdmin=true)
     */
    @PostMapping("/message")
    public ResponseEntity<ChatMessage> handleMessage(@RequestBody ChatRequest request) {
        String sessionId = request.getSessionId();
        String userId = request.getUserId();
        String message = request.getMessage();
        Boolean useAi = request.getUseAi() != null && request.getUseAi();
        Boolean sendToAdmin = request.getSendToAdmin() != null && request.getSendToAdmin();

        LOGGER.info("Message from user {} in session {}: {} (useAi={}, sendToAdmin={})",
                userId, sessionId, message, useAi, sendToAdmin);

        // 1. Trimite mesajul user-ului pe propriul topic
        ChatMessage userMessage = new ChatMessage();
        userMessage.setSessionId(sessionId);
        userMessage.setSender(userId);
        userMessage.setContent(message);
        userMessage.setAutomated(false);
        userMessage.setType("USER_MESSAGE");

        messagingTemplate.convertAndSend("/topic/chat/" + sessionId, userMessage);

        // 2. Dacă user vrea să vorbească cu admin
        if (sendToAdmin) {
            LOGGER.info("Forwarding message to admin from session {}", sessionId);

            // Trimite mesajul către topic-ul admin
            ChatMessage adminNotification = new ChatMessage();
            adminNotification.setSessionId(sessionId);
            adminNotification.setSender(userId);
            adminNotification.setContent(message);
            adminNotification.setAutomated(false);
            adminNotification.setType("USER_TO_ADMIN");

            messagingTemplate.convertAndSend("/topic/admin/messages", adminNotification);

            // Trimite confirmare către user
            ChatMessage confirmationMessage = new ChatMessage();
            confirmationMessage.setSessionId(sessionId);
            confirmationMessage.setSender("system");
            confirmationMessage.setContent("Mesajul tău a fost trimis către un admin. Vei primi răspuns în curând.");
            confirmationMessage.setAutomated(true);
            confirmationMessage.setType("SYSTEM_MESSAGE");

            messagingTemplate.convertAndSend("/topic/chat/" + sessionId, confirmationMessage);

            return ResponseEntity.ok(userMessage);
        }

        // 3. Dacă user vrea AI
        if (useAi) {
            LOGGER.info("Generating AI response for session {}", sessionId);

            Optional<String> aiReply = aiSupportService.generateReply(message);

            if (aiReply.isPresent()) {
                ChatMessage aiMessage = new ChatMessage();
                aiMessage.setSessionId(sessionId);
                aiMessage.setSender("support-ai");
                aiMessage.setContent(aiReply.get());
                aiMessage.setAutomated(true);
                aiMessage.setType("AI_RESPONSE");

                messagingTemplate.convertAndSend("/topic/chat/" + sessionId, aiMessage);

                LOGGER.info("AI response sent for session {}", sessionId);
            } else {
                // AI failed - fallback to rules
                ChatMessage fallbackMessage = createFallbackMessage(sessionId, message);
                messagingTemplate.convertAndSend("/topic/chat/" + sessionId, fallbackMessage);
            }

            return ResponseEntity.ok(userMessage);
        }

        // 4. Mode default: Rule-based
        LOGGER.info("Using rule-based response for session {}", sessionId);

        Optional<ChatRuleEngine.Rule> matchedRule = ruleEngine.match(message);

        if (matchedRule.isPresent()) {
            ChatMessage ruleMessage = new ChatMessage();
            ruleMessage.setSessionId(sessionId);
            ruleMessage.setSender("support-bot");
            ruleMessage.setContent(matchedRule.get().response());
            ruleMessage.setRuleMatched(matchedRule.get().keyword());
            ruleMessage.setAutomated(true);
            ruleMessage.setType("RULE_RESPONSE");

            messagingTemplate.convertAndSend("/topic/chat/" + sessionId, ruleMessage);

            LOGGER.info("Rule matched: {} for session {}", matchedRule.get().keyword(), sessionId);
        } else {
            // No rule matched
            ChatMessage noRuleMessage = new ChatMessage();
            noRuleMessage.setSessionId(sessionId);
            noRuleMessage.setSender("support-bot");
            noRuleMessage.setContent("Nu am un răspuns automat pentru întrebarea ta. Activează 'Folosește AI' sau 'Consultă un admin' pentru ajutor personalizat.");
            noRuleMessage.setRuleMatched("NO_RULE");
            noRuleMessage.setAutomated(true);
            noRuleMessage.setType("NO_RULE");

            messagingTemplate.convertAndSend("/topic/chat/" + sessionId, noRuleMessage);

            LOGGER.info("No rule matched for session {}", sessionId);
        }

        return ResponseEntity.ok(userMessage);
    }

    /**
     * Admin trimite răspuns către un user specific
     */
    @PostMapping("/admin/reply")
    public ResponseEntity<ChatMessage> adminReply(@RequestBody ChatRequest request) {
        String sessionId = request.getSessionId();
        String message = request.getMessage();
        String adminId = request.getUserId();

        LOGGER.info("Admin {} reply to session {}: {}", adminId, sessionId, message);

        ChatMessage adminMessage = new ChatMessage();
        adminMessage.setSessionId(sessionId);
        adminMessage.setSender("admin-" + adminId);
        adminMessage.setContent(message);
        adminMessage.setAutomated(false);
        adminMessage.setType("ADMIN_REPLY");

        // Trimite către user
        messagingTemplate.convertAndSend("/topic/chat/" + sessionId, adminMessage);

        // Trimite către admin (ca să vadă propriul mesaj)
        messagingTemplate.convertAndSend("/topic/admin/messages", adminMessage);

        return ResponseEntity.ok(adminMessage);
    }

    private ChatMessage createFallbackMessage(String sessionId, String originalMessage) {
        ChatMessage fallback = new ChatMessage();
        fallback.setSessionId(sessionId);
        fallback.setSender("support-bot");
        fallback.setContent("AI-ul nu este disponibil momentan. Folosește 'Consultă un admin' pentru ajutor personalizat.");
        fallback.setAutomated(true);
        fallback.setType("AI_FALLBACK");
        return fallback;
    }
}