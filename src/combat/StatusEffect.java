package combat;

// 전투시의 상태(버프, 디버프, 지속 데미지, 마비 등)를 정의하는 enum

public enum StatusEffect {

    POISON("중독"),
    PARALYSIS("마비"),
    WARCRY("전투의 함성"),
    CURSE("고통의 저주");

    private final String displayName;

    StatusEffect(String displayName) { this.displayName = displayName; }

    public String getDisplayName() { return displayName; }

}
