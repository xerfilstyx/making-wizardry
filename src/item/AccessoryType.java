package item;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public enum AccessoryType {

    RING("반지"),
    NECKLACE("목걸이");

    private final String displayName;

    AccessoryType(String displayName) { this.displayName = displayName; }

    public String getDisplayName() { return displayName; }

}
