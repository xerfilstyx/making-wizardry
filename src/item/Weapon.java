package item;

import combat.ElementType;

public class Weapon extends EquipmentItem {

    // 위저드리의 캐릭터는 순수 힘과 무기를 통해 자신의 공격력을 결정한다고 전제하고 로직을 구성
    // private final String name;         // Item 상속에 따라 불필요
    private final int bonusDamage;        // 무기 추가 공격력
    private final int staminaCost;        // 무기 공격 시 소모 기력
    private final ElementType elementType;    // 무기 원소 속성
    private final WeaponGrip weaponGrip;      // 한손 무기, 양손 무기 구분자

    public Weapon(String name, int weight, int goldValue,
                  int bonusDamage, int staminaCost, ElementType elementType,
                  WeaponGrip weaponGrip) {
        super(name, weight, goldValue);
        this.bonusDamage = bonusDamage;
        this.staminaCost = staminaCost;
        this.elementType = elementType;
        this.weaponGrip = weaponGrip;

        if (this.weaponGrip == WeaponGrip.ONE_HANDED) {
            super.addAllowedSlot(SlotType.MAIN_HAND);
            super.addAllowedSlot(SlotType.OFF_HAND);
        }

        if (this.weaponGrip == WeaponGrip.TWO_HANDED) {
            super.addAllowedSlot(SlotType.MAIN_HAND);
        }

    }

    public Weapon(String name, int bonusDamage, int staminaCost, ElementType elementType) {
        this(name, 10, 10, bonusDamage, staminaCost, elementType, WeaponGrip.ONE_HANDED);
    }

    public Weapon(String name, int bonusDamage, int staminaCost) {
        this(name, 10, 10, bonusDamage, staminaCost, ElementType.NORMAL, WeaponGrip.ONE_HANDED);     // 생성자 오버로딩을 통해 속성 미지정시 처리
    }

    // public String getName() { return name; }     // Item 상속에 따라 불필요
    public int getBonusDamage() { return bonusDamage; }
    public int getStaminaCost() { return staminaCost; }
    public ElementType getElementType() { return elementType; }

    public WeaponGrip getWeaponGrip() { return weaponGrip; }

}