package item;

import java.util.Set;

public interface Equippable {

    Set<SlotType> getAllowedSlots();

    // [여기서 디폴트 메서드 활용!] 특정 슬롯에 낄 수 있는지 판정하는 공통 로직!
    default boolean canEquipIn(SlotType slot) {
        return getAllowedSlots().contains(slot);
    }

}
