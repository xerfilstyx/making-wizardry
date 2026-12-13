package item;

public class Accessory extends EquipmentItem {

    private final SlotType slotType;

    public Accessory(String name, int weight, int goldValue,
                     SlotType slotType) {
        super(name, weight, goldValue);
        this.slotType = slotType;
    }

    public SlotType getSlotType() { return slotType; }

}
