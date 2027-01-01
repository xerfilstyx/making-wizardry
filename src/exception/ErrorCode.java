package exception;

public enum ErrorCode {

    PARTY_FULL("파티 정원이 초과되었습니다."),
    PARTY_WIPED_OUT("파티가 전멸했습니다."),
    INSUFFICIENT_MANA("마나가 부족합니다."),
    INSUFFICIENT_STAMINA("기력이 부족합니다."),
    SPELL_NOT_LEARNED("습득하지 않은 마법입니다."),
    PARALYZED("마비 상태에서 행동할 수 없습니다."),
    INVENTORY_FULL("저장 공간이 가득 찼습니다."),
    INVALID_TARGET("유효한 대상이 아닙니다."),
    INVALID_SPELL_TARGET("유효한 마법 대상이 아닙니다."),
    ITEM_NOT_IN_INVENTORY("해당 아이템이 가방에 존재하지 않습니다."),
    INVALID_SLOT("해당 부위에 장착할 수 없는 아이템입니다"),
    DEAD_ACTION("사망한 상태에서는 행동할 수 없습니다.");

    private final String message;

    ErrorCode(String message) { this.message = message; }

    public String getMessage() { return message; }

}
