package event;

import combat.Spell;

public record LevelUpEvent(
        String characterName,
        int newLevel,
        int hpGain,
        int mpGain,
        int stamGain,
        int strGain,
        int intGain,
        int spdGain,
        Spell unlockedSpell
) implements GameEvent {}
