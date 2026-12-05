package item;

import combat.ElementType;

public class Weapon {

    // 위저드리의 캐릭터는 순수 힘과 무기를 통해 자신의 공격력을 결정한다고 전제하고 로직을 구성
    private String name;
    private int bonusDamage;        // 무기 추가 공격력
    private int staminaCost;        // 무기 공격 시 소모 기력
    private ElementType elementType;    // 무기 원소 속성

    public Weapon(String name, int bonusDamage, int staminaCost, ElementType elementType) {
        this.name = name;
        this.bonusDamage = bonusDamage;
        this.staminaCost = staminaCost;
        this.elementType = elementType;
    }

    public Weapon(String name, int bonusDamage, int staminaCost) {
        this(name, bonusDamage, staminaCost, ElementType.NORMAL);     // 생성자 오버로딩을 통해 속성 미지정시 처리
    }

    public String getName() { return name; }
    public int getBonusDamage() { return bonusDamage; }
    public int getStaminaCost() { return staminaCost; }
    public ElementType getElementType() { return elementType; }

}