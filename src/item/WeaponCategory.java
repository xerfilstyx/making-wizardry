package item;

public enum WeaponCategory {

    DAGGER("단검", 1),
    STAFF("지팡이", 3),
    SWORD("검", 4),
    MACE("둔기", 5),
    AXE("도끼", 6);

    private final String displayName;
    private final int baseWeight;

    WeaponCategory(String displayName, int baseWeight) {
        this.displayName = displayName;
        this.baseWeight = baseWeight;
    }

    public String getDisplayName() { return displayName; }
    public int getBaseWeight() { return baseWeight; }

}
