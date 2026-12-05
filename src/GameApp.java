import character.Character;
import character.*;
import state.*;

import java.util.Scanner;

public class GameApp {

    // 상태 패턴을 활용한 게임 흐름 제어 + 복습 과제

    /*

    1. 상태 패턴(State Pattern)
    *   플레이어는 3D 던전 복도를 뚜벅뚜벅 걸어 다닙니다. (**탐험 모드: Exploration**)
    *   그러다 복도 구석에서 순찰 중이던 고블린 무리와 눈이 마주치는 순간, 화면이 번쩍이며 전투 화면으로 전환됩니다! (**전투 모드: Combat**)
    *   전투 중에는 이동 키(W, A, S, D)가 잠기고, 오직 공격/마법/도주 커맨드만 활성화됩니다.
    *   고블린을 모두 처치하면 승리 팡파르와 함께 다시 복도를 걸어 다니는 화면으로 자연스럽게 복귀합니다.

    이처럼 **"현재 게임이 어떤 상태인가에 따라 플레이어의 입력과 게임의 규칙이 완전히 달라지는 메커니즘"**을 소프트웨어 공학에서는 **유한 상태 머신(FSM: Finite State Machine)**, 디자인 패턴에서는 **상태 패턴(State Pattern)**이라고 부릅니다.

    이를 거대한 if-else if 혹은 switch 조건문으로 처리하지 않고,

    *   **"상태 자체를 하나의 독립된 객체(클래스)로 만든다!"**
    *   `ExplorationState`, `CombatState`, `InventoryState` 클래스를 각각 따로 만듭니다.
    *   게임 본체(`GameContext`)는 그저 **"현재 상태야, 플레이어가 'MOVE'를 눌렀는데 네가 알아서 처리해"**라고 넘겨버립니다.
    *   상태 전환이 필요하면? `context.changeState(new CombatState())` 처럼 부품만 갈아 끼우면 끝납니다!

    2. 상태 패턴의 구성 요소

    ```
    [GameContext (게임 본체 / 상황판)]
       ├── Party playerParty (아군 파티)
       ├── GameState currentState (현재 활성화된 상태)
       └── changeState(GameState nextState) ➔ 상태 전환 총괄

    [interface GameState (모든 상태의 공통 규약)]
       ├── onEnter(context)   : 해당 상태로 들어올 때 1회 실행 (예: "전투 BGM 재생")
       ├── handleInput(context, command) : 플레이어 입력 처리
       └── onExit(context)    : 해당 상태를 빠져나갈 때 1회 실행 (예: "전리품 정산")

    [구체적인 상태 구현체들]
       ├── ExplorationState (탐험: 이동, 몬스터 조우 시 전투 상태로 전환)
       ├── CombatState      (전투: 턴제 큐 실행, 적 전멸 시 탐험 상태로 복귀)
       └── InventoryState   (가방: 아이템 사용 및 열람)
    ```

    3. 구체적인 아키텍쳐의 구성

    ① 공통 인터페이스: `src/state/GameState.java` - 상태 시작(onEnter()), 플레이어 입력(handleInput()), 상태 퇴장(onExit())
    ② 상태 관리 본체: `src/state/GameContext.java` - 상태의 전환과 관련된 메서드, 사용자의 입력을 받아 처리(적용)하는 메서드가 반드시 필요합니다.
    특히 각 현재 상태 객체에게 명령 처리를 전적으로 위임하는 것이 핵심입니다!
    ```

> #### [과제 요구사항]
>
> 1. **신규 패키지 `state` 생성 및 클래스 작성:**
>    *   `src/state/GameState.java` (인터페이스: `onEnter`, `handleInput`, `onExit`)
>    *   `src/state/GameContext.java` (상태를 쥐고 전환을 조율하는 컨텍스트)
>
> 2. **`ExplorationState.java` 구현 (탐험 상태):**
>    *   `onEnter`: `"던전 복도를 탐험합니다. (명령어: MOVE, REST)"` 출력.
>    *   `handleInput`:
>        *   `"MOVE"` 입력 시: `"발걸음을 옮깁니다..."` 출력 후, 적 무리(`Party monsterParty`)를 생성하여 **`context.changeState(new CombatState(monsterParty))`로 전투 상태로 전환**하세요!
>        *   `"REST"` 입력 시: 파티원들의 체력과 스태미너를 회복.
>    *   `onExit`: `"탐험을 멈추고 긴장 상태로 전환합니다."` 출력.
>
> 3. **`CombatState.java` 구현 (전투 상태):**
>    *   생성자로 적 파티(`Party monsterParty`)를 전달받습니다.
>    *   `onEnter`: `"적과 조우했습니다! 전투가 시작됩니다! (명령어: FIGHT)"` 출력 및 몬스터 상태 출력.
>    *   `handleInput`:
>        *   `"FIGHT"` 입력 시:
>            *   `turnQueue`를 만들어 아군과 적군의 이니셔티브를 굴려 넣고, 1턴 동안 서로 가장 앞선 타겟(`getFrontTarget()`)을 공격하도록 `CombatEngine.executeAttack()`을 실행합니다.
>            *   공격 후 **적 파티가 전멸(`monsterParty.isAllWipedOut()`)했는지 검사**하세요.
>            *   전멸했다면 `"전투에서 승리했습니다!"` 출력 후 **`context.changeState(new ExplorationState())`를 호출하여 다시 탐험 모드로 복귀**하세요!
>    *   `onExit`: `"전투 상태를 종료하고 무기를 거둡니다."` 출력.
>
> 4. **`GameApp.java` 시뮬레이션:**
>    *   아군 파티(전사, 도적)를 생성하고 `GameContext`를 초기 상태(`new ExplorationState()`)로 시작합니다.
>    *   가상의 입력 시나리오를 연속으로 주입해 봅니다:
>        *   `context.processInput("MOVE");` ➔ 탐험 중 적 조우하여 전투로 전환!
>        *   `context.processInput("FIGHT");` ➔ 전투 1라운드 진행!
>        *   적 전멸할 때까지 `"FIGHT"` ➔ 적 사망 후 자동으로 다시 탐험 상태로 복귀하는지 확인!
>        *   복귀 후 다시 `context.processInput("MOVE");` ➔ 또 다음 방으로 이동하는 루프 확인!

    */

    public static void main(String[] args) {

        // 복습 과제: 상태 패턴을 활용한 게임 흐름 제어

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
