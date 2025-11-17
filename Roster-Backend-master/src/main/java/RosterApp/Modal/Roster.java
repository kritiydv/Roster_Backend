package RosterApp.Modal;

import jakarta.persistence.*;
import lombok.*;
import java.util.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"year", "month"}))
public class Roster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ---- Monthly fields ----
    @Column(nullable = false)
    private Integer year;

    @Column(nullable = false)
    private Integer month;  // 1–12

    // ---- Roster entries (One-to-Many) ----
    @OneToMany(mappedBy = "roster", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RosterEntry> entries = new ArrayList<>();

}
