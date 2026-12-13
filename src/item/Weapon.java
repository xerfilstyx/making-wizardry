package item;

import combat.ElementType;

public class Weapon extends Item implements Equippable {

    // 위저드리의 캐릭터는 순수 힘과 무기를 통해 자신의 공격력을 결정한다고 전제하고 로직을 구성
    // private final String name;         // Item 상속에 따라 불필요
    private final int bonusDamage;        // 무기 추가 공격력
    private final int staminaCost;        // 무기 공격 시 소모 기력
    private final ElementType elementType;    // 무기 원소 속성
    private final SlotType slotType;

    public Weapon(String name, int weight, int goldValue,
                  int bonusDamage, int staminaCost, ElementType elementType,
                  SlotType slotType) {
        super(name, weight, goldValue);
        this.bonusDamage = bonusDamage;
        this.staminaCost = staminaCost;
        this.elementType = elementType;
        this.slotType = slotType;
    }

    public Weapon(String name, int bonusDamage, int staminaCost, ElementType elementType) {
        this(name, 10, 10, bonusDamage, staminaCost, elementType, SlotType.MAIN_HAND);
    }

    public Weapon(String name, int bonusDamage, int staminaCost) {
        this(name, 10, 10, bonusDamage, staminaCost, ElementType.NORMAL, SlotType.MAIN_HAND);     // 생성자 오버로딩을 통해 속성 미지정시 처리
    }

    // public String getName() { return name; }     // Item 상속에 따라 불필요
    public int getBonusDamage() { return bonusDamage; }
    public int getStaminaCost() { return staminaCost; }
    public ElementType getElementType() { return elementType; }

    public SlotType getSlotType() { return slotType; }

}