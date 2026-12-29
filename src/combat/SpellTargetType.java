package combat;

public enum SpellTargetType {

    SINGLE_ENEMY("단일의 적에게"),
    ALL_ENEMIES("모든 적에게"),
    SINGLE_ALLY("단일의 동료에게"),
    ALL_ALLIES("모든 동료에게");

    private final String targetPhrase;

    SpellTargetType(String targetPhrase) { this.targetPhrase = targetPhrase; }

    public String getTargetPhrase() { return targetPhrase; }

}