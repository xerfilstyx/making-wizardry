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

    > #### [과제 요구사항]
>
> 1. **`ElementType.java` 작성:**
>    *   위에서 설명한 `FIRE`, `ICE`, `EARTH`, `NORMAL` 상수를 포함하고, 한글 이름(`displayName`)과 `getDamageMultiplier(ElementType targetElement)` 메서드를 갖는 Enum을 작성하세요.
>
> 2. **무기와 방어구에 속성 부여 (컴포지션 확장):**
>    *   **`Weapon.java`:** `private ElementType element;` 필드를 추가하세요. (생성자에서 지정, 미지정 시 `NORMAL`)
>        *   `getElement()` 게터 추가.
>    *   **`Armor.java`:** `private ElementType element;` 필드를 추가하세요. (갑옷의 원소 방어 속성)
>        *   `getElement()` 게터 추가.
>
> 3. **데미지 계산식에 속성 상성 반영 (`takeDamage` 또는 공격 로직 확장):**
>    *   공격 시 상대에게 데미지를 줄 때, **공격 무기의 속성**과 **방어구의 속성**을 비교하여 상성 배율(`multiplier`)을 구합니다.
>    *   *팁:* `takeDamage(int damage, ElementType attackElement)` 형태로 메서드를 오버로딩하거나 수정하여, 들어오는 공격의 속성을 받아 방어구의 속성과 비교하도록 구현하면 아주 깔끔합니다.
>    *   최종 데미지 공식 예시:
>        `최종 데미지 = (기본 공격력 * 속성 배율) - 방어력` (최소 1뎀 보정 유지)
>
> 4. **`GameApp.java` 검증 시나리오:**
>    *   파이터에게 **화염의 대검**(`FlameSword`: 공격력 20, 소모 스태미너 15, 속성 `ElementType.FIRE`)을 장착합니다.
>    *   고블린 A에게 **대지의 갑옷**(`EarthArmor`: 방어력 5, 속성 `ElementType.EARTH`)을 입힙니다.
>    *   고블린 B에게 **냉기의 갑옷**(`WaterArmor`: 방어력 5, 속성 `ElementType.WATER`)을 입힙니다.
>    *   파이터가 고블린 A(상성 우위: 1.5배)를 공격했을 때와 고블린 B(상성 열위: 0.5배)를 공격했을 때 들어가는 피해량의 차이를 콘솔 출력으로 확인하세요.

    */

    public static void main(String[] args) {

        Character fighter = new Character("파이터", 100, 15, 100);
        Character goblinA = new Character("고블린 A", 30, 2, 50);
        Character goblinB = new Character("고블린 B", 30, 2, 50);
        Character monk = new Character("몽크", 100, 10, 100);

        // 복습 과제
        //        파이터에게 화염의 대검(FlameSword: 공격력 20, 소모 스태미너 15, 속성 ElementType.FIRE)을 장착합니다.
        //        고블린 A에게 대지의 갑옷(EarthArmor: 방어력 5, 속성 ElementType.EARTH)을 입힙니다.
        //        고블린 B에게 냉기의 갑옷(IceArmor: 방어력 5, 속성 ElementType.WATER)을 입힙니다.
        //        파이터가 고블린 A(상성 우위: 1.5배)를 공격했을 때와 고블린 B(상성 열위: 0.5배)를 공격했을 때 들어가는 피해량의 차이를 콘솔 출력으로 확인하세요.
        //        맨손 무기 캐릭터로 고블린 A. B를 공격하여 속성 피해량의 차이가 어떠한지 확인하세요.

        Weapon flameSword = new Weapon("화염의 대검", 20, 15, ElementType.FIRE);
        Armor earthArmor = new Armor("대지의 갑옷", 5, ElementType.EARTH);
        Armor iceArmor = new Armor("냉기의 갑옷", 5, ElementType.ICE);

        fighter.equipWeapon(flameSword);
        goblinA.equipArmor(earthArmor);
        goblinB.equipArmor(iceArmor);

        // 몽크(맨손 무기)가 고블린 A를 공격
        monk.attack(goblinA);

        // 몽크(맨손 무기)가 고블린 B를 공격
        monk.attack(goblinB);

        // 파이터가 고블린 A를 공격
        fighter.attack(goblinA);

        // 파이터가 고블린 B를 공격
        fighter.attack(goblinB);

    }

    // 헬퍼 메서드

}
