package RosterApp.DTO;

import java.util.List;

public record RosterView(
        Integer year,
        Integer month,
        List<RosterEntryView> entries
) {}
