//package RosterApp.Repository;
//
//import RosterApp.Modal.Team;
//import org.springframework.data.jpa.repository.JpaRepository;
//
//import java.util.Collection;
//import java.util.List;
//import java.util.Optional;
//
//public interface TeamRepository extends JpaRepository<Team, Long> {
//    Optional<Team> findByCode(String code);
//
//    // for conflict check (member can be in only one team)
//    List<Team> findByMembers_IdIn(Collection<Long> memberIds);
//
//    // ✅ only active teams for listing
//    List<Team> findByActiveTrueOrderByCodeAsc();
//}

package RosterApp.Repository;

import RosterApp.Modal.Team;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TeamRepository extends JpaRepository<Team, Long> {
    Optional<Team> findByCode(String code);

    // used for “member must be in only one team” rule (keep if you use it)
    List<Team> findByMembers_IdIn(Collection<Long> memberIds);

    // help detach member relations on hard delete of member
    List<Team> findByMembers_Id(Long memberId);
    List<Team> findByBackup_Id(Long memberId);
}
