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
