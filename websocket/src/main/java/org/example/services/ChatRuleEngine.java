package org.example.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Simplu motor de reguli (>=10 reguli) bazat pe keyword matching.
 */
public class ChatRuleEngine {

    public record Rule(String keyword, String response) {}

    private final List<Rule> rules = new ArrayList<>();

    public ChatRuleEngine() {
        rules.add(new Rule("buna", "Salut! Cu ce te pot ajuta?"));
        rules.add(new Rule("salut", "Salut! Spune-mi problema și îți răspund."));
        rules.add(new Rule("hei", "Hei! Cum te pot ajuta astăzi?"));
        rules.add(new Rule("max", "Max consumption se setează per device in dashboard. Cere adminului să il ajusteze."));
        rules.add(new Rule("login", "Daca nu te poți autentifica, verifica user/parola sau contactează adminul."));
        rules.add(new Rule("device", "Poți vedea device-urile alocate în secțiunea My Devices. Contactează adminul pentru alocare."));
        rules.add(new Rule("assign", "Doar adminul poate aloca/dezaloca device-uri. Trimite ID-ul device-ului către admin."));
        rules.add(new Rule("alert", "Alertele de overconsumption apar automat pe grafic și în notificări în timp real."));
        rules.add(new Rule("data", "Datele de consum se agregă pe oră. Graficele se actualizează live via WebSocket."));
        rules.add(new Rule("contact", "Ne poți contacta pe email la support@ems.local sau în acest chat."));
    }

    public Optional<Rule> match(String message) {
        if (message == null || message.isBlank()) {
            return Optional.empty();
        }
        String lower = message.toLowerCase(Locale.ROOT);
        return rules.stream().filter(r -> lower.contains(r.keyword())).findFirst();
    }
}
