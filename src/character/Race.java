package character;

/*
`src/character/Race.java` (Enum) 신규 작성:**
        > * `HUMAN` (모두 1.0)
        > * `ELF` (hp 0.9, mp 1.3, str 0.85, int 1.3, spd 1.1)
        > * `DWARF` (hp 1.25, mp 0.8, str 1.2, int 0.9, spd 0.8)
        > * `FELPURR` (hp 0.9, mp 1.1, str 0.95, int 1.1, spd 1.35) */

public enum Race {

    HUMAN("인간", 1.0, 1.0, 1.0, 1.0, 1.0),
    ELF("엘프", 0.9, 1.3, 0.85, 1.3, 1.1),
    DWARF("드워프", 1.25, 0.8, 1.2, 0.9, 0.8),
    GOBLIN("고블린", 1.1, 0.5, 1.1, 0.5, 0.7),
    UNDEAD("언데드", 0.85, 1.1, 1.0, 1.1, 0.6),
    DEMON("악마", 1.35, 1.35, 0.75, 1.35, 0.9),
    FELPURR("펠푸르", 0.9, 1.1, 0.95, 1.1, 1.35);

    private final String displayName;
    private final double hpMultiplier;
    private final double mpMultiplier;
    private final double strengthMultiplier;
    private final double intelligenceMultiplier;
    private final double speedMultiplier;

    Race(String displayName, double hpMultiplier, double mpMultiplier,
         double strengthMultiplier, double intelligenceMultiplier, double speedMultiplier) {
        this.displayName = displayName;
        this.hpMultiplier = hpMultiplier;
        this.mpMultiplier = mpMultiplier;
        this.strengthMultiplier = strengthMultiplier;
        this.intelligenceMultiplier = intelligenceMultiplier;
        this.speedMultiplier = speedMultiplier;
    }

    public String getDisplayName() { return displayName; }
    public double getHpMultiplier() { return hpMultiplier; }
    public double getMpMultiplier() { return mpMultiplier; }
    public double getStrengthMultiplier() { return strengthMultiplier; }
    public double getIntelligenceMultiplier() { return intelligenceMultiplier; }
    public double getSpeedMultiplier() { return speedMultiplier; }

}
