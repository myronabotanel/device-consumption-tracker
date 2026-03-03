package org.example.dtos;

public class ChatRequest {
    private String sessionId;
    private String userId;
    private String message;
    private Boolean useAi;
    private Boolean sendToAdmin;

    public ChatRequest() {
    }

    public ChatRequest(String sessionId, String userId, String message) {
        this.sessionId = sessionId;
        this.userId = userId;
        this.message = message;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Boolean getUseAi() {
        return useAi;
    }

    public void setUseAi(Boolean useAi) {
        this.useAi = useAi;
    }

    public Boolean getSendToAdmin() {
        return sendToAdmin;
    }

    public void setSendToAdmin(Boolean sendToAdmin) {
        this.sendToAdmin = sendToAdmin;
    }
}
