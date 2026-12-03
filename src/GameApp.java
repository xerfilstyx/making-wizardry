public class GameApp {

    // enum 클래스(열거형)의 개념과 활용

    /*
    1. 왜 필요한가: '고정된 선택지(상수 데이터)' -> 6대 원소, 직업군, 방위(동서남북) 등을 표현하는 데 가장 합리적인 방식

    2. 자바 enum의 특징

    **자바의 Enum:** 내부적으로 **완전한 하나의 '클래스(Class)'**입니다.
    *   JVM이 프로그램 시작 시 정해진 개수만큼만 인스턴스를 딱 하나씩 생성하여 보장하는 **싱글톤(Singleton) 객체**입니다.
    *   따라서 **필드(상태), 생성자, 심지어 고유한 메서드(행동)**까지 가질 수 있습니다!

    자바 Enum을 사용하면:
    1.  **컴파일 타임 안전성:** 오타가 나면 빌드 자체가 되지 않습니다. IDE가 자동 완성을 지원합니다.
    2.  **`==` 연산자로 초고속 비교 가능:** 모든 Enum 상수는 메모리에 단 하나만 존재하는 객체이므로, 무거운 문자열 비교(`.equals()`) 대신 메모리 주소를 바로 비교하는 `==`를 쓸 수 있어 성능이 극도로 빠릅니다.

    */

    public static void main(String[] args) {

        Character fighter = new Character("파이터", 100, 15, 100);
        Character goblin = new Character("고블린", 30, 2, 50);

        // [복습 과제] 파이터가 고블린을 공격한 뒤, 스태미너 물약을 사용하여 회복하는지를 확인, 이후 고블린이 체력 회복 물약을 사용하여 회복하는지를 확인
        Weapon claymore = new Weapon("클레이모어", 20, 20);
        Armor leatherArmor = new Armor("가죽 갑옷", 8);
        Usable staminaPotion = new StaminaPotion("스태미너 물약", 1, 10, 10);
        Usable healingPotion = new HealingPotion("체력 회복 물약", 1, 20,15);

        fighter.equipWeapon(claymore);
        goblin.equipArmor(leatherArmor);

        // 파이터가 고블린을 공격
        fighter.attack(goblin);
        // 스태미너 회복
        fighter.useItem(staminaPotion);
        // 고블린이 체력 회복
        goblin.useItem(healingPotion);

    }

    // 헬퍼 메서드

}
