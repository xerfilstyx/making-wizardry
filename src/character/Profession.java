package character;

public enum Profession {

    FIGHTER("전사", 1.3, 1.2, 0.8), // 체력계수 1.3, 힘계수 1.2, 속도계수 0.8
    ROGUE("도적", 0.9, 0.9, 1.5),   // 체력계수 0.9, 힘계수 0.9, 속도계수 1.5
    MAGE("마법사", 0.7, 0.6, 1.0);  // 체력계수 0.7, 힘계수 0.6, 속도계수 1.0

    private final String displayName;
    private final double hpMultiplier;
    private final double strengthMultiplier;
    private final double speedMultiplier;

    Profession(String displayName, double hpMultiplier, double strengthMultiplier, double speedMultiplier) {
        this.displayName = displayName;
        this.hpMultiplier = hpMultiplier;
        this.strengthMultiplier =strengthMultiplier;
        this.speedMultiplier = speedMultiplier;
    }

    public String getDisplayName() { return displayName; }
    public double getHpMultiplier() { return hpMultiplier; }
    public double getStrengthMultiplier() { return strengthMultiplier; }
    public double getSpeedMultiplier() { return speedMultiplier; }

}
