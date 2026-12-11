package sumdu.edu.ua.travel.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.travel.domain.AppUser;
import sumdu.edu.ua.travel.domain.Role;
import sumdu.edu.ua.travel.repository.AppUserRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final AppUserRepository users;
    private final PasswordEncoder encoder;

    public UserService(AppUserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Transactional
    public AppUser register(String username, String fullName, String password, String repeat) {
        String name = username == null ? "" : username.trim();
        if (!name.matches("[A-Za-z0-9_.-]{3,32}")) {
            throw new BusinessRuleException("Логін: від 3 до 32 латинських літер, цифр, крапки, дефісу або підкреслення");
        }
        if (password == null || password.length() < 6) {
            throw new BusinessRuleException("Пароль має бути не коротшим за 6 символів");
        }
        if (!password.equals(repeat)) {
            throw new BusinessRuleException("Паролі не збігаються");
        }
        if (users.existsByUsernameIgnoreCase(name)) {
            throw new BusinessRuleException("Користувач з логіном " + name + " вже існує");
        }
        String display = fullName == null || fullName.isBlank() ? null : fullName.trim();
        AppUser user = users.save(new AppUser(name, encoder.encode(password), display, Role.USER));
        log.info("New user registered: {}", name);
        return user;
    }

    @Transactional(readOnly = true)
    public List<AppUser> all() {
        return users.findAll(Sort.by("id"));
    }

    @Transactional(readOnly = true)
    public Map<Long, Long> planCounts() {
        Map<Long, Long> result = new HashMap<>();
        for (Object[] row : users.countPlansByUser()) {
            result.put((Long) row[0], (Long) row[1]);
        }
        return result;
    }

    @Transactional
    public void changeRole(long id, Role role, Actor actor) {
        AppUser user = find(id);
        if (user.getId().equals(actor.id()) && role != Role.ADMIN) {
            throw new BusinessRuleException("Не можна забрати права адміністратора в самого себе");
        }
        user.setRole(role);
        log.info("Role of {} changed to {} by {}", user.getUsername(), role, actor.username());
    }

    @Transactional
    public void setEnabled(long id, boolean enabled, Actor actor) {
        AppUser user = find(id);
        if (user.getId().equals(actor.id()) && !enabled) {
            throw new BusinessRuleException("Не можна заблокувати самого себе");
        }
        user.setEnabled(enabled);
        log.info("User {} {} by {}", user.getUsername(), enabled ? "unblocked" : "blocked", actor.username());
    }

    private AppUser find(long id) {
        return users.findById(id).orElseThrow(() -> new NotFoundException("Користувача не знайдено"));
    }
}
