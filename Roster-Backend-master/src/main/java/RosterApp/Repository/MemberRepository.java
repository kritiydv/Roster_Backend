//
//
//package RosterApp.Repository;
//
//import RosterApp.Modal.Member;
//import org.springframework.data.jpa.repository.JpaRepository;
//import java.util.List;
//
//public interface MemberRepository extends JpaRepository<Member, Long> {
//    // ✅ add this
//    List<Member> findByActiveTrue();
//}

package RosterApp.Repository;

import RosterApp.Modal.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {}
