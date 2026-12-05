package event;

public record AttackEvent(
        String attackerName,
        String targetName,
        int damage,
        boolean hasAdvantage,
        boolean isTargetKilled
) implements GameEvent {}
