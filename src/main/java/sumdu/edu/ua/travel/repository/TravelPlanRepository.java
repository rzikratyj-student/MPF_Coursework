package sumdu.edu.ua.travel.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sumdu.edu.ua.travel.domain.TravelPlan;

import java.util.Optional;
import java.util.UUID;

public interface TravelPlanRepository extends JpaRepository<TravelPlan, UUID>, JpaSpecificationExecutor<TravelPlan> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from TravelPlan p where p.id = :id")
    Optional<TravelPlan> findForUpdate(@Param("id") UUID id);

    long countByPublicPlanTrue();
}
