package RosterApp.Repository;

import RosterApp.Modal.Roster;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.Optional;

public interface RosterRepository extends JpaRepository<Roster, Long> {
    Optional<Roster> findByYearAndMonth(Integer year, Integer month);

}
