package RosterApp.DTO;

import java.util.List;

public record CreateMonthlyRosterRequest(
        Integer year,
        Integer month,
        List<Long> teamIds,
        Boolean includeBackup
) {}
