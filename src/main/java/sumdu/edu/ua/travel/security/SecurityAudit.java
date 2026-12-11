package sumdu.edu.ua.travel.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.security.authorization.event.AuthorizationDeniedEvent;
import org.springframework.stereotype.Component;

@Component
public class SecurityAudit {

    private static final Logger log = LoggerFactory.getLogger(SecurityAudit.class);

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent e) {
        log.info("LOGIN ok: {}", e.getAuthentication().getName());
    }

    @EventListener
    public void onFailure(AbstractAuthenticationFailureEvent e) {
        log.warn("LOGIN failed: {} ({})", e.getAuthentication().getName(), e.getException().getMessage());
    }

    @EventListener
    public void onLogout(LogoutSuccessEvent e) {
        log.info("LOGOUT: {}", e.getAuthentication().getName());
    }

    @EventListener
    public void onDenied(AuthorizationDeniedEvent<?> e) {
        var auth = e.getAuthentication().get();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
            log.warn("ACCESS denied for {}", auth.getName());
        }
    }
}
