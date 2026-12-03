public class GameApp {

    // 컬렉션과 파티 대열 + 복습 과제

    /*

    1. arr[]을 쓰지 않고 컬렉션(Collection)을 쓰는 이유: 일반 배열을 쓴다면
    *   동료가 죽거나 파티를 탈퇴했을 때 빈자리(`null`)를 메우기 위해 배열을 일일이 한 칸씩 앞으로 당겨야 합니다.
    *   가방에 아이템이 꽉 찼는지, 특정 아이템이 들어있는지 확인하려면 매번 `for` 문을 돌려야 합니다.

    2. 컬렉션 프레임워크(Collection Framework)

    | 자료구조 | 핵심 특징 | 위저드리 8에서의 실전 활용처 |
    | :--- | :--- | :--- |
    | **`List`** (대표: `ArrayList`) | **순서가 있고, 중복을 허용**함 | **6인 파티 대열(전열/후열)**, 인벤토리 아이템 목록 |
    | **`Set`** (대표: `HashSet`) | **순서가 없고, 중복을 절대 불허**함 | 캐릭터의 **상태이상 목록** (독, 마비, 실명 중복 방지) |
    | **`Map`** (대표: `HashMap`) | **키(Key)-값(Value)** 쌍으로 초고속 검색 | **아이템 도감 / 몬스터 데이터베이스** (ID로 즉시 조회) |

    3. `ArrayList`와 `LinkedList` 비교

    *"삽입/삭제가 빈번하면 `LinkedList`가 빠르고, 조회가 빈번하면 `ArrayList`가 빠르다"*고 가르칩니다. 하지만 **실제 상용 게임 개발에서는 `LinkedList`를 거의 쓰지 않습니다.** 무조건 **`ArrayList`**를 씁니다.

    *   **하드웨어 캐시 지역성(CPU Cache Locality):**
        *   `ArrayList`는 내부적으로 실제 메모리에 데이터들이 **따닥따닥 붙어서 연속으로 배치**됩니다.
        *   CPU는 첫 번째 캐릭터를 읽을 때 뒤에 있는 파티원들까지 CPU 초고속 캐시 메모리로 한꺼번에 퍼 올립니다.
        *   반면 `LinkedList`는 힙 메모리 여기저기에 흩어진 객체들의 주소(포인터)를 하나씩 찾아다녀야 하므로, CPU 캐시 미스(Cache Miss)가 발생하여 실제 하드웨어 레벨에서 훨씬 느립니다.
    *   따라서 6인 파티나 몬스터 그룹, 턴 큐를 구성할 때는 언제나 **`ArrayList`가 기본이자 최고의 선택**입니다.
    
    4. '대열(Formation)'과 파티 시스템

    *근접 공격을 하는 몬스터는 파티를 공격할 때, **"전열에 살아있는 파티원 중 맨 앞의 캐릭터"**를 우선 타겟팅해야 합니다. 전열이 모두 쓰러져야 비로소 후열의 메이지나 사제가 두들겨 맞기 시작합니다! 이를 `List<Character>`를 품은 **`Party` 클래스**로 캡슐화를 통해 구현해봅시다.

    > #### [과제 요구사항]
> 
> 1. **`Party.java` 클래스 작성:**
>    *   **필드:**
>        *   `private List<Character> members = new ArrayList<>();`
>        *   `private static final int MAX_SIZE = 6;` (최대 파티원 6명 제한)
>    *   **메서드 구현:**
>        *   `public boolean addMember(Character character)`:
>            *   파티 정원이 꽉 찼다면 가입 실패(`false`) 반환.
>            *   자리가 있다면 리스트에 추가(`members.add(character)`) 후 성공(`true`) 반환.
>        *   `public boolean isAllWipedOut()`:
>            *   파티원 전원이 사망(`!isAlive()`)했는지 검사하여, 전멸했다면 `true`, 한 명이라도 살아있다면 `false` 반환.
>        *   `public Character getFrontTarget()`:
>            *   리스트를 0번 인덱스부터 순회하며, **"가장 먼저 발견되는 생존해 있는(isAlive) 캐릭터"**를 찾아 반환.
>            *   만약 전멸했다면 `null` 반환.
>        *   `public void printPartyStatus()`:
>            *   현재 파티원들의 이름, 현재 HP/최대 HP, 생존 여부를 예쁘게 콘솔에 나열 출력.
> 
> 2. **`GameApp.java` 전투 시뮬레이션 검증:**
>    *   파티 객체를 생성하고 2명의 파티원을 배치합니다:
>        *   전열 (Index 0): 전사(체력 40)
>        *   후열 (Index 1): 마법사(체력 20)
>    *   강력한 공격력을 가진 보스 고블린을 생성합니다.
>    *   `while (!party.isAllWipedOut())` 루프를 돌며 고블린이 파티를 공격합니다:
>        *   고블린은 항상 `party.getFrontTarget()`을 찾아 공격합니다.
>        *   공격 결과 영수증(`AttackResult`)을 받아 출력합니다.
>    *   **검증 핵심:** 
>        *   전사가 살아있는 동안에는 마법사가 공격받지 않아야 합니다.
>        *   전사가 사망하는 순간, `getFrontTarget()`이 자동으로 다음 생존자인 마법사를 가리키는지 확인하세요.
>        *   마법사까지 쓰러지면 루프가 종료되며 "파티가 전멸했습니다" 메시지가 뜨는지 확인하세요.

    */

    public static void main(String[] args) {

        Character fighter = new Character("파이터", 400, 15, 100);
        Character mage = new Character("메이지", 200, 20, 100);
        Character goblinBoss = new Character("고블린 보스", 5000, 100, 1000);

        // 복습 과제

        // 1. 파티 객체를 생성하고 파티원 둘을 배치
        Party firstP = new Party();
        firstP.addMember(fighter);
        firstP.addMember(mage);

        // 2. 파티가 전멸할 때까지 while문으로 고블린이 파티를 공격
        while (!firstP.isAllWipedOut()) {
            // 3. 고블린은 항상 "가장 먼저 발견되는 생존 캐릭터"를 찾아서 공격, getFrontTarget() 메서드 활용
            // 공격 결과는 AttackResult DTO를 받아서 이를 활용해 출력
            Character target = firstP.getFrontTarget();
            if (target != null) {
                AttackResult result = goblinBoss.attack(target);
                System.out.println("공격자 " + result.attackerName() + "의 공격이 " + result.targetName() + "에게 가해집니다! " + result.damage() + "의 피해!");
                firstP.printPartyStatus();
            }
        }

        // 4. 파티원이 모두 사망(전멸)하면 루프가 종료되고 "파티가 전멸했습니다" 메시지를 출력
        if (firstP.isAllWipedOut()) {
            System.out.println("파티가 전멸했습니다...");
        }

    }

    // 헬퍼 메서드

}
