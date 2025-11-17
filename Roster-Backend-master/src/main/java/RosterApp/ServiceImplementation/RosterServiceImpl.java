package RosterApp.ServiceImplementation;

import RosterApp.DTO.CreateMonthlyRosterRequest;
import RosterApp.DTO.RosterEntryView;
import RosterApp.DTO.RosterView;

import RosterApp.Modal.Roster;
import RosterApp.Modal.RosterEntry;
import RosterApp.Modal.Shift;
import RosterApp.Modal.Team;

import RosterApp.Repository.RosterEntryRepository;
import RosterApp.Repository.RosterRepository;
import RosterApp.Repository.TeamRepository;
import RosterApp.Service.RosterService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RosterServiceImpl implements RosterService {

    private final TeamRepository teamRepository;
    private final RosterRepository rosterRepository;
    private final RosterEntryRepository rosterEntryRepository;

    public RosterServiceImpl(
            TeamRepository teamRepository,
            RosterRepository rosterRepository,
            RosterEntryRepository rosterEntryRepository
    ) {
        this.teamRepository = teamRepository;
        this.rosterRepository = rosterRepository;
        this.rosterEntryRepository = rosterEntryRepository;
    }

    // ------------------------------------------------------
    //  CREATE MONTHLY ROSTER
    // ------------------------------------------------------
    @Transactional
    @Override
    public RosterView createMonthlyRoster(CreateMonthlyRosterRequest request) {

        if (request.year() == null || request.month() == null) {
            throw new IllegalArgumentException("Year and month are required");
        }

        rosterRepository.findByYearAndMonth(request.year(), request.month())
                .ifPresent(r -> {
                    throw new IllegalArgumentException(
                            "Roster already exists for " + request.year() + "-" + request.month()
                    );
                });

        if (request.teamIds() == null || request.teamIds().isEmpty()) {
            throw new IllegalArgumentException("Team IDs required");
        }

        List<Team> teams = teamRepository.findAllById(request.teamIds())
                .stream()
                .filter(Team::isActive)
                .sorted(Comparator.comparing(Team::getCode))
                .toList();

        if (teams.isEmpty()) {
            throw new IllegalStateException("No valid teams found");
        }

        Map<Long, Integer> assignedCount = new HashMap<>();
        for (Team t : teams) assignedCount.put(t.getId(), 0);

        Roster roster = new Roster();
        roster.setYear(request.year());
        roster.setMonth(request.month());
        roster = rosterRepository.save(roster);

        LocalDate start = LocalDate.of(request.year(), request.month(), 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

        // FIX: mutable wrapper to allow lambda usage
        Long[] lastNightTeam = new Long[1];

        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {

            Set<Long> usedToday = new HashSet<>();
            Set<Long> blockedToday = new HashSet<>();

            if (lastNightTeam[0] != null) {
                blockedToday.add(lastNightTeam[0]);
            }

            for (Shift shift : List.of(Shift.MORNING, Shift.EVENING, Shift.NIGHT)) {

                Team chosen = teams.stream()
                        .filter(t -> !usedToday.contains(t.getId()))
                        .filter(t -> !blockedToday.contains(t.getId()))
                        .sorted(Comparator
                                .comparing((Team t) -> assignedCount.get(t.getId()))
                                .thenComparing(Team::getCode))
                        .findFirst()
                        .orElseThrow(() -> new IllegalStateException(
                                "No team available on this date "
                        ));

                // Save entry
                RosterEntry entry = new RosterEntry();
                entry.setRoster(roster);
                entry.setDate(date);
                entry.setDay(date.getDayOfWeek());
                entry.setShift(shift);
                entry.setTeam(chosen);
                rosterEntryRepository.save(entry);

                usedToday.add(chosen.getId());
                assignedCount.put(chosen.getId(), assignedCount.get(chosen.getId()) + 1);

                if (shift == Shift.NIGHT) {
                    lastNightTeam[0] = chosen.getId();
                }
            }
        }

        return toView(roster);
    }

    // ------------------------------------------------------
    //  GET MONTHLY ROSTER
    // ------------------------------------------------------
    @Override
    public RosterView getMonthlyRoster(Integer year, Integer month) {

        Roster roster = rosterRepository.findByYearAndMonth(year, month)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "No roster found for " + year + "-" + month
                        ));

        return toView(roster);
    }

    // ------------------------------------------------------
    //  Convert Entity → DTO View
    // ------------------------------------------------------
    private RosterView toView(Roster roster) {

        List<RosterEntry> entries = rosterEntryRepository.findByRosterId(roster.getId());

        List<RosterEntryView> views = entries.stream()
                .map(e -> new RosterEntryView(
                        e.getDate(),
                        e.getDay(),
                        e.getShift(),
                        e.getTeam().getCode()
                ))
                .sorted(Comparator
                        .comparing(RosterEntryView::date)
                        .thenComparing(RosterEntryView::shift))
                .collect(Collectors.toList());

        return new RosterView(
                roster.getYear(),
                roster.getMonth(),
                views
        );
    }
}
