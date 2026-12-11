package sumdu.edu.ua.travel.security;

import org.springframework.security.core.Authentication;
import sumdu.edu.ua.travel.service.Actor;

public final class Actors {

    private Actors() {
    }

    public static Actor of(Authentication auth) {
        if (auth != null && auth.getPrincipal() instanceof AppUserPrincipal principal) {
            return principal.toActor();
        }
        return Actor.GUEST;
    }
}
