package org.example.dtos;

public class ChatMessage {
    private String sessionId;
    private String sender;
    private String content;
    private String ruleMatched;
    private boolean automated;
    private String type; // USER_MESSAGE or AUTO_REPLY

    public ChatMessage() {
    }

    public ChatMessage(String sessionId, String sender, String content, String ruleMatched, boolean automated, String type) {
        this.sessionId = sessionId;
        this.sender = sender;
        this.content = content;
        this.ruleMatched = ruleMatched;
        this.automated = automated;
        this.type = type;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getRuleMatched() {
        return ruleMatched;
    }

    public void setRuleMatched(String ruleMatched) {
        this.ruleMatched = ruleMatched;
    }

    public boolean isAutomated() {
        return automated;
    }

    public void setAutomated(boolean automated) {
        this.automated = automated;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
