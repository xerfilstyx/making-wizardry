package combat;

public enum ElementType {

    // enum 상수 선언. 상수와 표시 이름(한글) 생성자에 전달
    FIRE("화염"),
    ICE("냉기"),
    EARTH("대지"),
    NORMAL("무속성");

    // enum 또한 필드를 가질 수 있음
    private final String displayName;

    // 생성자는 private
    ElementType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() { return displayName; }

    // enum 또한 고유의 메서드를 가질 수 있음. 여기서는 속성 상성과 그 배율을 계산하는 메서드를 구현
    public double getDamageMultiplier(ElementType targetElement) {

        // 공격자 또는 방어자가 무속성이라면 상성 없음(1.0배)
        if (this == NORMAL || targetElement == NORMAL) return 1.0;

        // 화염은 대지에 강하고(1.5배), 냉기에 약하다(0.5배)
        if (this == FIRE) {
            if (targetElement == EARTH) return 1.5;
            if (targetElement == ICE) return 0.5;
        }

        // 냉기는 화염에 강하고(1.5배), 대지에 약하다(0.5배)
        if (this == ICE) {
            if (targetElement == FIRE) return 1.5;
            if (targetElement == EARTH) return 0.5;
        }

        // 대지는 냉기에 강하고(1.5배), 화염에 약하다(0.5배)
        if (this == EARTH) {
            if (targetElement == ICE) return 1.5;
            if (targetElement == FIRE) return 0.5;
        }

        // 동일 속성끼리는 상성 없음(1.0배)
        return 1.0;

    }

}
