package event;

import combat.StatusEffect;

public record StatusEvent(
        String targetName,
        StatusEffect effect,
        String action,
        int value
) implements GameEvent {}
