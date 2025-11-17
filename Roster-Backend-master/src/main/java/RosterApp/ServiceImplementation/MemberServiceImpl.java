//
//
//package RosterApp.ServiceImplementation;
//
//import RosterApp.DTO.MemberUpsertRequest;
//import RosterApp.Modal.Member;
//import RosterApp.Repository.MemberRepository;
//import RosterApp.Service.MemberService;
//import org.springframework.stereotype.Service;
//import java.util.List;
//
//@Service
//public class MemberServiceImpl implements MemberService {
//    private final MemberRepository memberRepository;
//    public MemberServiceImpl(MemberRepository memberRepository) {
//        this.memberRepository = memberRepository;
//    }
//
//    @Override public Member create(MemberUpsertRequest request) {
//        Member m = new Member();
//        m.setName(request.name());
//        m.setEmail(request.email());
//        m.setSkill(request.skill());
//        m.setActive(request.active() != null ? request.active() : true);
//        return memberRepository.save(m);
//    }
//
//    @Override public Member update(Long id, MemberUpsertRequest request) {
//        Member m = memberRepository.findById(id).orElseThrow();
//        if (request.name()!=null)  m.setName(request.name());
//        if (request.email()!=null) m.setEmail(request.email());
//        if (request.skill()!=null) m.setSkill(request.skill());
//        if (request.active()!=null) m.setActive(request.active());
//        return memberRepository.save(m);
//    }
//
//    @Override public void delete(Long id) {
//        Member m = memberRepository.findById(id).orElseThrow();
//        m.setActive(false); // soft delete
//        memberRepository.save(m);
//    }
//
//    @Override public List<Member> list() { return memberRepository.findAll(); }
//
//    // ✅ only active members
//    @Override public List<Member> listActive() { return memberRepository.findByActiveTrue(); }
//}
//
package RosterApp.ServiceImplementation;

import RosterApp.DTO.MemberUpsertRequest;
import RosterApp.Modal.Member;
import RosterApp.Modal.Team;
import RosterApp.Repository.MemberRepository;
import RosterApp.Repository.TeamRepository;
import RosterApp.Service.MemberService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository;
    private final TeamRepository teamRepository;

    public MemberServiceImpl(MemberRepository memberRepository, TeamRepository teamRepository) {
        this.memberRepository = memberRepository;
        this.teamRepository = teamRepository;
    }

    @Override
    public Member create(MemberUpsertRequest request) {
        Member m = new Member();
        m.setName(request.name());
        m.setEmail(request.email());
        m.setSkill(request.skill());
        m.setActive(request.active() == null ? true : request.active());
        return memberRepository.save(m);
    }

    @Override
    public Member update(Long id, MemberUpsertRequest request) {
        Member m = memberRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Member not found: " + id));
        if (request.name() != null) m.setName(request.name());
        if (request.email() != null) m.setEmail(request.email());
        if (request.skill() != null) m.setSkill(request.skill());
        if (request.active() != null) m.setActive(request.active());
        return memberRepository.save(m);
    }

    @Override
    public void delete(Long id) {
        Member m = memberRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Member not found: " + id));

        // 1) remove from teams (join table) and clear as backup
        List<Team> teamsWithMember = teamRepository.findByMembers_Id(id);
        for (Team t : teamsWithMember) {
            t.getMembers().removeIf(mm -> mm.getId().equals(id));
        }
        List<Team> teamsWithAsBackup = teamRepository.findByBackup_Id(id);
        for (Team t : teamsWithAsBackup) {
            t.setBackup(null);
        }
        teamRepository.saveAll(teamsWithMember);
        teamRepository.saveAll(teamsWithAsBackup);

        // 2) HARD DELETE member
        memberRepository.delete(m);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Member> list() {
        return memberRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Member> listActive() {
        return memberRepository.findAll().stream().filter(Member::isActive).toList();
    }
}

