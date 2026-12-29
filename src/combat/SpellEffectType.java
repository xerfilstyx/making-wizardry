package combat;

public enum SpellEffectType {

    DAMAGE("점의 피해를 줍니다."),
    HEAL("점의 체력을 회복합니다."),
    BUFF("만큼 능력치를 강화합니다."),
    DEBUFF("만큼 능력치를 약화합니다.");

    private final String effectPhrase;

    SpellEffectType(String effectPhrase) { this.effectPhrase = effectPhrase; }

    public String getEffectPhrase() { return effectPhrase; }

}
