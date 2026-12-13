import character.Character;
import character.*;
import event.ConsoleLogListener;
import event.EventBus;
import gui.DungeonWindow;
import state.*;

import javax.swing.*;
import java.util.Scanner;

public class GameApp {

    // 자바 스윙의 주요 구성 요소(프레임, 패널, 리스너) + 복습 과제

    /*

    1. 스윙(Swing)의 2대 기둥인 프레임과 패널

    ```
    [DungeonWindow (JFrame)]
       └── 창 크기 (800 x 600), 제목 표시줄, 창 닫기(X) 처리
           └── [DungeonCanvas (JPanel)] ➔ 여기가 바로 우리의 도화지!
                  ├── paintComponent(Graphics g) ➔ 천장, 바닥, 돌벽 폴리곤 색칠
                  └── KeyListener ➔ W, A, S, D 키보드 입력을 즉시 감지
    ```

    1)  **`JFrame`:** 윈도우 창 그 자체입니다. (도화지를 끼우는 '액자')
    2)  **`JPanel`:** 실제 그림이 그려지는 종이입니다. 자바가 이 패널을 화면에 띄울 때 **`paintComponent(Graphics g)`**라는 메서드를 자동으로 호출해 주는데, 우리는 이 안에 넘겨받은 **붓(`Graphics2D g2d`)**을 쥐고 벽과 바닥을 색칠하기만 하면 됩니다!

    1-2. JFrame의 구조

    ```text
    Object
      └── Component  (x, y 좌표, 너비, 높이, 배경색 등 수십 개의 필드 보유)
            └── Container  (도화지를 품을 수 있는 자식 컴포넌트 리스트 List<Component> 보유)
                  └── Window  (OS의 윈도우 창과 통신하는 네이티브 창 핸들러 보유)
                        └── Frame  (창 제목 타이틀바 문자열, 크기 조절 가능 여부 필드 보유)
                              └── JFrame  (스윙 전담 버퍼 및 닫기 버튼 동작 필드 보유)
                                    └── DungeonWindow (질문자님이 만든 클래스!)
    ```

    1-3. pack()과 setLocationRelativeTo()

    ### 1. `pack()`: "액자틀에 속지 않고 도화지 크기를 지켜내는 마법"

    많은 분들이 의문을 가집니다:
    > *"앞에서 `setSize(800, 600)`으로 창 크기를 정했는데, 왜 굳이 `pack()`을 또 호출할까?"*

    여기에는 게임 프로그래머를 괴롭히는 **'OS 창틀(윈도우 테두리와 타이틀바)의 함정'**이 숨어 있습니다.

    #### 만약 `setSize(800, 600)`만 쓴다면?
    *   자바가 Windows나 macOS에게 *"800x600 크기로 창 만들어줘"*라고 요청합니다.
    *   그러면 OS는 **상단 제목 표시줄(X 버튼 있는 바, 약 30픽셀)과 좌우 외곽선 테두리(약 8픽셀씩)를 '포함해서' 전체 창을 800x600**으로 만듭니다.
    *   **결과:** 정작 우리가 그림을 그리는 내부 도화지(`DungeonCanvas`)는 창틀에 깎여서 **가로 약 784, 세로 약 562**로 쪼그라들어 버립니다!
    *   우리는 800x600 수학으로 폴리곤을 그리고 있는데, 도화지가 찌그러지니 하단 HUD 글자가 잘리거나 그림이 뭉개지는 참사가 발생합니다.

    #### 해결사: `pack()`의 원리
    그래서 게임 개발자들은 `setSize()` 대신 **`pack()`**을 씁니다.

    ```
    [비유: 맞춤형 액자 제작]
    1. 도화지(DungeonCanvas)에 선언: "내 그림은 정확히 800x600이어야 해!" (setPreferredSize)
    2. 프레임에 도화지를 끼움: frame.add(canvas);
    3. 포장 명령: frame.pack();
    ```

    *   `pack()`을 실행하면, 윈도우 프레임(`JFrame`)은 자식인 캔버스에게 물어봅니다:
        *"너 완벽하게 그림 그리려면 크기가 얼마나 필요하니?"*
    *   캔버스가 *"정확히 가로 800, 세로 600이요!"*라고 대답하면,
    *   `pack()`은 그 **800x600 도화지 크기에 OS의 타이틀바와 테두리 두께를 '바깥쪽으로 덧붙여서' 전체 창 크기를 알아서 약 816 x 638로 확장(포장, Pack)**해 줍니다.
    *   **결과:** 도화지 내부 면적이 **1픽셀의 오차도 없이 완벽한 800 x 600으로 보장**됩니다!

    ### 2. `setLocationRelativeTo(null)`: "모니터 정중앙 배치 마법"

    이름만 보면 대단히 기괴합니다:
    > *"상대적인 위치를 정한다(`setLocationRelativeTo`)면서, 왜 대상을 아무것도 없는 `null`로 줄까?"*

    이 메서드의 본래 용도는 이렇습니다:
    *   `setLocationRelativeTo(부모창)`: 어떤 팝업창을 띄울 때 "부모창의 정중앙"에 오도록 정렬하는 메서드입니다.
    *   그런데 인자로 **`null`(아무것도 없음)을 전달하면, 자바는 "아, 기준이 되는 부모창이 없으니 '컴퓨터 모니터 화면 전체'를 기준으로 삼아라"**라고 해석합니다.

    #### 만약 이 코드가 없다면?
    윈도우 창을 띄웠을 때 모니터의 왼쪽 맨 위 구석탱이`(x=0, y=0)`에 바짝 붙어서 창이 열리므로 매우 흉측하고 불편합니다.

    이걸 화면 정중앙으로 옮기려면 원래는 이런 귀찮은 수학 계산을 해야 합니다:
    ```java
    // [옛날 방식] 화면 크기 구해서 중앙 좌표 계산하기
    Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
    int x = (screen.width - 800) / 2;
    int y = (screen.height - 600) / 2;
    this.setLocation(x, y); // 중앙으로 이동
    ```
    자바 설계자들은 이 4줄짜리 코드를 매번 치는 게 너무 번거로우니, **`setLocationRelativeTo(null)` 딱 한 줄로 모니터 화면 해상도를 자동으로 계산해서 창을 정중앙에 턱 얹어주도록 치트키**를 만들어 둔 것입니다.

    2. 2.5D 사다리꼴(Trapezoid) 원근법의 비밀

    ```text
    (0, 0) --------------------------------------- (800, 0)
     \                                             /
      \  (120, 60) ------------------- (680, 60)  /
       \   |                                 |   /
    좌  \  |                                 |  /  우
    측   \ |          [ 정 면 벽 면 ]         | /   측
    벽   / |                                 | \   벽
       /   |                                 |   \
      /  (120, 390) ----------------- (680, 390)  \
     /                                             \
    (0, 450) ------------------------------------- (800, 450)
    ```

    1)  **천장과 바닥:**
        *   천장(위쪽 절반): 칠흑 같은 암청색 (`new Color(25, 25, 35)`)
        *   바닥(아래쪽 절반): 묵직한 돌바닥 흙색 (`new Color(40, 35, 30)`)
    2)  **좌우 측면 벽 (사다리꼴):**
        *   왼쪽 벽의 네 모서리 좌표: `(0, 0)`, `(120, 60)`, `(120, 390)`, `(0, 450)`
        *   이 네 점을 잇고 어두운 회색으로 채우면 **완벽한 원근감을 가진 왼쪽 벽면**이 됩니다!
    3)  **정면 벽 (직사각형):**
        *   거리 1(코앞): `(120, 60)`에서 시작하는 거대한 밝은 회색 사각형!
        *   거리 2(먼 벽): `(260, 130)`에서 시작하는 더 작고 어두운 사각형!
        *   통로(끝없는 복도): 복도 끝을 상징하는 완전한 암흑 사각형!

    3. 실시간 키보드 조작: `KeyListener`

    콘솔에서는 `MOVE` 치고 엔터, `W` 치고 엔터를 쳐야 했지만,
    스윙 창에서는 **`KeyListener`**를 등록해 두면 **키보드의 `W`, `A`, `S`, `D`를 누르는 그 순간** 컴퓨터가 번개처럼 반응하여:

    ```java
    // 키보드를 톡 누르는 순간!
    if (e.getKeyCode() == KeyEvent.VK_W) {
        context.processInput("W"); // 앞으로 전진!
    }
    canvas.repaint(); // [화면 즉시 다시 그리기!]
    ```

    3-2. 키 리스너, 키 어댑터의 구조 = 이벤트 리스너

    #### 1. `addKeyListener(...)` ➔ "라디오 등록 (EventBus.register)"
    *   윈도우 창(`JFrame`)에게 *"야, 플레이어가 키보드를 누르면 딴 데로 가지 말고 이 리스너 객체에게 소식을 전해줘!"*라고 등록하는 구독 메서드입니다.

    #### 2. `KeyListener` (인터페이스) vs `KeyAdapter` (클래스)의 차이
    *   본래 자바의 키보드 규약인 **`KeyListener` 인터페이스는 3개의 메서드**를 강제합니다:
        1. `keyTyped()`: 문자가 타이핑되었을 때
        2. `keyPressed()`: 물리적인 키보드 버튼이 딸깍 **눌렸을 때(Down)**
        3. `keyReleased()`: 물리적인 키보드 버튼에서 손을 **뗐을 때(Up)**
    *   **문제 발생:** 게임 개발자는 주로 '키가 눌리는 순간(`keyPressed`)' 딱 하나만 필요한데, 인터페이스를 직접 쓰면 쓰지도 않는 2개 메서드를 빈 껍데기(`{}`)로 억지로 작성해야 하는 귀찮음이 생깁니다.
    *   **해결사 `KeyAdapter`:** 자바 개발진이 세 메서드를 미리 빈 껍데기로 구현해 둔 추상 클래스입니다. 개발자는 이 어댑터를 상속받아서 **내가 필요한 `keyPressed()` 딱 하나만 골라서 재정의(오버라이드)**하면 됩니다!

    #### 3. `new KeyAdapter() { ... }` ➔ "익명 내부 클래스 (일회용 객체)"
    *   이 키보드 리스너는 오직 이 창 안에서만 딱 1번 쓰고 버릴 녀석입니다.
    *   굳이 `MyDungeonKeyHandler.java`라는 새 파일(클래스)을 만들지 않고, **메서드 인자 자리에서 즉석으로 클래스를 정의하고 객체까지 생성해 버리는 문법(Anonymous Class)**을 쓴 것입니다.

    #### 4. `KeyEvent e` ➔ "우리가 만든 `AttackEvent` 같은 영수증"
    *   키보드가 눌리는 순간, OS와 자바가 생성해서 던져주는 데이터 영수증입니다.
    *   이 안에는 *"어떤 키가 눌렸는가? (`e.getKeyCode()`)"*, *"Shift나 Ctrl이 같이 눌렸는가?"* 같은 하드웨어 정보가 가득 담겨 있습니다.

    4. 자바의 Graphics, Graphics2D

    #### 1. `Graphics` 클래스는 무엇인가?
    `Graphics` 객체는 신비로운 영혼이 아니라, **"이 거대한 픽셀 배열을 대신 칠해주는 화가(화가 로봇)"**입니다.

    이 로봇은 주머니에 딱 몇 가지 **'작업 상태'**만 들고 있습니다:
    *   현재 쥐고 있는 붓의 색상 (`Color`)
    *   현재 글꼴 (`Font`)
    *   그림을 그릴 대상 메모리 주소 (`screenPixels` 포인터)

    우리가 `g.setColor(Color.RED);`를 부르면 로봇이 빨간 붓을 집어 들고,
    `g.drawLine(0, 0, 100, 100);`을 부르면 로봇이 수학 공식(브레젠험 알고리즘)을 계산하여 **메모리 배열 `screenPixels`의 대각선 위치에 있는 숫자들을 `0xFFFF0000(빨강)`으로 1초에 수만 번씩 덮어쓰는 것**입니다.

    > **즉, 질문자님이 말씀하신 '벡터(일러스트레이터)' 명령을 받아서, '픽셀 뭉치(포토샵/비트맵)'로 실시간 번역해 주는 번역기(래스터라이저, Rasterizer)가 바로 `Graphics`의 본질입니다.**

    #### 2. `Graphics` 클래스(1995년 자바 1.0)의 한계

    #### 이유 ①: 하드웨어의 한계 (1995년의 PC 성능)
    *   **CPU 속도:** 당시 최신 컴퓨터는 펜티엄 100MHz~133MHz, 램은 8MB~16MB 수준이었습니다. (지금 스마트폰의 수만 분의 1 성능)
    *   **투명도(알파 블렌딩) 연산의 공포:**
        *   두 색을 투명하게 겹치려면 픽셀 하나당 곱셈 4번, 덧셈 3번의 수학 연산을 거쳐야 합니다:
            $$\text{최종색} = (\text{앞색} \times \alpha) + (\text{배경색} \times (1 - \alpha))$$
        *   화면의 수십만 개 픽셀마다 이 연산을 소프트웨어 CPU로 돌리면, **1995년 컴퓨터는 연기가 나며 1초에 1프레임도 못 뽑고 멈췄습니다.** 당시엔 2D 그래픽카드에 투명도를 처리해 주는 전용 칩셋(GPU 가속)도 없었습니다.
    *   **굵은 선과 회전의 공포:**
        *   1픽셀짜리 얇은 선은 정수(Integer) 덧셈 뺄셈만으로 초고속으로 그릴 수 있습니다.
        *   하지만 5픽셀짜리 '굵은 선'을 긋고 모서리를 둥글게 깎거나 선을 30도 회전시키려면, **삼각함수($\sin, \cos$)와 부동소수점(Float) 행렬 연산**이 들어가야 합니다. 당시 CPU의 부동소수점 처리 장치(FPU)는 끔찍하게 느렸습니다.

    #### 이유 ②: 소프트웨어 설계의 한계 ("최소공통분모의 저주")
    자바 1.0 시절 썬 마이크로시스템즈의 모토는 *"한 번 쓰면 어디서든 돌아간다(Write Once, Run Anywhere)"*였습니다.

    *   이를 위해 자바 개발진은 자바 자체 그래픽 엔진을 만들지 않고, **OS가 기본으로 제공하는 그래픽 도구에 숟가락만 얹는 방식(AWT Peer)**을 썼습니다:
        *   윈도우 95에서는 윈도우의 구식 GDI 엔진(`LineTo`) 호출
        *   유닉스에서는 X11 엔진 호출
        *   맥킨토시에서는 퀵드로우(QuickDraw) 엔진 호출
    *   **비극의 원인:** 자바는 윈도우, 유닉스, 맥 **셋 모두가 '공통으로 지원하는 가장 원시적인 기능'만 골라서 `Graphics`에 넣어야 했습니다.**
        *   유닉스 X11이 회전을 못 시키면? ➔ 자바도 회전 기능 제외!
        *   윈도우 GDI가 투명도를 지원 안 하면? ➔ 자바도 투명도 기능 제외!
    *   이것을 소프트웨어 공학에서 **'최소공통분모(Least Common Denominator)의 저주'**라고 부릅니다. 자바는 모든 OS의 눈치를 보느라 가장 바보 같은 그래픽 API가 될 수밖에 없었습니다.

    ### 3. 자바 1.2(1998년)의 반란: `Graphics2D`와 어도비(Adobe) 엔진의 영혼

    시간이 흘러 1998년, CPU 속도가 300~500MHz로 빨라지고 MMX(멀티미디어 가속 명령어)가 탑재되면서 자바 개발진은 결단을 내립니다:

    > *"OS 녀석들 눈치 안 본다! 우리가 직접 완벽한 2D 렌더링 파이프라인을 구축하겠다!"*

    그렇게 탄생한 것이 바로 **`Graphics2D` (Java 2D)**입니다. 썬 마이크로시스템즈는 심지어 포토샵과 일러스트레이터의 아버지인 **어도비(Adobe)와 폰트 전문 기업들의 기술을 대거 흡수**하여 자바 내부에 초정밀 벡터 래스터라이징 엔진을 심었습니다:

    1.  **아핀 변환 (Affine Transform, 3x3 행렬):**
        *   화면의 모든 점을 행렬 수학 곱셈으로 처리하여, 도형과 글자를 소수점 각도 단위로 **자유자재로 회전, 확대, 왜곡(Shear)**시킬 수 있게 되었습니다.
    2.  **안티앨리어싱 (Anti-Aliasing):**
        *   픽셀의 계단 현상을 없애기 위해, 경계면 픽셀에 중간 명암의 회색 픽셀들을 미세하게 흩뿌려 인간의 눈을 속이는 고급 래스터라이징이 가능해졌습니다.
    3.  **알파 합성 (AlphaComposite):**
        *   더 이상 OS의 눈치를 보지 않고, 자바 2D 엔진이 메모리 상에서 직접 두 픽셀의 투명도 블렌딩 공식을 CPU 하드웨어 가속을 활용해 초고속으로 계산해 내기 시작했습니다.

> #### [과제 요구사항]
>
> 1. **`ExplorationState.java`에 단축키 직접 입력 지원 추가:**
>    *   콘솔처럼 2단계(`isAwaitingDirection`)를 거치지 않고도, `handleInput()`에 `"W"`, `"S"`, `"A"`, `"D"`가 곧바로 들어왔을 때 즉시 `handleActionInput(context, input)`을 호출하도록 `switch`문에 4줄만 추가해 주세요! (그래야 스윙에서 W 누르자마자 걷습니다!)
>
> 2. **신규 패키지 `gui` 생성 및 렌더링 캔버스 작성:**
>    *   `src/gui/DungeonCanvas.java` (클래스: `JPanel` 상속)
>        *   생성자에서 `GameContext`를 받아서 보관합니다.
>        *   `paintComponent(Graphics g)`를 오버라이드하여:
>            *   1단계: 천장과 바닥 채우기 (`fillRect`)
>            *   2단계: 플레이어 시선 앞거리 1, 거리 2 타일의 벽 여부 검사 (`dungeonMap.isReachable`)
>            *   3단계: 거리에 따라 좌우 사다리꼴 벽과 정면 직사각형 벽을 컬러로 색칠하기 (`fillPolygon`, `fillRect`)
>            *   4단계: 하단(세로 450~600 구역)에 현재 좌표, 시선 방향, 파티원 체력을 글자(`drawString`)로 UI 표시!
>
> 3. **메인 윈도우 프레임 작성:**
>    *   `src/gui/DungeonWindow.java` (클래스: `JFrame` 상속)
>        *   창 크기 설정: `setSize(800, 600)`, `setResizable(false)`, 창 닫기 옵션 설정.
>        *   `DungeonCanvas`를 창에 부착(`add(canvas)`).
>        *   키보드 리스너(`KeyAdapter`)를 달아서 `W, S, A, D`가 눌릴 때마다 `context.processInput(...)`을 호출하고 `canvas.repaint()`를 실행!
>
> 4. **`GameApp.java` 실행:**
>    *   콘솔 `Scanner` 루프 대신, `SwingUtilities.invokeLater(() -> new DungeonWindow(game));` 단 한 줄로 윈도우 창을 띄우고 직접 키보드로 던전을 걸어 다녀 보세요!

    */

    public static void main(String[] args) {

        // 복습 과제: 자바 스윙의 주요 구성 요소(프레임, 패널, 리스너)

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

        SwingUtilities.invokeLater(() -> new DungeonWindow(game));

        /*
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
         */

    }

}
