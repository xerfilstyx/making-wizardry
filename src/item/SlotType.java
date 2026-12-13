package item;

public enum SlotType {

    HEAD("머리"),
    NECK("목"),
    TORSO("몸통"),
    MAIN_HAND("주 무기"),
    OFF_HAND("보조 무기"),
    HANDS("손"),
    WAIST("허리"),
    FEET("발"),
    RING_1("반지 1"),
    RING_2("반지 2");

    private final String displayName;

    SlotType(String displayName) { this.displayName = displayName; }

    public String getDisplayName() { return displayName; }

}
