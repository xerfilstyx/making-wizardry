import java.util.PriorityQueue;

public class GameApp {

    // 예외 처리와 커스텀 예외 설계 + 복습 과제

    /*

    1. `return false`나 `return null`의 문제점: **'침묵의 버그(Silent Failure)'**, NPE

    2. 에외 처리

    *   스태미너가 부족하면 조용히 `null`을 돌려주는 대신, **"스태미너 부족 예외"**를 던집니다.
    *   파티 정원이 꽉 찼는데 동료를 더 넣으려 하면 **"파티 정원 초과 예외"**를 던집니다.
    *   그리고 게임의 최상위 루프(메인 엔진)에서 **`try-catch`** 그물망을 쳐두고, 호루라기 소리가 나면 게임을 튕기지 않고 플레이어 화면에 *"스태미너가 부족합니다!"*라는 경고창만 띄운 뒤 다음 입력을 기다립니다.

    3. 체크 예외(Checked) vs 언체크 예외(Unchecked)

    자바의 예외는 크게 두 가지 족보가 있습니다. 현업 게임 개발에서 무엇을 써야 하는지 아는 것이 핵심입니다.

    | 구분 | 체크 예외 (`Exception` 상속) | 언체크 / 런타임 예외 (`RuntimeException` 상속) |
    | :--- | :--- | :--- |
    | **컴파일러의 감시** | 무조건 `try-catch`나 `throws`를 강제함 | `try-catch`를 강제하지 않음 (자유로움) |
    | **용도** | 파일 읽기 실패, 네트워크 끊김 등 외부 환경 문제 | **프로그래머의 실수, 게임 내부 규칙 위반** |
    | **게임 개발에서의 선택** | 게임 루프 코드가 지저분해져서 **기피함** | **99%의 게임 룰 예외는 런타임 예외로 제작!** |

    위저드리 8과 같은 게임 엔진에서는 비즈니스 로직(게임 룰) 예외를 만들 때 무조건 **`RuntimeException`을 상속받아 커스텀 예외를 만드는 것이 정석**입니다.

    4. 전용 커스텀 예외 설계

    ① 기반 예외: `GameRuleException.java`
    모든 게임 규칙 위반의 부모가 되는 예외입니다.
    ```java
    // RuntimeException을 상속받아 지저분한 throws 선언을 생략합니다.
    public class GameRuleException extends RuntimeException {
        public GameRuleException(String message) {
            super(message);
        }
    }
    ```
    ② 구체적인 예외들: 파티 만석 & 스태미너 부족
    ```java
    // 파티가 꽉 찼을 때
    public class PartyFullException extends GameRuleException {
        public PartyFullException(String message) {
            super(message);
        }
    }

    // 스태미너가 모자랄 때
    public class InsufficientStaminaException extends GameRuleException {
        public InsufficientStaminaException(String message) {
            super(message);
        }
    }
    ```

    ③ 캐릭터의 공격 메서드: `null` 대신 예외 던지기

    ④ 게임 루프에서의 안전한 처리: `try-catch`

> #### [과제 요구사항]
>
> 1. **커스텀 예외 클래스 작성:**
>    *   `GameRuleException.java`: `RuntimeException` 상속.
>    *   `PartyFullException.java`: `GameRuleException` 상속.
>    *   `InsufficientStaminaException.java`: `GameRuleException` 상속.
>
> 2. **기존 메서드 리팩토링:**
>    *   **`Party.java`의 `addMember`:**
>        *   반환 타입을 `void`로 변경합니다.
>        *   정원(`MAX_SIZE = 6`)이 찼는데 동료를 추가하려 하면 `throw new PartyFullException("파티 정원(6명)이 초과되었습니다.");`를 던지세요.
>    *   **`Character.java`의 `attack`:**
>        *   위의 예시 코드처럼 스태미너 부족 시 `null` 대신 `throw new InsufficientStaminaException(...)`을 던지도록 수정하세요.
>
> 3. **`GameApp.java` 검증 시나리오:**
>    *   **시나리오 A (파티 정원 초과 테스트):**
>        *   `Party` 객체에 캐릭터를 반복문으로 7명 추가해 봅니다.
>        *   `try-catch`로 감싸서 7번째 멤버 추가 시 `PartyFullException`이 잡히고 `"⚠️ [파티 가입 실패] 파티 정원(6명)이 초과되었습니다."` 문구가 뜨는지 확인하세요.
>    *   **시나리오 B (스태미너 고갈 테스트):**
>        *   스태미너가 적은 캐릭터로 계속 공격을 시도하다가, 스태미너가 바닥났을 때 `InsufficientStaminaException`이 안전하게 잡혀 게임이 튕기지 않고 로그가 출력되는지 확인하세요.

    */

    public static void main(String[] args) {

        // 복습 과제: 예외 처리와 커스텀 예외 설계

        // 새로운 캐릭터 생성
        Character rogue = new Character("민첩한 도적", 100, 15, 100, 18);
        Character knight = new Character("육중한 기사", 180, 20, 100, 5);
        Character priest = new Character("느긋한 사제", 70, 5, 100, 12);
        Character mage = new Character("총명한 마법사", 50, 30, 100, 10);
        Character warlock = new Character("중이병 흑마법사", 65, 25, 100, 16);

        Character goblin = new Character("보통의 고블린", 120, 10, 100, 10);
        Character golem = new Character("느려터진 골렘", 200, 30, 100, 3);

        Weapon bigFuckingStaminaSword = new Weapon("BFS", 1, 999);
        knight.equipWeapon(bigFuckingStaminaSword);

        // 복습 과제. 게임 루프에서의 예외 처리

        // 스테미너 요구량이 캐릭터 최대치를 넘은 경우 처리
        try {
            AttackResult result = knight.attack(goblin);
            System.out.println(result.attackerName() + "의 공격 성공! " + result.damage() + " 데미지!");
        } catch (InsufficientStaminaException e) {
            System.out.println("[행동 실패] " + e.getMessage());
        } catch (GameRuleException e) {
            System.out.println("[규칙 위반] " + e.getMessage());
        }

        try {
            Party party1 = new Party();
            party1.addMember(rogue);
            party1.addMember(knight);
            party1.addMember(priest);
            party1.addMember(mage);
            party1.addMember(warlock);
            party1.addMember(goblin);
            party1.addMember(golem);
        } catch (PartyFullException e) {
            System.out.println("[파티 알람] " + e.getMessage());
        } catch (GameRuleException e) {
            System.out.println("[규칙 위반] " + e.getMessage());
        }

    }

    // 헬퍼 메서드

}
