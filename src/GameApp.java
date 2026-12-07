import character.Character;
import character.*;
import event.ConsoleLogListener;
import event.EventBus;
import state.*;

import java.util.Scanner;

public class GameApp {

    // 팩토리 패턴과 인카운터 서비스 + 복습 과제

    /*

    1. 팩토리 패턴의 개념과 필요성
    실제 **위저드리 8**은 어떤가요?
    *   어떤 방에서는 **날렵한 박쥐 3마리**가 덤벼들고,
    *   어떤 모퉁이를 돌면 **단단한 해골 병사 2마리와 사령술사 1마리**가 길을 막아서며,
    *   던전 깊은 층으로 내려갈수록 몬스터들의 종류, 무기, 머릿수가 주사위 롤에 의해 무작위로 조합되어 등장합니다.

    이 방대한 몬스터 생성 로직을 `ExplorationState` 안에 일일이 하드코딩하면 코드가 순식간에 난장판 -> **팩토리 패턴(Factory Pattern)**으로 몬스터 생성

    *   **팩토리가 없을 때 (현재의 나쁜 방식):**
        *   소비자(`ExplorationState`)가 자동차를 타려고 거실에서 직접 엔진 깎고, 바퀴 끼우고, 시트 붙이고 있습니다 (`new Character`, `new Weapon`, `equipWeapon`...).
    *   **팩토리가 있을 때 (객체지향적 해결책):**
        *   소비자는 공장에 주문만 넣습니다:
        *   *"공장장님(`MonsterFactory`), 1층 던전에 어울리는 몬스터 무리(`Party`) 하나만 뽑아주세요!"*
        *   공장은 내부적으로 확률표를 굴려 고블린이든 해골이든 완벽하게 장비까지 착용시킨 완성품 몬스터 파티를 납품합니다.

    2. 몬스터 팩토리의 구조

    [1. MonsterType (설계도 Blueprint / Enum)]
       - 고블린 정찰병 (도적, 속도 빠름, 단검 장착)
       - 고블린 투사   (전사, 체력 높음, 도끼 장착)
       - 스켈레톤 병사 (전사, 대지 속성 방어구 장착)
       - 화염 임프     (마법사, 화염 지팡이 장착)

    [2. MonsterFactory (전문 조립 공장)]
       - MonsterType을 넘겨받아 체력, 힘, 속도 계수를 적용하고
       - 전용 무기와 갑옷까지 장착시킨 완성된 Character 객체를 찍어냄

    [3. EncounterService (조우 테이블 / 기획자)]
       - "현재 던전 1층이다!"
       - 주사위를 굴려 1~3마리의 몬스터를 무작위로 선택하여
       - Party 객체에 담아서 탐험 상태(ExplorationState)에 납품!

    ① 몬스터 설계도: `src/character/MonsterType.java`
        각 몬스터의 기본 베이스 스탯과 전용 장비 정보를 품은 Enum입니다.
    ② 몬스터 조립 공장: `src/character/MonsterFactory.java`
        설계도(`MonsterType`)를 보고 완성된 몬스터 객체를 조립해 냅니다.
    ③ 조우 생성 서비스: `src/combat/EncounterService.java`
        탐험 모드가 호출할 창구입니다. 주사위를 굴려 랜덤한 파티를 꾸립니다.

    ```java
    package character;

    public class MonsterFactory {

        public static Character create(MonsterType type) {
            // 1. 기본 캐릭터 객체 생성 (직업 배율 적용)
            Character monster = new Character(
                    type.getName(), type.getHp(), type.getStr(),
                    type.getStamina(), type.getSpeed(), type.getProfession()
            );

            // 2. 전용 장비 자동 장착 (조립 공정)
            if (type.getDefaultWeapon() != null) {
                monster.equipWeapon(type.getDefaultWeapon());
            }
            if (type.getDefaultArmor() != null) {
                monster.equipArmor(type.getDefaultArmor());
            }

            return monster;
        }
    }

    public class EncounterService {

    public static Party generateEncounter(int floor) {
        Party monsterParty = new Party();
        MonsterType[] pool = MonsterType.values(); // 전체 몬스터 설계도 풀

        // 던전 층수에 따라 1 ~ 3마리 무작위 스폰
        int spawnCount = (int)(Math.random() * 3 + 1);

        for (int i = 0; i < spawnCount; i++) {
            // 풀에서 랜덤하게 몬스터 타입 하나 선택
            int randomIndex = (int)(Math.random() * pool.length);
            MonsterType chosenType = pool[randomIndex];

            // 공장에 주문하여 캐릭터 생성 후 파티에 추가!
            Character monster = MonsterFactory.create(chosenType);
            monsterParty.addMember(monster);
        }

        return monsterParty;
    }

    ```

    3. `EncounterService`는 '이벤트'인가, '서비스'인가?
    결론부터 말씀드리면, **`EncounterService`는 이벤트가 아니라 순수한 '도메인 서비스(Domain Service)'**입니다.

    *   **이벤트(Event)의 본질:** **"이미 일어난 과거의 사건(명사/영수증)"**입니다.
        *   예: `AttackEvent` (맞았다!), `ItemUsedEvent` (마셨다!), `EncounterTriggeredEvent` (마주쳤다!)
        *   이벤트는 자기 스스로 계산하거나 무언가를 능동적으로 만들어내지 않습니다. 그저 데이터만 들고 전파를 탑니다.
    *   **서비스(Service)의 본질:** **"무언가 복잡한 계산과 조립을 수행하는 일꾼(동사)"**입니다.
        *   `EncounterService`는 주사위를 굴리고, 층수와 확률표를 대조하고, 팩토리에 주문을 넣어 몬스터 파티라는 완성품을 찍어내는 **'능동적인 계산 인부'**입니다.

    따라서 `EncounterService`는 이벤트가 아니라, **"조우 파티를 조립해 주는 서비스"**로 정의하는 것이 정확합니다.

    4. EventBus와의 조합

    ```
    [1. 탐험 상태 (ExplorationState)]
       │ 플레이어가 "MOVE"를 누름!
       ▼
    [2. 인카운터 서비스 (EncounterService)]
       │ 주사위를 굴려 몬스터 파티를 조립함!
       │ Party monsterParty = MonsterFactory를 통해 생성;
       ▼
    [3. 이벤트 방송 (EventBus.publish)] 📢
       │ "새로운 몬스터 무리와 조우했습니다!" (EncounterEvent 방송 송출)
       │
       ├──▶ [AudioListener] : "끼에엑!" 몬스터 포효 효과음 + 긴박한 전투 BGM 전환!
       ├──▶ [3DViewListener]: 화면 플래시 암전 연출 후 3D 전투 맵 카메라로 전환!
       └──▶ [LogListener]   : 콘솔 창에 "[조우] 몬스터 무리가 나타났습니다!" 출력
       ▼
    [4. 상태 전환 (GameContext)]
       │ context.changeState(new CombatState(monsterParty));
    ```

> #### [과제 요구사항]
>
> 1. **신규 클래스 작성:**
>    *   `src/character/MonsterType.java` (Enum): 위의 4가지 몬스터 타입(고블린 정찰병, 고블린 전사, 스켈레톤 병사, 화염 임프)을 정의하세요.
>    *   `src/character/MonsterFactory.java`: `MonsterType`을 받아 무기/방어구까지 장착시켜 반환하는 정적 팩토리 메서드 `create()`를 구현하세요.
>    *   `src/combat/EncounterService.java`: 1~3마리의 랜덤 몬스터로 구성된 `Party`를 조립해 반환하는 `generateEncounter(int floor)`를 구현하세요.
>
> 2. **`ExplorationState.java` 리팩토링:**
>    *   `case "MOVE" -> { ... }` 내부의 하드코딩된 고블린 생성 코드를 싹 걷어내고:
>        `Party monsterParty = EncounterService.generateEncounter(1);` 단 한 줄로 교체하세요!
>
> 3. **`GameApp.java` 검증 시뮬레이션:**
>    *   게임을 실행하여 콘솔에서 `MOVE` ➔ `FIGHT` ➔ 승리 후 다시 `MOVE`를 반복해 보세요.
>    *   **검증 핵심:** 매번 조우할 때마다 몬스터의 종류(스켈레톤, 임프, 고블린 등)와 머릿수(1~3마리)가 무작위로 다르게 생성되어 전투에 돌입하는지 확인하세요!

    */

    public static void main(String[] args) {

        // 복습 과제: 팩토리 패턴과 인카운터 서비스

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
