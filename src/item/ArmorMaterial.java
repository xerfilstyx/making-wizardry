package item;

public enum ArmorMaterial {

    RAGGED("누더기", 0.1, 0.3),
    CLOTH("천", 0.3, 0.5),
    LEATHER("가죽", 0.6, 1.0),
    CHAIN("사슬", 1.1, 1.6),
    PLATE("판금", 1.8, 2.5);

    private final String displayName;
    private final double weightMultiplier;
    private final double valueMultiplier;

    ArmorMaterial(String displayName, double weightMultiplier, double valueMultiplier) {
        this.displayName = displayName;
        this.weightMultiplier = weightMultiplier;
        this.valueMultiplier = valueMultiplier;
    }

    public String getDisplayName() { return displayName; }
    public double getWeightMultiplier() { return weightMultiplier; }
    public double getValueMultiplier() { return valueMultiplier; }

}
