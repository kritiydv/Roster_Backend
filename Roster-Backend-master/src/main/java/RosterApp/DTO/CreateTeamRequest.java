
package RosterApp.DTO;

import java.util.List;

public record CreateTeamRequest(
        String code,
        List<Long> memberIds,
        Long backupId
) {}
