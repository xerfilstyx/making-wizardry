import java.util.PriorityQueue;

public class GameApp {

    // 우선순위 큐, 정렬을 이용한 게임 턴(라운드)과 주도력 시스템 + 복습 과제

    /*

    1. RPG에서 많이 사용되는 행동 우선권(Initiative Score) 개념
    *   각 캐릭터는 고유의 **'민첩성/속도(Speed)'** 스탯을 가집니다.
    *   매 라운드가 시작될 때마다 **"자신의 속도 + 무작위 주사위 롤(1~20)"**을 굴려 이번 라운드의 **행동 우선권(Initiative Score)**을 결정합니다.
    *   도적이나 닌자처럼 발이 빠른 자는 적보다 먼저 암습을 찌르고, 무거운 갑옷을 입은 전사는 적의 공격을 맞은 뒤에 묵직하게 반격합니다.

    2. 우선순위 큐 (`PriorityQueue`)

    *   **일반 큐 (`Queue`, FIFO):** 먼저 줄을 선 놈이 먼저 나옵니다 (은행 창구).
    *   **우선순위 큐 (`PriorityQueue`):** 들어온 순서와 상관없이, **"우선순위(여기서는 주도력 수치)가 가장 높은 놈"이 항상 맨 앞에서 먼저 튀어나옵니다(`poll()`).**
    
    2-2. 우선순위 큐에 대한 추가 설명
    많은 분이 "우선순위 큐는 데이터를 넣을 때마다 내부에서 전체를 깔끔하게 정렬(Sort)하나 보다"라고 생각하지만, **그렇지 않습니다.**

    *   만약 1,000개의 데이터를 넣을 때마다 매번 1등부터 1,000등까지 완벽하게 줄을 세운다면 컴퓨터는 과열로 뻗어버릴 것입니다. (비효율적)
    *   `PriorityQueue`는 내부적으로 **'이진 힙(Binary Heap)'**이라는 트리 구조를 씁니다.
    *   이 구조의 유일한 관심사는 딱 하나입니다: **"누가 전체 1등(루트 노드)인가?"**
    *   2등과 3등, 4등의 서열은 대충 위계만 맞춰두고 완벽하게 정렬해 두지 않습니다(부분 정렬). 그러다가 1등이 쏙 빠져나가면(`poll()`), 그 밑에 있던 후보들끼리 가볍게 토너먼트를 치러 **새로운 1등을 즉시 맨 위로 끌어올립니다.**
    *   이 토너먼트 과정이 컴퓨터 과학에서 말하는 **$O(\log N)$의 마법**입니다. 데이터가 1,000개 있어도 단 10번 정도의 비교만으로 새로운 1등을 찾아냅니다.
    *   `ArrayList`의 비명: ArrayList로 리스트 큐를 구성할 수도 있지만, 중간에 새 캐릭터를 끼워 넣을 때마다 리스트 전체를 다시 처음부터 끝까지 정렬(`Collections.sort()`)해야 원하는 순서를 얻을 수 있으므로 시스템에 부하가 걸립니다.
    *   `PriorityQueue` 내부의 힙 트리는 메모리 배열 안에 '트리 가지' 형태로 얽혀있기 때문에, 단순 `for` 문으로 순회하면 정렬되지 않은 내부 날것의 상태가 보입니다.

    3. `Comparable` 인터페이스: JVM에게 **"누가 더 우선순위가 높은지 비교하는 기준"**으로, **`Comparable<T>`**
    예컨대 이번 라운드에서 행동할 캐릭터와 그의 주사위 점수를 묶은 **`TurnEntry` 레코드**를 정의하였다면, 

    public record TurnEntry(Character actor, int initiative) implements Comparable<TurnEntry> {
    
    @Override
    public int compareTo(TurnEntry other) {
        // [핵심] 내 점수와 상대 점수를 비교하여, 
        // 점수가 '높은' 놈이 우선순위 큐에서 먼저 나오도록 내림차순 정렬!
        return Integer.compare(other.initiative, this.initiative);
        }
    }

    3-2. Comparable과 ArrayList, PriorityQueue의 설명 추가

    1) ArrayList의 경우, `Collections.sort(list)`를 실행하면, 자바는 내부적으로 훌륭한 정렬 알고리즘(팀소트, Timsort)을 돌려서 **메모리상의 물리적 방 번호(Index)를 0번부터 N번까지 전부 뒤바꿉니다.**

    *   정렬 전: `[0번: 골렘(3), 1번: 도적(18), 2번: 고블린(10)]`
    *   정렬 후: `[0번: 도적(18), 1번: 고블린(10), 2번: 골렘(3)]`

    정렬이 끝난 후에는 `list.get(0)`은 무조건 1등, `list.get(1)`은 무조건 2등, `list.get(2)`는 무조건 3등이라는 것이 100% 보장됩니다. 
    하지만 이를 위해 내부적으로 모든 원소를 꼼꼼히 비교하고 자리를 바꾸느라 **$O(N \log N)$의 작업 비용**을 치러야 합니다.

    2) PriorityQueue의 경우:

    #### 1. 데이터를 넣을 때: `turnQueue.add(...)` (시프트 업: 신입의 승진 대회)

    도적(20), 고블린(13), 골렘(7)이 이미 있는 상태에서, 새로운 캐릭터 **기사(주도력 15)**가 큐에 들어온다고 상상해 보십시오.

    1.  **일단 꼴찌 자리에 앉힙니다:** 배열의 맨 끝(트리의 맨 밑바닥 가지)에 기사를 툭 던져 넣습니다.
    2.  **부모와 맞짱을 뜹니다 (Comparable 발동!):**
        *   기사는 사촌이나 삼촌과는 비교하지 않습니다. **오직 자신의 '직속 부모'하고만 `compareTo()`로 점수를 비교합니다.**
        *   *"부모님 점수가 몇 점이시죠? 7점(골렘)이시네요? 제 점수는 15점입니다!"*
    3.  **부모보다 점수가 높으면 자리를 바꿉니다 (승진):**
        *   기사가 위로 올라가고 골렘이 아래로 밀려납니다.
    4.  **그다음 윗선(할아버지)과 또 비교합니다:**
        *   *"할아버지(도적, 20점)와 비교하니 제가 지네요. 그럼 저는 여기가 제 자리입니다."*

    **핵심:** 전체를 정렬할 필요 없이, **자신의 직속 부모 라인하고만 몇 번 비교(`compareTo`)하면서 위로 쑥쑥 올라가면 끝**납니다! ($O(\log N)$)

    ---

    #### 2. 데이터를 꺼낼 때: `turnQueue.poll()` (시프트 다운: 왕위 계승식)

    이제 1등을 꺼낼 차례입니다.

    ```
        [ 0번: 도적(20) ]  <--- 왕좌 (무조건 맨 위!)
            /        \
    [기사(15)]    [고블린(13)]
        /
    [골렘(7)]
    ```

    1.  **1등을 내보냅니다:** 0번 칸에 앉아있던 **도적(20)**을 쏙 빼서 호출자에게 돌려줍니다.
    2.  **왕좌가 빕니다:** 왕좌가 비었으니 누군가 앉아야 합니다.
    3.  **엉뚱하게 맨 말단(골렘, 7점)을 일단 임시 왕좌(0번)에 앉힙니다:**
        *   *"골렘아, 잠깐 거기 앉아있어 봐."*
    4.  **자식들끼리 맞짱을 떠서 대장을 뽑습니다 (Comparable 발동!):**
        *   골렘 밑에 있는 두 후보자, **기사(15)**와 **고블린(13)**이 `compareTo()`로 싸웁니다. ➔ 기사(15)가 더 셉니다!
    5.  **임시 왕(골렘)과 가장 센 자식(기사)이 비교합니다:**
        *   골렘(7)은 기사(15)보다 자격이 안 되므로, **기사가 왕좌로 올라가고 골렘은 아래로 강등**됩니다.
    6.  **결과:**
        *   이제 새로운 왕좌(0번)에는 정확하게 그다음 1등인 **기사(15)**가 앉게 됩니다!

    ---

    ### 결론: 두 자료구조의 철학 차이

    *   **`ArrayList`의 정렬:** 
        *   모든 사람이 일렬로 완벽하게 키 순서대로 줄을 섭니다.
        *   `compareTo()`를 수없이 호출하여 0번부터 끝 번까지 모든 순위를 완벽하게 결정합니다.
    *   **`PriorityQueue`:** 
        *   일렬로 서지 않고 피라미드(트리) 조직도처럼 섭니다.
        *   `compareTo()`는 오직 **"내 직속 부모보다 내가 높은가?", "내 자식 둘 중 누가 더 잘났는가?"**를 가릴 때만 딱 몇 번 호출됩니다.
        *   덕분에 최소한의 비교만으로 **"언제나 왕좌(0번 칸)에는 세상에서 제일 센 놈이 앉아있는 상태"**를 기적처럼 유지하는 것입니다.
    
    3-3. 자바는 왜 `Comparable`과 `Comparator`를 둘 다 지원할까?

    한마디로 요약하면:
    *   **`Comparable`은 "선수 본인의 천성 (기본 규칙)"**이고,
    *   **`Comparator`는 "상황마다 바꿔 끼우는 외부 심판 (커스텀 룰북)"**입니다.

    두 개가 모두 필요한 결정적인 이유는 다음 **두 가지 한계** 때문입니다.

    #### 이유 ①: `Comparable`은 클래스당 딱 '단 1개의 정렬 기준'만 가질 수 있다!
    앞서 우리는 `TurnEntry`에 `Comparable`을 달아서 **"주도력이 높은 순"**으로 정렬했습니다.
    그런데 만약 기획자가 다가와서 이렇게 요구한다면 어떻게 할까요?
    > *"플레이어가 UI에서 파티원 목록을 볼 때는 **'이름 가나다순'**으로 정렬하고,  
    > 장비창에서는 **'체력이 높은 순'**으로 정렬하고,  
    > 전투 턴을 돌릴 때는 **'주도력 순'**으로 정렬해 주세요!"*

    `Comparable`로는 불가능합니다. 클래스는 인터페이스의 메서드(`compareTo`)를 오직 하나만 구현할 수 있기 때문입니다.

    이때 **`Comparator`**가 구원투수로 등장합니다:
    ```java
    // 1. 이름 가나다순 심판
    Comparator<Character> byName = (c1, c2) -> c1.getName().compareTo(c2.getName());

    // 2. 남은 체력순 심판
    Comparator<Character> byHp = (c1, c2) -> Integer.compare(c2.getCurrentHp(), c1.getCurrentHp());

    // 3. 상황에 맞게 심판만 갈아 끼워서 정렬!
    members.sort(byName); // 파티창: 이름순
    members.sort(byHp);   // 위험도창: 체력순
    ```

    #### 이유 ②: 내가 남이 만든 클래스(라이브러리)의 소스코드를 고칠 수 없다!
    자바 기본 클래스인 `String`이나 `Integer`, 혹은 외부 그래픽 라이브러리의 `Texture` 클래스는 이미 컴파일되어 있어서 우리가 코드 안에 들어가 `implements Comparable`을 억지로 쑤셔 넣을 수 없습니다. 
    이때 외부에서 `Comparator`를 만들어서 전달하면 어떤 클래스든 내 입맛대로 줄을 세울 수 있습니다.

    최신 자바에서는 이 복잡한 다단계 정렬(아이템의 다중 정렬 기준에 대한 질문이었음)을 `Comparator`의 체이닝 기능으로 아주 우아하게 단 몇 줄로 작성합니다:
    ```java
    // 실무에서 쓰는 궁극의 아이템 정렬 심판
    Comparator<Item> inventorySortRule = Comparator
        .comparing(Item::getCategory)                       // 1. 종류별로 먼저 모으고
        .thenComparing(Item::getGoldValue).reversed()       // 2. 같은 종류면 비싼 순으로
        .thenComparing(Item::getName);                      // 3. 가격도 같으면 가나다순
    ```

    기타 정렬이 문제될 수 있는 경우의 논의
    *   **몬스터 AI의 타겟 선정 (Smart Targeting):**
    *   *비열한 도적 AI:* 플레이어 파티를 **'현재 체력(HP)이 가장 낮은 순'**으로 정렬하여 빈사 상태인 아군을 먼저 점사(막타)합니다.
    *   *어그로(Threat) 기반 보스 AI:* 보스를 가장 많이 때린 **'위협도(Aggro) 수치가 높은 순'**으로 정렬하여 탱커를 먼저 공격합니다.
    *   *원거리 궁수 AI:* 나에게서 **'거리(Distance)가 가장 가까운 순'**으로 정렬합니다.
    *   **퀘스트 목록창:**
    *   완료 가능한 퀘스트 ➔ 진행 중인 메인 퀘스트 ➔ 서브 퀘스트 ➔ 최근 수락한 시간(Timestamp) 순.
    *   **3D 그래픽 렌더링 엔진 (위저드리 8의 3D 뷰 구현 시 필수!):**
    *   **투명한 물체(유리창, 마법 이펙트, 독 안개):** 카메라(플레이어 눈)로부터 **'가장 먼 것부터 가까운 순서'**로 정렬해서 그려야 뒤쪽 물체가 투명하게 비쳐 보입니다 (알파 블렌딩 정렬).

    4. 전투 턴(라운드)의 흐름

    1.  **준비 단계 (Roll Phase):**
    *   살아있는 모든 아군과 적군의 속도(`speed`)에 주사위(1~10 무작위)를 더해 `TurnEntry`를 생성하고, 전부 `PriorityQueue`에 밀어 넣습니다 (`queue.offer(...)`).
    2.  **실행 단계 (Action Phase):**
    *   큐가 빌 때까지 1등부터 차례대로 꺼냅니다 (`queue.poll()`).
    *   꺼낸 녀석이 행동하려는데 **"방금 앞선 놈한테 맞아서 이미 죽어있다면?"** ➔ 행동을 취소하고 다음 놈으로 넘어갑니다!
    *   살아있다면 목표를 찾아 공격을 수행합니다.
    3.  **정리 단계 (Cleanup Phase):**
    *   큐가 완전히 비면 라운드가 종료되고, 파티 전멸 여부를 확인한 뒤 다음 라운드로 넘어갑니다.

    > #### [과제 요구사항]
> 
> 1. **`Character.java` 확장:**
>    *   캐릭터에 속도 스탯인 `private int speed;` 필드를 추가하세요. (생성자에서도 전달받도록 수정)
>    *   게터 `public int getSpeed()` 추가.
> 
> 2. **`TurnEntry.java` (Record) 작성:**
>    *   컴포넌트: `Character actor`, `int initiative`.
>    *   `Comparable<TurnEntry>`를 구현하여, `initiative`가 높은 순서대로 정렬되도록 `compareTo` 메서드를 오버라이드하세요.
> 
> 3. **`GameApp.java` 전투 라운드 시뮬레이션:**
>    *   세 캐릭터를 생성합니다 (속도 차이를 확연하게 줍니다):
>        *   민첩한 도적(`Rogue`): 속도 18, 체력 100, 공격력 15
>        *   보통의 고블린(`Goblin`): 속도 10, 체력 120, 공격력 10
>        *   느려터진 골렘(`Golem`): 속도 3, 체력 200, 공격력 30
>    *   `PriorityQueue<TurnEntry> turnQueue = new PriorityQueue<>();`를 생성합니다.
>    *   각 캐릭터마다 `int initiative = c.getSpeed() + (int)(Math.random() * 6 + 1);` (속도 + 1~6 주사위)를 계산하여 큐에 넣습니다.
>    *   `while (!turnQueue.isEmpty())` 루프를 돌며 `poll()`로 가장 빠른 순서대로 꺼내어:
>        *   **"누가 주사위 몇 점으로 몇 번째 순서로 행동하는지"** 콘솔에 출력해 보세요.
>    *   라운드를 2~3회 반복 실행해 보며, 주사위 운에 따라 턴 순서가 매번 역동적으로 뒤바뀌는지 확인하세요.

    */

    public static void main(String[] args) {

        // 복습 과제. 전투 라운드 시뮬레이션

        // 새로운 캐릭터 생성
        Character rogue = new Character("민첩한 도적", 100, 15, 100, 18);
        Character knight = new Character("육중한 기사", 180, 20, 100, 5);
        Character priest = new Character("느긋한 사제", 70, 5, 100, 12);

        Character goblin = new Character("보통의 고블린", 120, 10, 100, 10);
        Character golem = new Character("느려터진 골렘", 200, 30, 100, 3);

        // 캐릭터 집합 생성(기존 Party 클래스 재활용, Party 클래스에 List<Character> 필드를 반환하는 개터 추가 및 활용)
        Party tempGroup = new Party();
        tempGroup.addMember(rogue);
        tempGroup.addMember(knight);
        tempGroup.addMember(priest);
        tempGroup.addMember(goblin);
        tempGroup.addMember(golem);

        // 턴 엔트리를 담는 우선순위 큐 생성
        PriorityQueue<TurnEntry> turnQueue = new PriorityQueue<>();

        // 캐릭별 주도력을 계산하여 큐에 턴 엔트리 추가
        for (Character c : tempGroup.getMembers()) {
            int initiative = c.getSpeed() + (int)(Math.random() * 6 + 1);
            turnQueue.add(new TurnEntry(c, initiative));
        }

        // 우선순위 큐가 빌 때까지 루프를 돌며 poll()을 통해 주도력이 빠른 순서대로 꺼내고 콘솔에 출력
        int turn = 1;
        while (!turnQueue.isEmpty()) {
            TurnEntry who = turnQueue.poll();
            String actor = who.actor().getName();
            int calcInitiative = who.initiative();
            System.out.println("[" + actor + "] 이/가 주도력 " + calcInitiative + "으로 " + turn + " 번째 순서로 행동합니다.");
            turn++;
        }

        System.out.println("모든 인물들의 행동이 완료되었습니다.");

    }

    // 헬퍼 메서드

}
