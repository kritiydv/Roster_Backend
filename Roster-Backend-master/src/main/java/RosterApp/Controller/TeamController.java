//
//package RosterApp.Controller;
//
//import RosterApp.Modal.Team;
//import RosterApp.DTO.CreateTeamRequest;
//import RosterApp.Service.TeamService;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/teams")
//public class TeamController {
//
//    private final TeamService teamService;
//
//    public TeamController(TeamService teamService) { this.teamService = teamService; }
//
//    @PostMapping
//    public Team createTeam(@RequestBody CreateTeamRequest request) {
//        return teamService.create(request.code(), request.memberIds(), request.backupId());
//    }
//
//    @GetMapping
//    public List<Team> getTeams() { return teamService.list(); }
//
//    @PutMapping("/{code}")
//    public Team updateTeam(@PathVariable String code, @RequestBody CreateTeamRequest request) {
//        return teamService.update(code, request.memberIds(), request.backupId());
//    }
//
//    // ✅ DELETE endpoint
//    @DeleteMapping("/{code}")
//    public void deleteTeam(@PathVariable String code) {
//        teamService.deleteByCode(code);
//    }
//}
package RosterApp.Controller;

import RosterApp.Modal.Team;
import RosterApp.DTO.CreateTeamRequest;
import RosterApp.Service.TeamService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/teams")
public class TeamController {

    private final TeamService teamService;

    public TeamController(TeamService teamService) { this.teamService = teamService; }

    @PostMapping
    public Team createTeam(@RequestBody CreateTeamRequest request) {
        return teamService.create(request.code(), request.memberIds(), request.backupId());
    }

    @GetMapping
    public List<Team> getTeams() { return teamService.list(); }

    @PutMapping("/{code}")
    public Team updateTeam(@PathVariable String code, @RequestBody CreateTeamRequest request) {
        return teamService.update(code, request.memberIds(), request.backupId());
    }

    // HARD DELETE
    @DeleteMapping("/{code}")
    public void deleteTeam(@PathVariable String code) {
        teamService.deleteByCode(code);
    }
}

