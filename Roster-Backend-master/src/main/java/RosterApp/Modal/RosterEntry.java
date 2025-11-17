package RosterApp.Modal;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.DayOfWeek;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RosterEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Roster roster;

    @Column(nullable = false)
    private LocalDate date;   // full date of the shift (NEW)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DayOfWeek day;    // Day name (MON–SUN)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Shift shift;      // MORNING, EVENING, NIGHT

    @ManyToOne(optional = false)
    private Team team;
}
