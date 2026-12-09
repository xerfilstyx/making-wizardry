import character.Character;
import character.*;
import event.ConsoleLogListener;
import event.EventBus;
import state.*;

import java.util.Scanner;

public class GameApp {

    // 3D 뷰 렌더러 선택과 아스키 렌더러의 독립 + 복습 과제

    /*

    1. 3D 뷰의 **3가지 렌더링 파이프라인**

    #### 1. 스텝 렌더러 (Step-based 2.5D / Painter's Algorithm)
    > *위저드리 1~7, 던전 마스터, 세계수의 미궁(Etrian Odyssey) 스타일*

    *   **원리:** 복잡한 3D 연산을 하지 않고, **거리별(거리 3 ➔ 거리 2 ➔ 거리 1)로 벽 사다리꼴 이미지를 뒤에서부터 앞으로 덧칠(Painter's Algorithm)**하는 기법입니다.
    *   내 눈앞의 타일 상태(`front1X, front1Y`, `front2X, front2Y`)만 검사해서,
        *   저 멀리 벽이 있으면 작은 사각형,
        *   코앞에 벽이 있으면 화면을 꽉 채우는 큰 사각형을 그립니다.
    *   **장점:** 매우 가볍고, 자바 내장 GUI(Swing / JavaFX)만으로도 외부 라이브러리 없이 순식간에 클래식 던전 화면을 구현할 수 있습니다.

    #### 2. 레이캐스팅 (Raycasting)
    > *울펜슈타인 3D(Wolfenstein 3D) 스타일*

    *   **원리:** 플레이어의 시선 각도(예: 60도 시야각, FOV)에 맞춰 가상의 광선(Ray) 수백 개를 부채꼴로 쏘아서 벽에 부딪히는 거리를 측정하고, 거리가 가까울수록 기둥을 높게 그리는 방식입니다.
    *   부드러운 연속 회전과 시선 처리가 가능합니다.

    #### 3. 폴리곤 기반 3D 엔진 (Modern 3D / Hardware Acceleration)
    > *위저드리 8 본편, 엘더스크롤 스타일*

    *   **원리:** 실제로 3차원 공간 `(X, Y, Z)`에 3D 큐브(벽) 메쉬를 배치하고, 카메라 객체를 플레이어의 좌표 `(playerX * tileSize, 0, playerY * tileSize)`에 둔 뒤, 바라보는 방향(`Direction`)에 맞춰 카메라의 Yaw 각도(0도, 90도, 180도, 270도)를 돌리는 방식입니다.
    *   **자바 생태계의 대표 도구:** **LibGDX** (가장 가볍고 2D/3D 겸용으로 표준적인 프레임워크) 또는 **jMonkeyEngine** (순수 자바 3D 엔진).

    2. 3D 뷰 렌더러의 선택

    *   **선택지 A: 콘솔 안에서 입체 원근감을 맛보는 '아스키 3D 와이어프레임' 렌더러 붙이기**
        *   별도의 윈도우 창을 띄우지 않고, 콘솔 창에서 텍스트 선(`\`, `/`, `|`, `_`)을 이용해 내 시선 앞의 복도와 벽을 원근감 있는 입체 와이어프레임 박스로 그려내는 가장 순수하고 빠른 방법.
    *   **선택지 B: 자바 표준 GUI(Swing/AWT) 윈도우 창을 띄워 2.5D 클래식 던전 뷰 완성하기**
        *   외부 설치 없이 자바 기본 기능만으로 진짜 윈도우 창(`JFrame`)을 띄우고, 키보드 이벤트와 연동하여 벽과 몬스터가 눈앞에 그려지는 그래픽 프로토타입을 완성하는 방법.
    *   **선택지 C: 상용 자바 3D 프레임워크(LibGDX)와의 연동 아키텍처(Bridge)로 직행하기**
        *   본격적인 위저드리 8 3D 화면을 위해, 우리의 엔진 데이터를 LibGDX 3D 카메라 및 3D 모델 렌더링 파이프라인에 어떻게 연결하는지 구조 설계로 직행하는 방법.

    3. 원근 투영(Perspective Projection)의 아스키 마법

    사람의 눈은 **"가까이 있는 물체는 크게, 멀리 있는 물체는 작게"** 인식하며, 평행한 복도의 천장과 바닥 선은 저 멀리 하나의 점(**소실점, Vanishing Point**)으로 모여듭니다.

    우리가 만든 2D 그리드에서 플레이어의 시선 앞 2개 타일을 검사합니다:
    *   **거리 1 (Front 1):** 바로 코앞 타일 `(x + dx, y + dy)`
    *   **거리 2 (Front 2):** 한 칸 더 먼 타일 `(x + 2*dx, y + 2*dy)`

    이 두 타일의 벽 여부에 따라 아스키 화면은 다음 **3가지 원근 형태**로 변신합니다:

    #### 형태 ①: 코앞이 벽으로 막혔을 때 (거리 1이 벽 `#`)
    *   벽이 시야를 가득 채우고 있으므로, 거대한 정면 벽면이 눈앞을 가로막습니다.
    ```text
    +-----------------------------------+
    |  # # # # # # # # # # # # # # # #  |
    |  #                             #  |
    |  #      [ 단 단 한  돌 벽 ]      #  |
    |  #                             #  |
    |  # # # # # # # # # # # # # # # #  |
    +-----------------------------------+
    ```

    #### 형태 ②: 앞은 뚫려있고 저 멀리가 벽일 때 (거리 1은 통로 `.`, 거리 2가 벽 `#`)
    *   양쪽 벽면과 천장/바닥이 대각선 소실선(`\`, `/`)을 그리며 안쪽으로 빨려 들어가고, 저 멀리 작은 벽면이 보입니다!
    ```text
    +-----------------------------------+
    |\                                 /|
    | \       +---------------+       / |
    |  \      |               |      /  |
    |   \     |   [먼 돌벽]    |     /   |
    |    \    |               |    /    |
    |     \   +---------------+   /     |
    |      \                     /      |
    +-----------------------------------+
    ```

    #### 형태 ③: 저 멀리까지 복도가 길게 뚫려있을 때 (거리 1, 2 모두 통로 `.`)
    *   소실선이 복도 끝 깊은 어둠 속의 소실점으로 무한히 이어집니다!
    ```text
    +-----------------------------------+
    |\                                 /|
    | \                               / |
    |  \           .....             /  |
    |   \          .   .            /   |
    |    \         .....           /    |
    |     \                       /     |
    |      \                     /      |
    +-----------------------------------+
    ```

    4. 아키텍처 원칙: 렌더러의 독립 (`AsciiViewportRenderer`)

    우리가 1~4단계를 거치며 배운 가장 위대한 원칙은 **"책임의 분리"**였습니다.
    이 뷰포트 아스키 그래픽을 `ExplorationState` 안에 줄줄이 코딩하면 코드가 또다시 더러워집니다.

    따라서 `world` 패키지 안에 화면 그리기만 전담하는 **`AsciiViewportRenderer` 클래스를 독립**시키겠습니다!

> #### [과제 요구사항]
>
> 1. **`src/world/AsciiViewportRenderer.java` 작성:**
>    *   정적 메서드 `public static void render(DungeonMap map, int px, int py, Direction dir)`를 구현하세요.
>    *   플레이어 시선 앞의 **거리 1 타일(`f1X, f1Y`)**과 **거리 2 타일(`f2X, f2Y`)**의 벽 여부를 `map.isReachable()`로 검사하세요.
>    *   검사 결과에 따라 위의 세 가지 형태(코앞 벽, 먼 벽, 끝없는 복도) 중 하나를 멋진 아스키 아트 프레임으로 콘솔에 출력하세요!
>
> 2. **`ExplorationState.java` 리팩토링:**
>    *   기존의 단순 텍스트 출력문이었던 `renderFirstPersonView()` 내부를 다음 단 한 줄로 교체하세요:
>        `AsciiViewportRenderer.render(context.getDungeonMap(), context.getPlayerX(), context.getPlayerY(), context.getPlayerDirection());`
>
> 3. **`GameApp.java` 실행 및 시연 검증:**
>    *   게임을 실행하여 콘솔에서 `A`, `D`로 고개를 돌릴 때마다 **눈앞의 아스키 3D 와이어프레임이 실시간으로 변신하는지** 확인하세요!
>    *   통로가 보이는 방향으로 `W`를 누르면 복도가 가까워지고, 벽에 다다르면 거대한 벽으로 화면이 바뀌는지 확인하세요!

    */

    public static void main(String[] args) {

        // 복습 과제: 3D 뷰 렌더러 선택과 아스키 렌더러의 독립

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
