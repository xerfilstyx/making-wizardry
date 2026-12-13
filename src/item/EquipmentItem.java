package item;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public abstract class EquipmentItem extends Item implements Equippable {

    private final Set<SlotType> allowedSlots = EnumSet.noneOf(SlotType.class);

    public EquipmentItem(String name, int weight, int goldValue) {
        super(name, weight, goldValue);
    }

    protected void addAllowedSlot(SlotType slot) {
        allowedSlots.add(slot);
    }

    @Override
    public Set<SlotType> getAllowedSlots() { return Collections.unmodifiableSet(allowedSlots); }

}
