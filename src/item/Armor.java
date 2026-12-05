package item;

import combat.ElementType;

public class Armor {

    // 방어구 컴포지션
    private String name;
    private int defenseValue;           // 방어력(데미지 감소량)
    private ElementType elementType;

    public Armor(String name, int defenseValue, ElementType elementType) {
        this.name = name;
        this.defenseValue = defenseValue;
        this.elementType = elementType;
    }

    public Armor(String name, int defenseValue) {
        this(name, defenseValue, ElementType.NORMAL);
    }

    public String getName() { return name; }
    public int getDefenseValue() { return defenseValue; }
    public ElementType getElementType() { return elementType; }

}