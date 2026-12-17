package character;

// 캐릭터의 장비 창으로, 특정 장비가 장착되는 위치(SlotType)에 따라 해당 아이템을 EnumMap을 통해 관리

import combat.ElementType;
import item.*;

import java.util.EnumMap;
import java.util.Map;

public class Equipment {

    private final Map<SlotType, Equippable> slots = new EnumMap<>(SlotType.class);

    // 장비를 해당 슬롯에 장착하고, 만약 기존에 끼고 있던 장비가 있었다면 탈착 후 반환
    public Equippable equip(Equippable item) {
        SlotType slot = item.getAllowedSlots().iterator().next();
        Equippable previous = slots.get(slot); // 기존 장비 확인 (없으면 null)
        slots.put(slot, item);                 // 새 장비 덮어쓰기
        return previous;                       // 기존 장비 돌려주기 (가방에 도로 넣어야 하므로!)
    }

    // 해당 장비 칸에 장착된 아이템의 확인(반환)
    public Equippable getEquipped(SlotType slot) {
        return slots.get(slot);
    }

    // MAIN_HAND 슬롯에 무기가 있다면 Weapon 반환
    public Weapon getMainWeapon() {
        return (this.getEquipped(SlotType.MAIN_HAND) != null) ?
                (Weapon) this.getEquipped(SlotType.MAIN_HAND) : null;
    }

    // BODY 슬롯에 방어구가 있다면 Armor 반환
    public Armor getBodyArmor() {
        return (this.getEquipped(SlotType.TORSO) != null) ?
                (Armor) this.getEquipped(SlotType.TORSO) : null;
    }

    // BODY 슬롯의 방어구 속성을 반환 (없으면 ElementType.NORMAL 반환)
    public ElementType getDefenseElement() {
        return (this.getBodyArmor() != null) ?
                getBodyArmor().getElementType() : ElementType.NORMAL;
    }

    // 각 슬롯을 순회하여 Armor 타입인 모든 장비의 방어력을 합산하여 반환
    public int getTotalDefense() {
        int totalDefense = 0;
        for (Equippable item : slots.values()) {
            if (item instanceof Armor) totalDefense += ((Armor) item).getDefenseValue();
        }
        return totalDefense;
    }

}
