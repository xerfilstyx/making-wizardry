package item;

public enum WeaponGrip {

    ONE_HANDED("한손 무기"),
    TWO_HANDED("양손 무기");

    private final String displayName;

    WeaponGrip(String displayName) { this.displayName = displayName; }

    public String getDisplayName() { return displayName; }

}
