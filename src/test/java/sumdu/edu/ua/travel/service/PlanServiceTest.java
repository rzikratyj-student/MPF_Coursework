package sumdu.edu.ua.travel.service;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;
import sumdu.edu.ua.travel.domain.AppUser;
import sumdu.edu.ua.travel.domain.Location;
import sumdu.edu.ua.travel.domain.Role;
import sumdu.edu.ua.travel.domain.TravelPlan;
import sumdu.edu.ua.travel.repository.AppUserRepository;
import sumdu.edu.ua.travel.repository.TravelPlanRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PlanServiceTest {

    private TravelPlanRepository plans;
    private AppUserRepository users;
    private PlanService service;

    private AppUser olena;
    private final Actor olenaActor = new Actor(2L, "olena", false);
    private final Actor petroActor = new Actor(3L, "petro", false);
    private final Actor admin = new Actor(1L, "admin", true);

    @BeforeEach
    void setUp() {
        plans = mock(TravelPlanRepository.class);
        users = mock(AppUserRepository.class);
        service = new PlanService(plans, users, new SimpleMeterRegistry());
        olena = new AppUser("olena", "x", "Олена", Role.USER);
        ReflectionTestUtils.setField(olena, "id", 2L);
        when(users.findById(2L)).thenReturn(Optional.of(olena));
        when(plans.save(any(TravelPlan.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private TravelPlan planOfOlena(boolean isPublic) {
        TravelPlan plan = new TravelPlan(olena);
        ReflectionTestUtils.setField(plan, "id", UUID.randomUUID());
        plan.setTitle("Карпати");
        plan.setCurrency("UAH");
        plan.setPublicPlan(isPublic);
        when(plans.findById(plan.getId())).thenReturn(Optional.of(plan));
        return plan;
    }

    private static PlanData data(LocalDate start, LocalDate end, String budget, String currency, Integer version) {
        return new PlanData("Карпати", null, start, end, budget == null ? null : new BigDecimal(budget), currency, false, version);
    }

    @Test
    void endBeforeStartIsRejected() {
        var bad = data(LocalDate.of(2027, 2, 10), LocalDate.of(2027, 2, 5), "100", "UAH", null);
        assertThrows(BusinessRuleException.class, () -> service.create(olenaActor, bad));
        verify(plans, never()).save(any());
    }

    @Test
    void wrongCurrencyIsRejected() {
        var bad = data(null, null, null, "гривня", null);
        assertThrows(BusinessRuleException.class, () -> service.create(olenaActor, bad));
    }

    @Test
    void guestCanNotCreatePlan() {
        var ok = data(null, null, null, "UAH", null);
        assertThrows(AccessDeniedException.class, () -> service.create(Actor.GUEST, ok));
    }

    @Test
    void createdPlanBelongsToAuthorAndCurrencyIsUpperCase() {
        TravelPlan saved = service.create(olenaActor, data(null, null, "500", "eur", null));
        assertEquals("EUR", saved.getCurrency());
        assertTrue(saved.isOwnedBy(2L));
    }

    @Test
    void otherUserCanNotEditPlan() {
        TravelPlan plan = planOfOlena(true);
        var change = data(null, null, null, "UAH", 1);
        assertThrows(AccessDeniedException.class, () -> service.update(plan.getId(), petroActor, change));
    }

    @Test
    void adminCanEditAnyPlan() {
        TravelPlan plan = planOfOlena(false);
        service.update(plan.getId(), admin, new PlanData("Нова назва", null, null, null, null, "UAH", false, 1));
        assertEquals("Нова назва", plan.getTitle());
    }

    @Test
    void staleVersionGivesConflict() {
        TravelPlan plan = planOfOlena(false);
        var old = data(null, null, null, "UAH", 0);
        assertThrows(VersionConflictException.class, () -> service.update(plan.getId(), olenaActor, old));
    }

    @Test
    void privatePlanIsHiddenFromOthers() {
        TravelPlan plan = planOfOlena(false);
        assertThrows(NotFoundException.class, () -> service.getForView(plan.getId(), petroActor));
        assertThrows(NotFoundException.class, () -> service.getForView(plan.getId(), Actor.GUEST));
        assertEquals(plan, service.getForView(plan.getId(), admin));
    }

    @Test
    void publicPlanIsVisibleToGuest() {
        TravelPlan plan = planOfOlena(true);
        assertEquals(plan, service.getForView(plan.getId(), Actor.GUEST));
    }

    @Test
    void copyIsPrivateAndBelongsToNewOwner() {
        TravelPlan plan = planOfOlena(true);
        Location l = new Location(plan, 1);
        l.setName("Яремче");
        plan.getLocations().add(l);
        AppUser petro = new AppUser("petro", "x", null, Role.USER);
        ReflectionTestUtils.setField(petro, "id", 3L);
        when(users.findById(3L)).thenReturn(Optional.of(petro));

        TravelPlan copy = service.copy(plan.getId(), petroActor);

        assertTrue(copy.isOwnedBy(3L));
        assertFalse(copy.isPublicPlan());
        assertEquals("Карпати (копія)", copy.getTitle());
        assertEquals(1, copy.getLocations().size());
    }

    @Test
    void summaryCountsBudgetAndWarnings() {
        TravelPlan plan = planOfOlena(false);
        plan.setStartDate(LocalDate.of(2027, 5, 1));
        plan.setEndDate(LocalDate.of(2027, 5, 3));
        plan.setBudget(new BigDecimal("1000"));
        Location a = new Location(plan, 1);
        a.setName("А");
        a.setBudget(new BigDecimal("700"));
        a.setArrivalDate(Zones.toOffset(LocalDateTime.of(2027, 5, 1, 10, 0)));
        a.setDepartureDate(Zones.toOffset(LocalDateTime.of(2027, 5, 2, 12, 0)));
        Location b = new Location(plan, 2);
        b.setName("Б");
        b.setBudget(new BigDecimal("500"));
        b.setArrivalDate(Zones.toOffset(LocalDateTime.of(2027, 5, 2, 10, 0)));
        b.setDepartureDate(Zones.toOffset(LocalDateTime.of(2027, 5, 4, 10, 0)));
        plan.getLocations().add(a);
        plan.getLocations().add(b);

        PlanSummary s = service.summarize(plan);

        assertEquals(3L, s.days());
        assertEquals(new BigDecimal("1200"), s.locationsBudget());
        assertEquals(new BigDecimal("-200"), s.remaining());
        assertTrue(s.overBudget());
        assertEquals(new BigDecimal("333.33"), s.perDay());
        assertEquals(3, s.warnings().size());
    }

    @Test
    void summaryWithoutDatesHasNoDays() {
        TravelPlan plan = planOfOlena(false);
        PlanSummary s = service.summarize(plan);
        assertNull(s.days());
        assertNull(s.remaining());
        assertTrue(s.warnings().isEmpty());
    }
}
