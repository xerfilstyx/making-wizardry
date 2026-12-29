package item;

// EquipmentItem 클래스의 객체(장비 아이템)에 붙어 있는 각종 스탯 수치를 태그화하는 enum

public enum StatType {

    MAX_HP("최대 체력"),
    MAX_MP("최대 마나"),
    MAX_STAMINA("최대 스태미너"),
    STRENGTH("힘"),
    INTELLIGENCE("지능"),
    SPEED("속도"),
    DEFENSE("방어력"),
    BONUS_DAMAGE("추가 공격력");

    private final String displayName;

    StatType(String displayName) { this.displayName = displayName; }

    public String getDisplayName() { return displayName; }

}
