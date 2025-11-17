//
//package RosterApp.Service;
//
//import RosterApp.Modal.Member;
//import RosterApp.DTO.MemberUpsertRequest;
//import java.util.List;
//
//public interface MemberService {
//    Member create(MemberUpsertRequest request);
//    Member update(Long id, MemberUpsertRequest request);
//    void delete(Long id);
//    List<Member> list();
//
//    // ✅ add this
//    List<Member> listActive();
//}
package RosterApp.Service;

import RosterApp.Modal.Member;
import RosterApp.DTO.MemberUpsertRequest;

import java.util.List;

public interface MemberService {
    Member create(MemberUpsertRequest request);
    Member update(Long id, MemberUpsertRequest request);
    void delete(Long id);               // HARD DELETE (permanent)
    List<Member> list();
    List<Member> listActive();
}
