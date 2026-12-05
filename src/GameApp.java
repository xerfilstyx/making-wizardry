import character.Character;
import character.*;
import event.ConsoleLogListener;
import event.EventBus;
import state.*;

import java.util.Scanner;

public class GameApp {

    // 옵저버 패턴과 이벤트 시스템 구현 + 복습 과제

    /*

    1. 이벤트 주도 아키텍쳐의 개념: 게임 엔진은 콘솔 창(`System.out.println`)에 관심이 없다
    *   전투 수치를 계산해야 할 순수한 계산 엔진이 `SoundEngine.playSound("sword_clang.wav")`, `ParticleEngine.spawnBloodEffect()` 같은 그래픽/오디오 코드를 잔뜩 품게 되면, 로직과 화면의 분리는 완전히 물거품이 됩니다.
    *   전투 엔진은 화면이나 사운드가 어떻게 돌아가는지 전혀 알 필요가 없습니다. 그저 사건이 터졌을 때 **"이런 일이 일어났습니다!" 하고 전파(Event)를 쏘아 올리기만(Publish)** 하면 됩니다.

    ```
    [CombatEngine (방송국)]
       │
       │ "도적이 고블린에게 25의 치명타 피해를 입히고 사살함!" (AttackEvent 발행)
       ▼
    [EventBus (전파 탑)]
       │
       ├──▶ [ConsoleLogListener (콘솔 라디오)]: "콘솔 창에 텍스트 로그 출력"
       ├──▶ [AudioListener (오디오 라디오)]  : "효과음(칼 휘두르는 소리, 비명 소리) 재생"
       └──▶ [3DViewListener (그래픽 라디오)] : "고블린 머리 위에 25 띄우고 사망 애니메이션 재생"
    ```

    -> 전투 엔진은 라디오 청취자가 1명이든 100명이든, 콘솔 창이든 화려한 3D 화면이든 신경 쓰지 않습니다. 이것이 바로 상용 게임 엔진의 심장이라 불리는 **'이벤트 주도 아키텍처(Event-Driven Architecture)'**입니다.

    2. 이벤트 DTO, 청취자 (인터페이스), 전파 중계소

    1)  **`GameEvent` (사건 데이터):**
        *   무슨 일이 일어났는지를 담는 불변의 영수증 (Record).
        *   예: `AttackEvent` (공격자, 피격자, 피해량, 치명타 여부, 사망 여부)
    2)  **`GameEventListener` (청취자 인터페이스):**
        *   전파를 수신할 모든 리스너들의 규약: `void onEvent(GameEvent event);`
    3)  **`EventBus` (전파 중계소):**
        *   리스너들을 등록(`register`)받고, 이벤트가 들어오면 모든 리스너에게 뿌려주는(`publish`) 중앙 통제소.

    ```
    public class EventBus {
        // 라디오 청취자(리스너) 명단
        private static final List<GameEventListener> listeners = new ArrayList<>();

        // 청취자 등록
        public static void register(GameEventListener listener) {
            listeners.add(listener);
        }

        // 전파 방송 (이벤트 발생 시 모든 청취자에게 전달)
        public static void publish(GameEvent event) {
            for (GameEventListener listener : listeners) {
                listener.onEvent(event);    // ConsoleLogListener, AudioListener, 3DViewListener 등 각각의 리스너가 정의하고 있는 onEvent()을 통해 기능에 맞게 대응(다형성)
            }
        }
    }

    public class ConsoleLogListener implements GameEventListener {

        @Override
        public void onEvent(GameEvent event) {
            // [패턴 매칭] 들어온 이벤트가 공격 이벤트라면 콘솔에 출력!
            if (event instanceof AttackEvent attack) {
                if (attack.hasAdvantage()) { ... }
            }
        }
    ```

    3. 실무에서 사용하는 **4대 이벤트 패밀리(Family)** 분류

    | 분류 (Event Family) | 대표적인 이벤트 클래스들 | 실전 활용처 |
    | :--- | :--- | :--- |
    | **1. 전투 이벤트군** (Combat) | `AttackEvent` (피해 발생)<br>`DeathEvent` (사망 발생)<br>`CombatEndedEvent` (전투 종료/승리) | 3D 피격 이펙트, 피격 사운드, 킬 카운트 집계, 전투 승리 팡파르 BGM |
    | **2. 생명주기 / 상태 전환** (Lifecycle) | `StateChangedEvent` (상태 전환됨)<br>`TurnStartedEvent` (새 라운드 시작) | 화면 UI 모드 전환, 턴 큐 알림, 미니맵 갱신 |
    | **3. 아이템 / 인벤토리** (Inventory) | `ItemUsedEvent` (물약/스크롤 소모)<br>`EquipmentChangedEvent` (장비 착용/해제)<br>`LootAcquiredEvent` (아이템 획득) | 가방 UI 갱신, 장비 탈착 사운드, 인벤토리 정리 |
    | **4. 탐험 / 환경 상호작용** (World) | `PartyMovedEvent` (1보 전진함)<br>`TrapTriggeredEvent` (함정 밟음)<br>`DoorOpenedEvent` (문 열림) | 발소리 사운드, 3D 카메라 이동, 함정 그래픽 |

    4. 현대 자바가 주는 축복: "레코드(Record)는 1줄이다!"

    과거 자바 8 시절에는 이벤트 클래스를 하나 만들려면 30~40줄씩 보일러플레이트 코드를 써야 했기 때문에 15개만 만들어도 부담스러웠습니다.

    하지만 우리가 배운 최신 자바의 **`record`**를 활용하면, 이벤트 파일 하나는 **단 한 줄**로 끝납니다:

    ```java
    // 전투 종료 이벤트: 단 1줄!
    public record CombatEndedEvent(boolean isVictory, int expEarned, int goldEarned) implements GameEvent {}

    // 상태 전환 이벤트: 단 1줄!
    public record StateChangedEvent(String previousState, String newState) implements GameEvent {}
    ```

    5. DTO 반환(AttackResult)과 이벤트(AttackEvent)의 관계성

    ```
    [CombatEngine.executeAttack(attacker, target)]
       │
       ├──▶ 1. [Return AttackResult] (동기적 반환)
       │        └── 수신자: CombatState (지휘관)
       │        └── 용도: "적이 죽었으니 루프 중단하고 승리 처리하자!" (게임 룰 제어)
       │
       └──▶ 2. [Publish AttackEvent] (비동기적 방송)
                └── 수신자: ConsoleLogListener, AudioListener, 3DParticleListener (관찰자들)
                └── 용도: "화면에 글자 찍고, 3D 스파크 튀기고, 사운드 틀자!" (시청각 연출)
    ```

> #### [과제 요구사항]
>
> 1. **신규 패키지 `event` 생성 및 클래스 작성:**
>    *   `src/event/GameEvent.java` (인터페이스)
>    *   `src/event/AttackEvent.java` (Record: `attackerName`, `targetName`, `damage`, `hasAdvantage`, `isTargetKilled`)
>    *   `src/event/GameEventListener.java` (인터페이스: `void onEvent(GameEvent event)`)
>    *   `src/event/EventBus.java` (중계소: `register`, `publish`)
>    *   `src/event/ConsoleLogListener.java` (이벤트를 받아 콘솔에 예쁘게 찍어주는 리스너)
>
> 2. **`CombatEngine.java` 수정:**
>    *   데미지 계산과 체력 차감이 끝난 직후, 결과를 이벤트로 만들어 전파를 쏩니다!
>        ```java
>        EventBus.publish(new AttackEvent(
>            attacker.getName(), target.getName(), finalDamage,
>            result.hasElementalAdvantage(), !target.isAlive()
>        ));
>        ```
>
> 3. **`CombatState.java` 다이어트:**
>    *   `CombatState` 내부의 `System.out.println("🗡️ [" + attacker.getName() + "] -> ...")`와 사망 출력문을 **전부 삭제**하세요.
>    *   전투 루프는 이제 글자를 찍지 않고 오직 `CombatEngine.executeAttack()`만 묵묵히 호출합니다. (로그 출력은 `EventBus`를 통해 `ConsoleLogListener`가 알아서 가로채서 화면에 찍어줍니다!)
>
> 4. **`GameApp.java` 검증:**
>    *   게임 시작 직전(`main` 맨 첫 줄)에 리스너를 딱 한 번 등록합니다:
>        `EventBus.register(new ConsoleLogListener());`
>    *   게임을 실행하여 `MOVE` ➔ `FIGHT`를 진행했을 때, **`CombatState` 안에 출력문이 하나도 없음에도 콘솔에 `[전투 로그]`가 완벽하게 찍히는지 확인**하세요!

    */

    public static void main(String[] args) {

        // 복습 과제: 옵저버 패턴과 이벤트 시스템 구현

        EventBus.register(new ConsoleLogListener());

        System.out.println("==================================================");
        System.out.println("    ★ WIZARDRY 8 JAVA ENGINE (FSM PROTOTYPE) ★    ");
        System.out.println("==================================================");

        // 1. 플레이어 2인 파티 결성
        Party myParty = new Party();
        Character warrior = new Character("발키리", Profession.FIGHTER, 120, 22, 100, 11);
        Character rogue = new Character("닌자", Profession.ROGUE, 80, 16, 90, 16);

        myParty.addMember(warrior);
        myParty.addMember(rogue);

        // 2. 게임 컨텍스트 생성 (탐험 상태로 시작)
        GameContext game = new GameContext(myParty, new ExplorationState());

        // 3. 실제 유저 키보드 입력 루프 (Scanner)
        Scanner scanner = new Scanner(System.in);
        while (game.isRunning()) {
            System.out.print("\n[플레이어 명령 입력] > ");
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                game.processInput(input);
            }
        }
        scanner.close();
        System.out.println("프로그램이 정상 종료되었습니다.");

    }

}
