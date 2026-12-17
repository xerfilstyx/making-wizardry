package item;

// 방어구 전용 분류 Enum (`ArmorType`)을 도입하여, 해당 아이템이 방어구(Armor)의 어느 부분인지를 명확하게 정리
// Armor(String name, ArmorType armorType, int defenseValue, ElementType element)로 방어구 종류를 지정하여 객체 생성

public enum ArmorType {

    HELMET(SlotType.HEAD, 3),     // 투구는 HEAD 슬롯
    CHEST(SlotType.TORSO, 10),     // 갑옷은 TORSO 슬롯
    GLOVES(SlotType.HANDS, 2),    // 장갑은 HANDS 슬롯
    BELT(SlotType.WAIST, 1),      // 벨트는 WAIST 슬롯
    BOOTS(SlotType.FEET, 3),      // 신발은 FEET 슬롯
    SHIELD(SlotType.OFF_HAND, 6); // 방패는 OFF_HAND 슬롯

    private final SlotType targetSlot;
    private final int baseWeight;

    ArmorType(SlotType targetSlot, int baseWeight) {
        this.targetSlot = targetSlot;
        this.baseWeight = baseWeight;
    }

    public SlotType getTargetSlot() { return targetSlot; }
    public int getBaseWeight() { return baseWeight; }

}
