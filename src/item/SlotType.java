package item;

public enum SlotType {

    MAIN_HAND("주 무기"),
    HEAD("투구"),
    BODY("갑옷");

    private final String displayName;

    SlotType(String displayName) { this.displayName = displayName; }

    public String getDisplayName() { return displayName; }

}
