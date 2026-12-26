package ma.enset.notificationservice;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class NotificationController {
    private final NotificationRepository repository;

    public NotificationController(NotificationRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/notifications")
    @PreAuthorize("hasRole('CLIENT')")
    public List<Notification> mesNotifications(JwtAuthenticationToken auth) {
        Number id = auth.getToken().getClaim("customer_id");
        return repository.findByCustomerIdOrderByDateDesc(id.longValue());
    }
}
