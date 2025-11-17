package RosterApp.Service;

import RosterApp.DTO.CreateMonthlyRosterRequest;
import RosterApp.DTO.RosterView;

public interface RosterService {

    RosterView createMonthlyRoster(CreateMonthlyRosterRequest request);

    RosterView getMonthlyRoster(Integer year, Integer month);
}
