package item;

import combat.ElementType;

public class Accessory extends EquipmentItem {

    private final AccessoryType accessoryType;

    public Accessory(String name, int weight, int goldValue,
                     AccessoryType accessoryType) {
        super(name, weight, goldValue);
        this.accessoryType = accessoryType;

        if (this.accessoryType == AccessoryType.RING) {
            super.addAllowedSlot(SlotType.RING_1);
            super.addAllowedSlot(SlotType.RING_2);
        }
        if (this.accessoryType == AccessoryType.NECKLACE) {
            super.addAllowedSlot(SlotType.NECK);
        }
    }

    public Accessory(String name, AccessoryType accessoryType) {
        this(name, 1, calculateGoldValue(accessoryType), accessoryType);
    }

    private static int calculateGoldValue(AccessoryType accessoryType) {
        return switch (accessoryType) {
            case AccessoryType.RING -> 150;
            case AccessoryType.NECKLACE -> 200;
        };
    }

    @Override
    public String toString() {
        return super.toString()
                + "\n부위: " + this.getAccessoryType().getDisplayName()
                + "\n아이템 스탯: " + this.getStatBonuses().toString();
    }

    public AccessoryType getAccessoryType() { return accessoryType; }

}
