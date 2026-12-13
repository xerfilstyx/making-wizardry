package item;

import combat.ElementType;

public class Armor extends Item implements Equippable {

    // 방어구 컴포지션
    // private final String name;
    private final int defenseValue;           // 방어력(데미지 감소량)
    private final ElementType elementType;
    private final SlotType slotType;

    public Armor(String name, int weight, int goldValue,
                 int defenseValue, ElementType elementType, SlotType slotType) {
        super(name, weight, goldValue);
        this.defenseValue = defenseValue;
        this.elementType = elementType;
        this.slotType = slotType;
    }

    public Armor(String name, int defenseValue, ElementType elementType) {
        this(name, 10, 10, defenseValue, elementType, SlotType.BODY);
    }

    public Armor(String name, int defenseValue, SlotType slotType) {
        this(name, 10, 10, defenseValue, ElementType.NORMAL, slotType);
    }

    // public String getName() { return name; }
    public int getDefenseValue() { return defenseValue; }
    public ElementType getElementType() { return elementType; }

    public SlotType getSlotType() { return slotType; }

}