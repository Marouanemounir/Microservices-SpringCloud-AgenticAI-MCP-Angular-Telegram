package ma.enset.creditservice;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class TelegramLien {
    @Id
    private Long chatId;
    private Long customerId;

    protected TelegramLien() {
    }

    TelegramLien(Long chatId, Long customerId) {
        this.chatId = chatId;
        this.customerId = customerId;
    }

    public Long getCustomerId() { return customerId; }
}
