package RosterApp.DTO;

public record MemberUpsertRequest(
        String name,
        String email,
        String skill,
        Boolean active
) {}

