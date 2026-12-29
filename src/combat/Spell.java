package combat;

public enum Spell {

    FIRE_BOLT("화염 탄환", "불타는 작은 돌을 적에게 던져, ",
            8, 20, ElementType.FIRE, SpellTargetType.SINGLE_ENEMY, SpellEffectType.DAMAGE),
    FIREBALL("파이어볼", "불타는 큰 구체를 적에게 던져, ",
            22, 24, ElementType.FIRE, SpellTargetType.ALL_ENEMIES, SpellEffectType.DAMAGE),
    ICE_LANCE("얼음 창", "뾰족한 얼음 창을 적에게 던져, ",
            12, 28, ElementType.ICE, SpellTargetType.SINGLE_ENEMY, SpellEffectType.DAMAGE),
    HEAL_WOUNDS("상처 치유", "동료의 상처에 성스러운 빛이 스며들어, ",
            10, 30, ElementType.NORMAL, SpellTargetType.SINGLE_ALLY, SpellEffectType.HEAL),
    GROUP_HEAL("광역 상처 치유", "모든 동료들에게 성스러운 빛이 강림하여, ",
            30, 10, ElementType.NORMAL, SpellTargetType.ALL_ALLIES, SpellEffectType.HEAL);

    private final String displayName;
    private final String description;
    private final int mpCost;
    private final int basePower;
    private final ElementType element;
    private final SpellTargetType targetType;
    private final SpellEffectType effectType;

    Spell(String displayName, String description,
          int mpCost, int basePower, ElementType element,
          SpellTargetType targetType, SpellEffectType effectType) {
        this.displayName = displayName;
        this.description = description;
        this.mpCost = mpCost;
        this.basePower = basePower;
        this.element = element;
        this.targetType = targetType;
        this.effectType = effectType;
    }

    public String getDisplayName() { return displayName; }
    public int getMpCost() { return mpCost; }
    public int getBasePower() { return basePower; }
    public ElementType getElement() { return element; }
    public SpellTargetType getTargetType() { return targetType; }
    public SpellEffectType getEffectType() { return effectType; }

    public String toString() {
        return "[" + displayName + "] " + description + targetType.getTargetPhrase() + " 기본 " + basePower + effectType.getEffectPhrase();
    }

}
