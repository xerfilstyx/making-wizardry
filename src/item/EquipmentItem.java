package item;

import java.util.*;

public abstract class EquipmentItem extends Item implements Equippable {

    private final Set<SlotType> allowedSlots = EnumSet.noneOf(SlotType.class);
    private final Map<StatType, Integer> statBonuses = new EnumMap<>(StatType.class);

    public EquipmentItem(String name, int weight, int goldValue) {
        super(name, weight, goldValue);
    }

    protected void addAllowedSlot(SlotType slot) {
        allowedSlots.add(slot);
    }
    protected void addAllowedSlots(Collection<SlotType> slots) { allowedSlots.addAll(slots); }

    // 옵션 추가 메서드로, 체이닝이 가능하도록 this 반환
    public EquipmentItem addItemModifier(StatType stat, int value) {
        // 기존 동일 옵션을 고려하여 누적 합산(merge)
        this.statBonuses.merge(stat, value, Integer::sum);
        return this;
    }

    @Override
    public Set<SlotType> getAllowedSlots() { return Collections.unmodifiableSet(allowedSlots); }

    // 해당 아이템의 스탯 보너스 전체 맵을 반환
    public Map<StatType, Integer> getStatBonuses() { return Collections.unmodifiableMap(statBonuses); }
    // 해당 아이템의 특정 스탯 보너스를 반환
    public int getStatBonus(StatType stat) {
        return statBonuses.getOrDefault(stat, 0);
    }

}
