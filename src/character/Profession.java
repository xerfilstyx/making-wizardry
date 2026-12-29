package character;

public enum Profession {

    FIGHTER("전사", 1.3, 0.5,  1.2, 0.6, 0.8),
    ROGUE("도적", 0.9, 0.8, 0.9, 0.9, 1.5),
    MAGE("마법사", 0.7, 1.6, 0.6, 1.5, 1.0),
    PRIEST("사제", 1.0, 1.4, 0.8, 1.3, 0.9);

    private final String displayName;
    private final double hpMultiplier;
    private final double mpMultiplier;
    private final double strengthMultiplier;
    private final double intelligenceMultiplier;
    private final double speedMultiplier;

    Profession(String displayName, double hpMultiplier, double mpMultiplier,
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
