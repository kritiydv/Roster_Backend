package RosterApp.DTO;

import java.time.LocalDate;
import java.util.List;

public record CreateRosterRequest(
        LocalDate weekStart,     // must be a Monday
        Integer teamSize,        // default 3 if null
        List<Long> teamIds,      // ✅ specific team IDs to use
        Boolean includeBackup    // optional flag
) {}
