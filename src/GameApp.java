import java.util.List;

public class GameApp {

    // 중간 점검: 아키텍처 종합 리뷰 및 리팩토링

    /*

    1. 예외 처리의 실제 활용 방식
        1)  **UI 피드백 및 효과음 재생:**
        *   `catch (InsufficientStaminaException e)` 블록에 걸리면:
        *   화면 중앙에 붉은색 플로팅 텍스트로 *"스태미너가 부족합니다!"*를 띄우고,
        *   스피커로 둔탁한 삑삑 에러 사운드(부저음)를 재생합니다.
        2)  **몬스터 AI의 차선책(Fallback) 선택:**
        *   고블린 AI가 강력한 스킬 공격을 시도하다가 `InsufficientStaminaException`을 잡으면:
        *   *"아, 스태미너가 없네? 그럼 이번 턴엔 그냥 일반 평타를 치거나 방어(Defend) 자세를 취해야겠다"* 하고 차선책 로직으로 우아하게 전환합니다.
        3)  **상태 롤백 (Transaction Rollback):**
        *   복잡한 마법 시전 도중 에러가 나면, 이미 소모된 마나를 돌려주고 캐릭터의 애니메이션을 원래대로 되돌리는 복구 작업을 `catch`문 안에서 처리합니다.

    2. 전용 커스텀 예외 리팩토링

    ##### 해법 A: "에러 코드(Enum) + 단 하나의 예외 클래스"
    예외 클래스를 수십 개 만들지 않고, **`GameRuleException` 딱 하나만** 만듭니다. 대신 내부에 **에러의 종류를 나타내는 `Enum`**을 품게 만듭니다.

    ```java
    // 1. 에러의 종류를 Enum으로 깔끔하게 정리
    public enum ErrorCode {
        PARTY_FULL("파티 정원이 초과되었습니다."),
        INSUFFICIENT_STAMINA("스태미너가 부족합니다."),
        DEAD_ACTION("사망한 상태에서는 행동할 수 없습니다.");

        private final String defaultMessage;
        ErrorCode(String msg) { this.defaultMessage = msg; }
    }

    // 2. 예외 클래스는 이거 딱 하나만 유지!
    public class GameRuleException extends RuntimeException {
        private final ErrorCode errorCode;

        public GameRuleException(ErrorCode errorCode) {
            super(errorCode.defaultMessage);
            this.errorCode = errorCode;
        }
        public ErrorCode getErrorCode() { return errorCode; }
    }

    // 3. 던질 때:
    throw new GameRuleException(ErrorCode.PARTY_FULL);

    // 4. 잡을 때:
    catch (GameRuleException e) {
        if (e.getErrorCode() == ErrorCode.PARTY_FULL) { ... }
    }
    ```
    이렇게 하면 클래스 수십 개를 만들 필요 없이 `Enum`에 상수 하나만 툭툭 추가하면 끝나므로 극도로 컴팩트해집니다!

    ##### 해법 B: 함수형 프로그래밍 스타일 (`Result` 객체 반환)
    최신 언어들(Rust, Kotlin)이나 현대 자바 고수들은 아예 예외(`throw`) 자체를 기피하고, **"성공 또는 실패의 결과"를 담은 불변 레코드**를 반환하는 방식을 선호합니다.
    *   `public record ActionOutcome(boolean isSuccess, String errorMsg)`
    *   시스템 에러(Null, 메모리 부족, 파일 깨짐)만 `Exception`으로 던지고,
    *   게임 규칙(스태미너 부족, 빗나감)은 그냥 정상적인 게임의 한 결과이므로 **레코드에 담아서 반환**하는 것입니다.

    ---

### [이번 세션의 3대 리팩토링 미션]

#### 미션 1: 잡다한 예외 클래스 다이어트 (`ErrorCode` 도입)
*   **문제점:** `PartyFullException`, `InsufficientStaminaException` 등 클래스 파일만 늘어나는 고전적 구조.
*   **해결:** 예외 클래스들을 싹 지우고, **`ErrorCode` Enum** 하나와 **단일 `GameRuleException`**으로 완전히 슬림화합니다.

#### 미션 2: 스탯 오염 버그 원천 차단 (Derived Stat 정규화)
*   **문제점:** `equipWeapon()`에서 `this.strength += bonus` 처럼 캐릭터의 기본 힘과 스태미너 소모량 변수 자체를 덮어쓰고 있었습니다. (나중에 버프 마법이 걸리거나 무기를 벗을 때 스탯이 꼬임)
*   **해결:**
    *   캐릭터의 `strength`는 항상 **'순수 기본 힘'**으로 보존합니다.
    *   `getTotalAttackPower()`와 `getRequiredStamina()` 메서드를 만들어, **공격하는 순간에만 무기 수치를 합산하여 동적으로 계산(Computed Property)**하도록 바꿉니다.

#### 미션 3: 파티 캡슐화 완벽 봉쇄
*   **문제점:** `Party.getMembers()`가 내부 리스트를 그대로 노출하여 외부에서 마음대로 지우거나 추가할 위험이 있음.
*   **해결:** `Collections.unmodifiableList(members)`로 감싸서 반환해, 외부에서는 오직 '읽기(조회)'만 가능하도록 안전핀을 꽂습니다.

>> #### [과제 요구사항]
> 1. `ErrorCode.java`와 `GameRuleException.java`를 작성하고, 불필요해진 구형 예외 클래스 파일들은 깔끔하게 정리합니다.
> 2. `Character.java`에서 `equipWeapon()` 내부의 스탯 덧셈/뺄셈(`this.strength += ...`, `this.staminaCost += ...`)을 전부 제거하고, `getTotalAttackPower()` 및 `getRequiredStamina()`를 도입하세요.
> 3. `Party.java`의 `getMembers()`에 `Collections.unmodifiableList`를 적용하세요.
> 4. `GameApp.java`에서:
>    *   `catch (GameRuleException e)` 하나로 잡은 뒤, `switch (e.getErrorCode())` 또는 `if (e.getErrorCode() == ...)`를 활용하여 에러 종류별로 메시지를 분기 처리해 보세요.

    */

    public static void main(String[] args) {

        // 복습 과제: 중간 점검: 아키텍처 종합 리뷰 및 리팩토링

        System.out.println("==================================================");
        System.out.println("   위저드리 8 엔진 1~3단계 리팩토링 종합 검증 테스트   ");
        System.out.println("==================================================\n");

        // [검증 1] 스탯 오염 방지 및 동적 계산(Derived Stat) 테스트
        System.out.println("▶ [검증 1] 순수 힘 보존 및 무기 교체 스탯 계산 검증");
        Character fighter = new Character("전사", 100, 15, 100, 10);
        System.out.println("전사의 순수 기본 힘: " + fighter.getStrength()); // 15여야 함
        System.out.println("전사의 맨손 공격력: " + fighter.getTotalAttackPower()); // 15여야 함

        Weapon ironSword = new Weapon("철검", 10, 10, ElementType.NORMAL);
        fighter.equipWeapon(ironSword);
        System.out.println("철검(+10) 착용 후 총 공격력: " + fighter.getTotalAttackPower()); // 25여야 함
        System.out.println("철검 착용 후에도 전사의 순수 힘: " + fighter.getStrength()); // 여전히 15로 무결해야 함!
        System.out.println();

        // [검증 2] 파티 컬렉션 캡슐화 불변 뷰(UnmodifiableList) 검증
        System.out.println("▶ [검증 2] 파티 캡슐화 안전핀(외부 조작 차단) 검증");
        Party party = new Party();
        party.addMember(fighter);

        try {
            // 외부에서 파티 정원 규칙을 무시하고 강제로 리스트를 조작하려 시도!
            Character hacker = new Character("해커", 10, 10, 10, 10);
            party.getMembers().add(hacker);
            System.out.println("❌ 버그 발생: 외부에서 파티 리스트를 직접 변조했습니다!");
        } catch (UnsupportedOperationException e) {
            System.out.println("✔ 안전 확인: Collections.unmodifiableList가 외부의 리스트 변조 시도를 완벽 차단했습니다!");
        }
        System.out.println();

        // [검증 3] ErrorCode Enum 기반 단일 예외 처리 (switch 패턴 분기)
        System.out.println("▶ [검증 3] 단일 GameRuleException과 ErrorCode 분기 검증");

        // 시나리오 3-A: 스태미너 고갈 테스트
        Weapon bfs = new Weapon("초거대 대검", 50, 999, ElementType.FIRE);
        fighter.equipWeapon(bfs);
        Character goblin = new Character("고블린", 50, 5, 50, 8);

        handleGameAction(() -> fighter.attack(goblin));

        // 시나리오 3-B: 파티 6인 초과 가입 테스트
        handleGameAction(() -> {
            System.out.println("\n[파티 모집] 7명의 동료 가입 시도 중...");
            List<Character> recruits = List.of(
                    new Character("도적", 80, 10, 80, 15),
                    new Character("사제", 70, 5, 80, 10),
                    new Character("마법사", 50, 20, 60, 12),
                    new Character("발키리", 120, 15, 100, 11),
                    new Character("로드", 140, 18, 90, 8),
                    new Character("음유시인", 75, 8, 70, 14) // 7번째!
            );
            for (Character c : recruits) {
                party.addMember(c);
                System.out.println("-> " + c.getName() + " 파티 가입 성공!");
            }
        });

        // 시나리오 3-C: 사망자 행동 시도 테스트
        handleGameAction(() -> {
            System.out.println("\n[사망자 행동] 빈사 상태 고블린의 공격 시도...");
            goblin.takeDamage("치명타", 9999, ElementType.NORMAL); // 고블린 즉사
            goblin.attack(fighter); // 사망 상태에서 공격 시도!
        });
    }

    // 예외를 받아 ErrorCode별로 예쁘게 UI 피드백을 주는 통합 에러 핸들러
    private static void handleGameAction(Runnable action) {
        try {
            action.run();
        } catch (GameRuleException e) {
            System.out.print("⚠️ [시스템 감지] ");
            // ErrorCode Enum 하나로 모든 예외 상황을 깔끔하게 스위칭!
            switch (e.getErrorCode()) {
                case INSUFFICIENT_STAMINA ->
                        System.out.println("기력 부족 경고! 스태미너가 모자라 행동할 수 없습니다. (" + e.getMessage() + ")");
                case PARTY_FULL ->
                        System.out.println("파티 정원 초과! 더 이상 동료를 받을 수 없습니다. (최대 6명)");
                case DEAD_ACTION ->
                        System.out.println("사망 판정! 쓰러진 캐릭터는 행동할 수 없습니다. (" + e.getMessage() + ")");
                default ->
                        System.out.println("규칙 위반 발생: " + e.getMessage());
            }
        }
    }


}
