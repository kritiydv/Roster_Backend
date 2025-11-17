//
//
//package RosterApp.Controller;
//
//import RosterApp.Modal.Member;
//import RosterApp.DTO.MemberUpsertRequest;
//import RosterApp.Service.MemberService;
//import org.springframework.web.bind.annotation.*;
//import java.util.List;
//
//@RestController
//@RequestMapping("/members")
//public class MemberController {
//    private final MemberService memberService;
//    public MemberController(MemberService memberService) { this.memberService = memberService; }
//
//    @PostMapping public Member addMember(@RequestBody MemberUpsertRequest request) { return memberService.create(request); }
//    @GetMapping  public List<Member> getAllMembers() { return memberService.list(); }
//
//    // ✅ active only
//    @GetMapping("/active")
//    public List<Member> getActiveMembers() { return memberService.listActive(); }
//
//    @PutMapping("/{id}") public Member updateMember(@PathVariable Long id, @RequestBody MemberUpsertRequest request) { return memberService.update(id, request); }
//    @DeleteMapping("/{id}") public void deleteMember(@PathVariable Long id) { memberService.delete(id); }
//}
//

package RosterApp.Controller;

import RosterApp.Modal.Member;
import RosterApp.DTO.MemberUpsertRequest;
import RosterApp.Service.MemberService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) { this.memberService = memberService; }

    @PostMapping
    public Member addMember(@RequestBody MemberUpsertRequest request) {
        return memberService.create(request);
    }

    @GetMapping
    public List<Member> getAllMembers() {
        return memberService.list();
    }

    @GetMapping("/active")
    public List<Member> getActiveMembers() {
        return memberService.listActive();
    }

    @PutMapping("/{id}")
    public Member updateMember(@PathVariable Long id, @RequestBody MemberUpsertRequest request) {
        return memberService.update(id, request);
    }

    // HARD DELETE
    @DeleteMapping("/{id}")
    public void deleteMember(@PathVariable Long id) {
        memberService.delete(id);
    }
}
