package RosterApp.Repository;

import RosterApp.Modal.RosterEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RosterEntryRepository extends JpaRepository<RosterEntry, Long> {
    List<RosterEntry> findByRosterId(Long rosterId);
    void deleteByTeam_Id(Long teamId);
}
