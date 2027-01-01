package event;

public record AttackEvent(
        String attackerName,
        String targetName,
        boolean isHit,
        boolean isCritical,
        int damage,
        boolean hasAdvantage,
        boolean isTargetKilled
) implements GameEvent {}
