package sumdu.edu.ua.travel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sumdu.edu.ua.travel.domain.Location;

import java.util.List;
import java.util.UUID;

public interface LocationRepository extends JpaRepository<Location, UUID> {

    List<Location> findByPlanIdOrderByVisitOrderAsc(UUID planId);

    @Query("select coalesce(max(l.visitOrder), 0) from Location l where l.plan.id = :planId")
    int maxOrder(@Param("planId") UUID planId);
}
