package item;

import combat.ElementType;

public class Weapon extends EquipmentItem {

    // 위저드리의 캐릭터는 순수 힘과 무기를 통해 자신의 공격력을 결정한다고 전제하고 로직을 구성
    // private final String name;         // Item 상속에 따라 불필요
    private final WeaponCategory weaponCategory;    // 무기의 종류
    private final WeaponGrip weaponGrip;      // 한손 무기, 양손 무기 구분자
    private final int bonusDamage;        // 무기 추가 공격력
    private final int staminaCost;        // 무기 공격 시 소모 기력
    private final ElementType elementType;    // 무기 원소 속성

    public Weapon(String name, int weight, int goldValue,
                  WeaponCategory weaponCategory, WeaponGrip weaponGrip,
                  int bonusDamage, int staminaCost, ElementType elementType) {
        super(name, weight, goldValue);
        this.weaponCategory = weaponCategory;
        this.weaponGrip = weaponGrip;
        this.bonusDamage = bonusDamage;
        this.staminaCost = staminaCost;
        this.elementType = elementType;

        if (this.weaponGrip == WeaponGrip.ONE_HANDED) {
            super.addAllowedSlot(SlotType.MAIN_HAND);
            super.addAllowedSlot(SlotType.OFF_HAND);
        }

        if (this.weaponGrip == WeaponGrip.TWO_HANDED) {
            super.addAllowedSlot(SlotType.MAIN_HAND);
        }

    }

    public Weapon(String name, WeaponCategory weaponCategory, WeaponGrip weaponGrip, int bonusDamage, int staminaCost, ElementType elementType) {
        this(name, calculateWeight(weaponCategory, weaponGrip), calculateGoldValue(bonusDamage, elementType),
                weaponCategory, weaponGrip,
                bonusDamage, staminaCost, elementType);
    }

    public Weapon(String name, int bonusDamage, int staminaCost, ElementType elementType) {
        this(name, calculateWeight(WeaponCategory.SWORD, WeaponGrip.ONE_HANDED), calculateGoldValue(bonusDamage, ElementType.NORMAL),
                WeaponCategory.SWORD, WeaponGrip.ONE_HANDED,
                bonusDamage, staminaCost, elementType);     // 생성자 오버로딩을 통해 속성 미지정시 처리
    }

    public Weapon(String name, int bonusDamage, int staminaCost) {
        this(name, calculateWeight(WeaponCategory.SWORD, WeaponGrip.ONE_HANDED), calculateGoldValue(bonusDamage, ElementType.NORMAL),
                WeaponCategory.SWORD, WeaponGrip.ONE_HANDED,
                bonusDamage, staminaCost, ElementType.NORMAL);     // 생성자 오버로딩을 통해 속성 미지정시 처리
    }

    private static int calculateWeight(WeaponCategory category, WeaponGrip grip) {
        return (int) Math.max(1, category.getBaseWeight() * (grip == WeaponGrip.TWO_HANDED ? 1.8 : 1.0));
    }

    private static int calculateGoldValue(int bonusDamage, ElementType elementType) {
        return (int) 50 + (bonusDamage * 20) + (elementType != ElementType.NORMAL ? 100 : 0);
    }

    @Override
    public String toString() {
        return super.toString() + "\n공격력: " + getBonusDamage() + ", 기력 소모: " + getStaminaCost() + ", 속성: " + getElementType()
                + "\n종류: " + this.getWeaponCategory().getDisplayName() + ", 양손 여부: " + this.getWeaponGrip().getDisplayName()
                + "\n아이템 스탯: " + this.getStatBonuses().toString();
    }

    // public String getName() { return name; }     // Item 상속에 따라 불필요
    public int getBonusDamage() { return bonusDamage; }
    public int getStaminaCost() { return staminaCost; }
    public ElementType getElementType() { return elementType; }
    public WeaponCategory getWeaponCategory() { return weaponCategory; }
    public WeaponGrip getWeaponGrip() { return weaponGrip; }

}