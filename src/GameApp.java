import character.Character;
import character.*;
import event.ConsoleLogListener;
import event.EventBus;
import state.*;

import java.util.Scanner;

public class GameApp {

    // 3D 뷰 확장과 1인칭 시선 벡터 수학 + 복습 과제

    /*

    1. 절대 좌표(World Space) vs 1인칭 상대 시선(Camera Space)

    위저드리 8, 던전 마스터, 둠(DOOM) 같은 1인칭 게임의 대원칙은 다음과 같습니다:

    **"플레이어에게 동서남북이란 없다. 오직 '내 앞(전진)'과 '내 뒤(후진)', 그리고 '좌회전'과 '우회전'이 있을 뿐이다!"**

    *   **`W` (전진):** 내가 바라보는 방향(시선)으로 1보 전진.
    *   **`S` (후진):** 시선 반대 방향으로 1보 후진.
    *   **`A` (좌회전):** 내 발은 그대로 있고, 고개만 왼쪽으로 **90도 회전**.
    *   **`D` (우회전):** 내 발은 그대로 있고, 고개만 오른쪽으로 **90도 회전**.

    이를 구현하려면 플레이어의 상태에 **"내가 지금 어디를 바라보고 있는가? (Facing Direction)"**라는 방향 벡터가 추가되어야 합니다.

    2. 시선 (단위) 벡터와 90도 회전 구현

    ```text
           북(NORTH, 0)
                ▲
     서(WEST, 3) ┼ 동(EAST, 1)
                ▼
           남(SOUTH, 2)
    ```

    [1] **시선에 따른 전진 벡터 `(dx, dy)`:**
        *   `NORTH`: Y가 줄어듦 `(dx = 0, dy = -1)`
        *   `EAST` : X가 늘어남 `(dx = 1, dy = 0)`
        *   `SOUTH`: Y가 늘어남 `(dx = 0, dy = 1)`
        *   `WEST` : X가 줄어듦 `(dx = -1, dy = 0)`

    [2] **90도 회전의 수학적 트릭 (원형 회전):**
        *   **우회전 (Clockwise):** 순번이 1씩 증가합니다. `(현재번호 + 1) % 4`
            *   북(0) ➔ 동(1) ➔ 남(2) ➔ 서(3) ➔ 북(0)
        *   **좌회전 (Counter-Clockwise):** 순번이 1씩 감소합니다. `(현재번호 + 3) % 4` (음수 방지 트릭)
            *   북(0) ➔ 서(3) ➔ 남(2) ➔ 동(1) ➔ 북(0)

    이 수학을 자바 `Enum`으로 캡슐화한다면 어떨까요?

    ```
    public enum Direction { ... // 중간 생략

        // [회전 수학] 오른쪽으로 90도 고개 돌리기
        public Direction turnRight() {
            return values()[(ordinal() + 1) % 4];
        }

        // [회전 수학] 왼쪽으로 90도 고개 돌리기
        public Direction turnLeft() {
            return values()[(ordinal() + 3) % 4];
        }

    }
    ```

    3. 1인칭 시야(Frustum) 기하학: "내 눈앞에 무엇이 보이는가?"

    플레이어가 좌표 `(X, Y)`에 서서 특정 `Direction`을 바라보고 있다면:
    *   **바로 눈앞 타일 (거리 1):** `front1X = X + dx`, `front1Y = Y + dy`
    *   **저 멀리 보이는 타일 (거리 2):** `front2X = X + (dx * 2)`, `front2Y = Y + (dy * 2)`

    ```
    [플레이어가 북쪽을 볼 때]
      거리 2 :  (X, Y-2)  <--- 저 멀리 복도 끝
      거리 1 :  (X, Y-1)  <--- 바로 코앞
      플레이어: (X, Y)    <--- 나
    ```

    이 좌표를 `dungeonMap.isReachable(front1X, front1Y)`에 물어보면:
    *   눈앞이 벽(`#`)이라면? ➔ **내 코앞을 가로막은 거대한 돌벽**이 보입니다!
    *   눈앞이 길(`.`)이고 저 멀리가 벽이라면? ➔ **저 멀리 벽이 보이는 기다란 복도**가 보입니다!

    이것을 콘솔 텍스트로 시각화(원근감 아스키 뷰)하면, 별도의 무거운 3D 엔진 없이도 **내 코드가 3D 시선 벡터를 완벽하게 계산하고 있음을 즉시 체감**할 수 있습니다!

> #### [과제 요구사항]
>
> 1. **`src/world/Direction.java` (Enum) 작성:**
>    *   위의 코드처럼 `NORTH`, `EAST`, `SOUTH`, `WEST`와 `dx`, `dy`, `turnLeft()`, `turnRight()`를 구현하세요.
>
> 2. **`GameContext.java`에 시선 방향 추가:**
>    *   필드로 `private Direction playerDirection = Direction.NORTH;` 추가.
>    *   게터 `getPlayerDirection()` 및 세터 `setPlayerDirection(Direction d)` 추가.
>
> 3. **`ExplorationState.java`의 1인칭 조작계 개편:**
>    *   **명령어 개편 (W, A, S, D 지원):**
>        *   `"W"` (전진): 현재 바라보는 방향의 `(dx, dy)`만큼 전진 이동 시도! (벽 충돌 체크 후 확률적 조우)
>        *   `"S"` (후진): 현재 바라보는 방향의 반대 `(-dx, -dy)`만큼 후진 이동 시도!
>        *   `"A"` (좌회전): 좌표 이동 없이 `context.setPlayerDirection(currentDir.turnLeft())` 호출!
>        *   `"D"` (우회전): 좌표 이동 없이 `context.setPlayerDirection(currentDir.turnRight())` 호출!
>        *   `"MAP"` (지도): 기존 미니맵 출력.
>    *   이동하거나 회전할 때마다 **"현재 시선 방향(북/동/남/서)"과 "눈앞의 시야 상태"**를 출력하세요.
>
> 4. **1인칭 시야 렌더링 맛보기 (벽/통로 감지):**
>    *   눈앞 타일(`front1X, front1Y`)을 검사하여:
>        *   벽인 경우: `"[시야] 눈앞이 단단한 돌벽으로 가로막혀 있습니다. (전진 불가)"`
>        *   통로인 경우: `"[시야] 앞쪽으로 어두운 복도가 길게 뚫려 있습니다. (전진 가능)"`
>        을 출력하도록 해보세요.

    */

    public static void main(String[] args) {

        // 복습 과제: 3D 뷰 확장과 1인칭 시선 벡터 수학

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
