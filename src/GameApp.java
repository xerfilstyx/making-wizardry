import character.Character;
import character.*;
import event.ConsoleLogListener;
import event.EventBus;
import state.*;

import java.util.Scanner;

public class GameApp {

    // NIO와 2차원 좌표계 던전 + 복습 과제

    /*

    1. 위저드리 8 던전의 정체: 2차원 그리드(Grid) 맵

    위저드리 8의 화려한 3D 화면 뒤편에 숨겨진 실체는 무엇일까요?
    놀랍게도 체스판 같은 **2차원 좌표계(X, Y)와 동서남북(방위)의 결합**입니다!

    ```text
    #####   (#: 벽, .: 통로, S: 시작점, E: 출구)
    #S..#   -> 플레이어 초기 위치: (1, 1)
    #.#.#   -> (2, 1)로 전진 가능!
    #...#   -> (1, 2)는 벽('#')이므로 전진 불가!
    #####
    ```

    게임 엔진은 하드디스크에 저장된 이 텍스트 설계도를 읽어와 2차원 배열(`char[][]`)로 메모리에 올린 뒤, 플레이어가 `MOVE`를 외칠 때마다:
        *   *"앞 칸이 통로(`.`)인가, 아니면 벽(`#`)인가?"*
        *   벽이면 **"쿵! 벽에 부딪혔습니다"** 메시지를 띄우고,
        *   통로면 **좌표를 `(X+1, Y)`로 이동시키고 조우(Encounter) 주사위**를 굴립니다.

    2. 현대 자바의 파일 I/O와 `try-with-resources`

    ```java
    public class DungeonLoader {
    public static List<String> loadMapLines(String filePath) {
        try {
            // 파일을 한 줄씩 리스트로 초고속 로딩!
            return Files.readAllLines(Path.of(filePath));
        } catch (Exception e) { ... }
    ```

    3. 2차원 그리드 던전 클래스: 텍스트 라인들을 2차원 배열로 품고, 벽 충돌 판정을 내려주는 전담 클래스 설계

    ```java
    public class DungeonMap {
    private final char[][] grid;
    private final int width;
    private final int height;

    public DungeonMap(List<String> mapLines) {
        // 텍스트 라인들을 2차원 배열로 변환
    }

    public boolean isWalkable(int x, int y) { ... } // 벽이 아니고 맵 밖으로 나가지 않는가? 검증

    public void printMap(int playerX, int playerY) { ... } // 맵 디버깅용 출력
    ```

> #### [과제 요구사항]
>
> 1. **신규 패키지 `world` 생성 및 클래스 작성:**
>    *   `src/world/DungeonMap.java`:
>        *   2차원 문자 배열(`char[][] grid`)을 가지고 맵을 구성합니다.
>        *   `isWalkable(int x, int y)`: 벽(`#`) 충돌 판정 메서드 구현.
>        *   `printMap(int playerX, int playerY)`: 플레이어 위치(`P`)를 포함해 미니맵을 찍어주는 메서드 구현.
>
> 2. **`ExplorationState.java`, `GameContext.java`의 좌표계 연동:**
>    *   `GameContext.java` 필드로 `private DungeonMap dungeonMap;`과 플레이어 좌표 `private int playerX = 1; private int playerY = 1;`을 추가하세요.
>    *   (기본 맵은 5x5 크기의 미로 문자열 리스트로 생성자에서 초기화합니다.)
>    *   **명령어 확장:**
>        *   `"MOVE_N"` (북/위쪽: Y-1), `"MOVE_S"` (남/아래쪽: Y+1), `"MOVE_W"` (서/왼쪽: X-1), `"MOVE_E"` (동/오른쪽: X+1) 로 사방 이동을 구현하세요! *(기존 `MOVE` 대신 쓰거나 함께 지원)*
>        *   이동하려는 목표 좌표가 `dungeonMap.isWalkable(targetX, targetY)`인지 검사합니다:
>            *   **벽인 경우:** `"쿵! 단단한 돌벽에 부딪혔습니다! 앞으로 나아갈 수 없습니다."` 출력.
>            *   **통로인 경우:** 좌표를 갱신하고, **일정 확률(예: 40%)로 `EncounterService.generateEncounter()`를 호출해 전투 상태로 진입**합니다!
>        *   `"MAP"` 입력 시: `dungeonMap.printMap(playerX, playerY)`를 호출해 현재 위치가 표시된 미니맵을 출력하세요!
>
> 3. **`GameApp.java` 검증 시뮬레이션:**
>    *   게임을 실행하여 콘솔에서:
>        *   `MAP`을 쳐서 미니맵을 확인하고,
>        *   벽 쪽으로 이동을 시도하여 충돌 방어 메시지를 확인하고,
>        *   통로를 따라 이동하다가 조우(Encounter)가 터져 전투가 벌어지는지 확인하세요!

    */

    public static void main(String[] args) {

        // 복습 과제: NIO와 2차원 좌표계 던전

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
