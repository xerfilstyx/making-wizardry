package item;

import combat.ElementType;

public class Armor extends EquipmentItem {

    // 방어구 컴포지션
    // private final String name;
    private final ArmorMaterial material;
    private final ArmorType armorType;
    private final int defenseValue;           // 방어력(데미지 감소량)
    private final ElementType elementType;

    public Armor(String name, int weight, int goldValue,
                 ArmorMaterial material, ArmorType armorType,
                 int defenseValue, ElementType elementType) {
        super(name, weight, goldValue);
        this.material = material;
        this.armorType = armorType;
        this.defenseValue = defenseValue;
        this.elementType = elementType;
        this.addAllowedSlot(this.armorType.getTargetSlot());
    }

    public Armor(String name,
                 ArmorMaterial material, ArmorType armorType,
                 int defenseValue, ElementType elementType) {
        this(name,
                calculateWeight(material, armorType),
                calculateGoldValue(defenseValue, material, elementType),
                material, armorType,
                defenseValue, elementType);
    }

    public Armor(String name, ArmorType armorType, int defenseValue) {
        this(name,
                calculateWeight(ArmorMaterial.LEATHER, armorType),
                calculateGoldValue(defenseValue, ArmorMaterial.LEATHER, ElementType.NORMAL),
                ArmorMaterial.LEATHER, armorType,
                defenseValue, ElementType.NORMAL);
    }

    public Armor(String name, int defenseValue) {
        this(name,
                calculateWeight(ArmorMaterial.LEATHER, ArmorType.CHEST),
                calculateGoldValue(defenseValue, ArmorMaterial.LEATHER, ElementType.NORMAL),
                ArmorMaterial.LEATHER, ArmorType.CHEST,
                defenseValue, ElementType.NORMAL);
    }

    private static int calculateWeight(ArmorMaterial material, ArmorType armortype) {
        return (int) Math.max(1, armortype.getBaseWeight() * material.getWeightMultiplier());
    }

    private static int calculateGoldValue(int defenseValue, ArmorMaterial material, ElementType elementType) {
        return (int) ((30 + defenseValue * 15) * material.getValueMultiplier()) + (elementType != ElementType.NORMAL ? 100 : 0);
    }

    @Override
    public String toString() {
        return super.toString() + "\n방어력: " + getDefenseValue() + ", 속성: " + getElementType()
                + "\n부위: " + this.getArmorType().getTargetSlot() + ", 재질: " + this.getMaterial().getDisplayName()
                + "\n아이템 스탯: " + this.getStatBonuses().toString();
    }

    // public String getName() { return name; }
    public ArmorType getArmorType() { return armorType; }
    public ArmorMaterial getMaterial() { return material; }
    public int getDefenseValue() { return defenseValue; }
    public ElementType getElementType() { return elementType; }

}