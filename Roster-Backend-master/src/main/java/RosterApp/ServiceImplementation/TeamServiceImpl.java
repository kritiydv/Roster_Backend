//package RosterApp.ServiceImplementation;
//
//import RosterApp.Modal.Member;
//import RosterApp.Modal.Team;
//import RosterApp.Repository.MemberRepository;
//import RosterApp.Repository.TeamRepository;
//import RosterApp.Service.TeamService;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.*;
//import java.util.stream.Collectors;
//
//@Service
//@Transactional
//public class TeamServiceImpl implements TeamService {
//    private final TeamRepository teamRepository;
//    private final MemberRepository memberRepository;
//
//    public TeamServiceImpl(TeamRepository teamRepository, MemberRepository memberRepository) {
//        this.teamRepository = teamRepository;
//        this.memberRepository = memberRepository;
//    }
//
//    @Override
//    public Team create(String code, List<Long> memberIds, Long backupId) {
//        validateUniqueAndActive(memberIds);
//        ensureMembersNotInOtherTeams(memberIds, null);
//
//        Team t = new Team();
//        t.setCode(code);
//        t.setActive(true);
//        t.setMembers(memberRepository.findAllById(memberIds));
//        if (backupId != null) t.setBackup(memberRepository.findById(backupId).orElseThrow());
//        else t.setBackup(null);
//        return teamRepository.save(t);
//    }
//
//    @Override
//    public Team update(String code, List<Long> memberIds, Long backupId) {
//        Team t = teamRepository.findByCode(code)
//                .orElseThrow(() -> new NoSuchElementException("Team not found: " + code));
//        validateUniqueAndActive(memberIds);
//        ensureMembersNotInOtherTeams(memberIds, code);
//
//        t.setMembers(memberRepository.findAllById(memberIds));
//        if (backupId != null) t.setBackup(memberRepository.findById(backupId).orElseThrow());
//        else t.setBackup(null);
//        return teamRepository.save(t);
//    }
//
//    private void validateUniqueAndActive(List<Long> memberIds) {
//        if (memberIds == null) memberIds = List.of();
//        Set<Long> set = new LinkedHashSet<>(memberIds);
//        if (set.size() != memberIds.size()) {
//            Set<Long> seen = new HashSet<>();
//            Set<Long> dup = memberIds.stream().filter(id -> !seen.add(id)).collect(Collectors.toSet());
//            throw new IllegalArgumentException("Duplicate member IDs in team: " + dup);
//        }
//        List<Member> members = memberRepository.findAllById(memberIds);
//        List<Long> missing = memberIds.stream()
//                .filter(id -> members.stream().noneMatch(m -> m.getId().equals(id)))
//                .toList();
//        if (!missing.isEmpty()) throw new IllegalArgumentException("Unknown member IDs: " + missing);
//
//        List<Long> inactive = members.stream()
//                .filter(m -> !Boolean.TRUE.equals(m.isActive()))
//                .map(Member::getId).toList();
//        if (!inactive.isEmpty()) throw new IllegalArgumentException("Inactive members cannot be added: " + inactive);
//    }
//
//    private void ensureMembersNotInOtherTeams(List<Long> memberIds, String currentTeamCodeOrNull) {
//        if (memberIds == null || memberIds.isEmpty()) return;
//        List<Team> conflicts = teamRepository.findByMembers_IdIn(memberIds);
//        if (currentTeamCodeOrNull != null) {
//            conflicts = conflicts.stream()
//                    .filter(t -> !currentTeamCodeOrNull.equals(t.getCode()))
//                    .toList();
//        }
//        if (conflicts.isEmpty()) return;
//
//        Map<Long, String> memberNameById = memberRepository.findAllById(memberIds).stream()
//                .collect(Collectors.toMap(Member::getId, Member::getName));
//        Map<Long, List<String>> used = new LinkedHashMap<>();
//        for (Team t : conflicts) {
//            for (Member m : t.getMembers()) {
//                if (memberIds.contains(m.getId())) {
//                    used.computeIfAbsent(m.getId(), k -> new ArrayList<>()).add(t.getCode());
//                }
//            }
//        }
//        if (!used.isEmpty()) {
//            String msg = used.entrySet().stream()
//                    .map(e -> (memberNameById.getOrDefault(e.getKey(), "Member#" + e.getKey()))
//                            + " already in team(s): " + String.join(",", e.getValue()))
//                    .collect(Collectors.joining("; "));
//            throw new IllegalStateException("Member(s) already assigned to other team(s). " + msg);
//        }
//    }
//
//    // ✅ return only active teams
//    @Override @Transactional(readOnly = true)
//    public List<Team> list() {
//        return teamRepository.findByActiveTrueOrderByCodeAsc();
//    }
//
//    @Override @Transactional(readOnly = true)
//    public Optional<Team> getByCode(String code) {
//        return teamRepository.findByCode(code);
//    }
//
//    @Override
//    public void deleteByCode(String code) {
//        Team t = teamRepository.findByCode(code)
//                .orElseThrow(() -> new NoSuchElementException("Team not found: " + code));
//        t.setActive(false);                  // soft delete
//        teamRepository.save(t);
//
//        // If you truly want hard delete, comment the two lines above and:
//        // teamRepository.delete(t);
//    }
//}
package RosterApp.ServiceImplementation;

import RosterApp.Modal.Member;
import RosterApp.Modal.Team;
import RosterApp.Repository.MemberRepository;
import RosterApp.Repository.RosterEntryRepository;
import RosterApp.Repository.TeamRepository;
import RosterApp.Service.TeamService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class TeamServiceImpl implements TeamService {

    private final TeamRepository teamRepository;
    private final MemberRepository memberRepository;
    private final RosterEntryRepository rosterEntryRepository;

    public TeamServiceImpl(TeamRepository teamRepository,
                           MemberRepository memberRepository,
                           RosterEntryRepository rosterEntryRepository) {
        this.teamRepository = teamRepository;
        this.memberRepository = memberRepository;
        this.rosterEntryRepository = rosterEntryRepository;
    }

    @Override
    public Team create(String code, List<Long> memberIds, Long backupId) {
        validateUniqueAndActive(memberIds);

        Team t = new Team();
        t.setCode(code);
        t.setActive(true);
        t.setMembers(memberRepository.findAllById(memberIds));
        t.setBackup(backupId != null ? memberRepository.findById(backupId).orElseThrow() : null);

        return teamRepository.save(t);
    }

    @Override
    public Team update(String code, List<Long> memberIds, Long backupId) {
        Team t = teamRepository.findByCode(code)
                .orElseThrow(() -> new NoSuchElementException("Team not found: " + code));

        validateUniqueAndActive(memberIds);

        t.setMembers(memberRepository.findAllById(memberIds));
        t.setBackup(backupId != null ? memberRepository.findById(backupId).orElseThrow() : null);

        return teamRepository.save(t);
    }

    private void validateUniqueAndActive(List<Long> memberIds) {
        if (memberIds == null) memberIds = List.of();

        Set<Long> set = new LinkedHashSet<>(memberIds);
        if (set.size() != memberIds.size()) {
            Set<Long> seen = new HashSet<>();
            Set<Long> dup = memberIds.stream().filter(id -> !seen.add(id)).collect(Collectors.toSet());
            throw new IllegalArgumentException("Duplicate member IDs in team: " + dup);
        }

        List<Member> members = memberRepository.findAllById(memberIds);
        List<Long> missing = memberIds.stream()
                .filter(id -> members.stream().noneMatch(m -> m.getId().equals(id)))
                .toList();
        if (!missing.isEmpty()) throw new IllegalArgumentException("Unknown member IDs: " + missing);

        List<Long> inactive = members.stream().filter(m -> !Boolean.TRUE.equals(m.isActive()))
                .map(Member::getId).toList();
        if (!inactive.isEmpty()) throw new IllegalArgumentException("Inactive members cannot be added: " + inactive);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Team> list() {
        // return all (or only active if you prefer to filter here)
        return teamRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Team> getByCode(String code) {
        return teamRepository.findByCode(code);
    }

    @Override
    public void deleteByCode(String code) {
        Team t = teamRepository.findByCode(code)
                .orElseThrow(() -> new NoSuchElementException("Team not found: " + code));

        // 1) clear roster entries referencing this team (avoid FK violation)
        rosterEntryRepository.deleteByTeam_Id(t.getId());

        // 2) detach relations so join table rows are removed
        t.setBackup(null);
        t.getMembers().clear();
        teamRepository.save(t);

        // 3) HARD DELETE from DB
        teamRepository.delete(t);
    }
}
