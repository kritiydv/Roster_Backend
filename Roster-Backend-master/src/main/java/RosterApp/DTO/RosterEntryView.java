package RosterApp.DTO;

import java.time.LocalDate;
import java.time.DayOfWeek;
import RosterApp.Modal.Shift;

public record RosterEntryView(
        LocalDate date,
        DayOfWeek day,
        Shift shift,
        String teamCode
) {}
