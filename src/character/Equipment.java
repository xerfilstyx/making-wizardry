package character;

// 캐릭터의 장비 창으로, 특정 장비가 장착되는 위치(SlotType)에 따라 해당 아이템을 EnumMap을 통해 관리

import combat.ElementType;
import exception.*;
import item.*;

import java.util.*;

public class Equipment {

    // 슬롯에 장착되는 아이템을 EnumMap<K, V>으로 구현
    private final Map<SlotType, Equippable> slots = new EnumMap<>(SlotType.class);

    // 장비를 해당 슬롯에 장착하고, 만약 기존에 끼고 있던 장비가 있었다면 탈착 후 반환
    public List<Equippable> equip(Equippable item, SlotType targetSlot) {

        if (!item.canEquipIn(targetSlot)) {
            throw new GameRuleException(ErrorCode.INVALID_SLOT,
                    ((Item) item).getName() + "은(는) [" + targetSlot.getDisplayName() + "] 슬롯에 장착할 수 없습니다.");
        }

        List<Equippable> unequipped = new ArrayList<>();

        // 규칙 1. 양손 무기를 주 무기(MAIN_HAND)로 장착할 때 기존의 "보조 무기" 슬롯의 아이템을 제거해야 함
        if (isTwoHandedEquippedInMainHand(item, targetSlot)) {
            Equippable offHand = slots.remove(SlotType.OFF_HAND);
            if (offHand != null) unequipped.add(offHand);
        }

        // 규칙 2. 방패나 단검 등을 보조 무기(OFF_HAND)로 장착할 때 기존의 "주 무기"가 양손 무기라면 해당 슬롯의 아이템을 제거해야 함
        if (isOneHandedEquippedInOffHand(targetSlot)) {
            Equippable mainHand = slots.remove(SlotType.MAIN_HAND);
            if (mainHand != null) unequipped.add(mainHand);
        }

        // 해당 규칙을 모두 준수한 경우 기존 슬롯 칸의 아이템을 제거하고 신규 아이템을 장착, 제거된 아이템은 회수
        Equippable previous = slots.put(targetSlot, item);
        if (previous != null) { unequipped.add(previous); }

        return unequipped;

    }

    // 빈 슬롯을 찾아서 자동 장착하는 메서드
    public List<Equippable> equipAuto(Equippable item) {
        return equip(item, resolveAutoSlot(item));
    }

    // 아이템 장착 관련 헬퍼 메서드

    // 양손무기(TWO_HANDED)를 주무기 슬롯(MAIN_HAND)에 장착하는 경우 보조 무기 처리의 로직(규칙 A)의 구현
    private boolean isTwoHandedEquippedInMainHand(Equippable item, SlotType targetSlot) {
        return targetSlot == SlotType.MAIN_HAND &&
                item instanceof Weapon w &&
                w.getWeaponGrip() == WeaponGrip.TWO_HANDED;
    }

    // 한손 아이템(방패, 단검)을 보조무기 슬롯(OFF_HAND)에 장착하는 경우 주 무기가 양손 무기일 때의 처리 로직(규칙 B)의 구현
    private boolean isOneHandedEquippedInOffHand(SlotType targetSlot) {
        return targetSlot == SlotType.OFF_HAND &&
                slots.get(SlotType.MAIN_HAND) instanceof Weapon w &&
                w.getWeaponGrip() == WeaponGrip.TWO_HANDED;
    }

    // equipAuto가 어느 슬롯을 고를지 결정하는 메서드
    private SlotType resolveAutoSlot(Equippable item) {
        // 방어 코드 추가
        Set<SlotType> allowedSlots = item.getAllowedSlots();

        if (allowedSlots.isEmpty()) {
            throw new GameRuleException(
                    ErrorCode.INVALID_SLOT,
                    ((Item) item).getName() + "에 장착 가능한 슬롯이 설정되어 있지 않습니다."
            );
        }

        for (SlotType candidate : item.getAllowedSlots()) {
            // 비어 있는 슬롯 확인시 이를 반환
            if (!slots.containsKey(candidate)) return candidate;
        }
        // 비어 있는 슬롯이 없다면 허용된 슬롯 중 첫 번째 슬롯을 반환
        return item.getAllowedSlots().iterator().next();
    }

    // 어떤 아이템을 자동 장착하면 기존 장비가 몇 개나 벗겨질지를 세어보는 메서드
    public int countItemsToUnequip(Equippable item) {
        SlotType targetSlot = resolveAutoSlot(item);
        int count = 0;

        // 목표 슬롯에 이미 무언가가 있다면 카운트 증가
        if (slots.containsKey(targetSlot)) count++;

        // 양손 무기 규칙 A 체크
        if (isTwoHandedEquippedInMainHand(item, targetSlot)) {
            // 이 경우는 보조무기 슬롯(OFF_HAND)에 아이템이 있다면 벗겨지는 경우이므로 해당 아이템을 카운트
            if (slots.containsKey(SlotType.OFF_HAND)) count++;
        }

        // 양손 무기 규칙 B 체크
        if (isOneHandedEquippedInOffHand(targetSlot)) {
            // 이 경우 주무기 슬롯(MAIN_HAND)에 반드시 있는 양손무기가 벗겨지는 경우이므로 해당 아이템을 카운트
            count++;
        }

        return count;
    }

    // 각종 게터 및 합산 메서드

    // 해당 장비 칸에 장착된 아이템의 확인(반환)
    public Equippable getEquipped(SlotType slot) {
        return slots.getOrDefault(slot, null);
    }

    // 주무기 슬롯, 보조무기 슬롯에 무기가 있다면 이를 반환
    public Weapon getMainWeapon() {
        return (getEquipped(SlotType.MAIN_HAND) instanceof Weapon)
                ? (Weapon) getEquipped(SlotType.MAIN_HAND) : null;
    }
    public Weapon getOffHandWeapon() {
        return (getEquipped(SlotType.OFF_HAND) instanceof Weapon)
                ? (Weapon) getEquipped(SlotType.OFF_HAND) : null;
    }

    // BODY 슬롯에 방어구가 있다면 Armor 반환
    public Armor getBodyArmor() {
        return (this.getEquipped(SlotType.TORSO) != null) ?
                (Armor) this.getEquipped(SlotType.TORSO) : null;
    }

    // BODY 슬롯의 방어구 속성을 반환 (없으면 ElementType.NORMAL 반환)
    public ElementType getDefenseElement() {
        if (getEquipped(SlotType.TORSO) instanceof Armor) {
            return ((Armor) getEquipped(SlotType.TORSO)).getElementType();
        }
        return ElementType.NORMAL;
    }

    // 장착된 장비의 모든 스탯 보너스를 합산
    public int getTotalStatBonus(StatType stat) {
        int totalStatBonus = 0;
        for (Equippable item : slots.values()) {
            EquipmentItem equipmentItem = (EquipmentItem) item;
            totalStatBonus += equipmentItem.getStatBonus(stat);
        }
        return totalStatBonus;
    }

    // 각 슬롯을 순회하여 Armor 타입인 모든 장비의 방어력을 합산하여 반환
    public int getTotalDefense() {
        int totalDefense = 0;
        for (Equippable item : slots.values()) {
            if (item instanceof Armor) totalDefense += ((Armor) item).getDefenseValue();
        }

        // 벙어구든 아니든, 어떠한 아이템에 addItemModifier(stat, value)를 통해 방어력을 증가시키는 경우 이를 합산
        totalDefense += getTotalStatBonus(StatType.DEFENSE);

        return totalDefense;
    }

    // 현재 장착된 슬롯의 아이템을 출력
    public String printEquipmentStatus() {
        StringBuilder sb = new StringBuilder("\n🛡️ [장착 장비 현황]\n");
        for (SlotType slot : SlotType.values()) {
            Equippable equipped = slots.get(slot);
            String itemName = (equipped != null) ?
                    ((Item) equipped).getName() : "(비어 있음)";
            sb.append(String.format("  - %-6s : %s\n", slot.getDisplayName(), itemName));
        }
        return sb.toString();
    }

}
