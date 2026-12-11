package sumdu.edu.ua.travel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import sumdu.edu.ua.travel.domain.AppUser;
import sumdu.edu.ua.travel.domain.Role;

import java.util.List;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsernameIgnoreCase(String username);

    boolean existsByUsernameIgnoreCase(String username);

    long countByRole(Role role);

    @Query("select u.id, count(p) from AppUser u left join TravelPlan p on p.owner = u group by u.id")
    List<Object[]> countPlansByUser();
}
