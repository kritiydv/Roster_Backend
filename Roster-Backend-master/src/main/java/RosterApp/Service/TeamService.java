//package RosterApp.Service;
//
//import RosterApp.Modal.Team;
//import java.util.List;
//import java.util.Optional;
//
//public interface TeamService {
//    Team create(String code, List<Long> memberIds, Long backupId);
//    Team update(String code, List<Long> memberIds, Long backupId);
//    List<Team> list();                      // returns active only
//    Optional<Team> getByCode(String code);
//    void deleteByCode(String code);         // soft delete (active=false)
//}
package RosterApp.Service;

import RosterApp.Modal.Team;

import java.util.List;
import java.util.Optional;

public interface TeamService {
    Team create(String code, List<Long> memberIds, Long backupId);
    Team update(String code, List<Long> memberIds, Long backupId);
    List<Team> list();
    Optional<Team> getByCode(String code);

    // HARD DELETE (permanent)
    void deleteByCode(String code);
}
