import character.Character;
import character.*;
import combat.*;
import event.*;
import exception.*;
import gui.DungeonWindow;
import item.*;
import state.*;

import javax.swing.*;
import java.util.*;

public class GameApp {

    // 레벨업 시스템 구축 + 복습 과제

    /*

    1. 역할 분리: Character vs ProgressionService (통제와 적용의 분리)
    질문자님께서 표현하신 *"능력치 증가량을 통제, 적용하는 로직"*을 깔끔하게 나누면 CombatEngine과 완벽한 대칭을 이룹니다:
        - Character (적용 주체): 자신의 level과 exp 상태만 들고 있다가, 외부에서 확정된 증가치를 넘겨주면(applyLevelUp(hpGain, mpGain, ...)) 묵묵히 자기 스탯에 더합니다.
        - ProgressionService (통제 두뇌): 경험치 요구량 공식(100 * level), 종족×직업별 스탯 증가량 계산, 레벨별 신규 마법 자동 습득, 그리고 LevelUpEvent 발행을 전담합니다!

    2. 다중 레벨업(Multi-Level Up)의 함정: if가 아니라 while!
    보스 몬스터를 잡아 경험치 350을 한 번에 얻었을 때를 생각해 보십시오 (1->2 필요 100, 2->3 필요 200):
    if (exp >= nextExp)로 짜면 Lv.2만 되고 경험치가 250/200으로 넘친 채 멈추는 버그가 납니다.
    반드시 while (character.getExp() >= requiredExp) 루프를 돌아야 한 번에 2레벨, 3레벨씩 연속 레벨업이 정상 처리됩니다!

    3. 작은 숫자의 함정: (int) 버림 vs Math.round()
    레벨업당 기본 상승치가 작을 때(예: 기본 힘 +3, 기본 속도 +2), 기존처럼 (int) 강제 형변환(소수점 무조건 버림)을 쓰면 치명적인 손실이 발생합니다:
    드워프 전사(1.2 * 1.2 = 1.44): 2 * 1.44 = 2.88 ➔ (int)로 버리면 고작 **2**가 되어 버립니다!
    따라서 성장량 계산 시에는 **(int) Math.max(1, Math.round(기본증가치 * 종족배율 * 직업배율))**처럼 **반올림(Math.round)과 최소 +1 보장(Math.max(1, ...))**을 쓰는 것이 정석입니다.

    4. 레벨업 시 현재 체력/마나/기력 처리 규칙
    레벨업을 해서 최대 체력이 +15 올랐는데 현재 체력은 그대로 50/100 -> 50/115면 플레이어 입장에서 김이 빠집니다.
    전통적인 RPG 방식 2가지:
        - 위저드리 스타일: 증가한 최대치만큼 현재 수치도 함께 올려주거나(currentHp += hpGain),
        - 현대 RPG 스타일: 레벨업의 보상으로 HP/MP/스태미너를 새로운 최대치까지 완전 회복시켜 줍니다! (이번엔 구현도 깔끔하고 쾌감이 좋은 상승분 반영 후 전체 회복 또는 증가분만큼 즉시 가산 중 편한 쪽을 택하면 됩니다!)

    [추가] Encounter 객체의 필요성

    *"몬스터의 expReward를 Character에 넣자니 마땅한 자리가 없고, 그렇다고 기존 exp 필드에 넣자니 찝찝한데... 어떻게 푸는 게 좋을까요?"*라는 의문은,
    현재 우리 프로젝트가 아군(영웅)과 적군(몬스터)을 모두 하나의 Character 클래스로 통합해서 쓰기 때문에 필연적으로 마주치게 되는 아주 전형적인 아키텍처 딜레마

    방법 1: Encounter 레코드로 묶어서 전달하기 (가장 깔끔한 비파괴적 해법 - 추천!)
    EncounterService가 몬스터 파티만 달랑 리턴하지 말고, 조우 정보 전체를 담은 Encounter 레코드를 만들어 CombatState에게 넘기는 방식으로,
    Character 클래스에 몬스터 전용 필드(expReward)를 억지로 구겨 넣지 않아도 되므로 Character가 100% 깨끗하게 유지되며, 나중에 totalGoldReward나 전리품 목록도 여기에 얹을 수 있다는 확장의 장점이 있음

    방법 2: Character에 expReward 필드를 그냥 두기
    Character에 private int expReward = 0; 필드와 setExpReward()를 두고, MonsterFactory.create()에서 monster.setExpReward(type.getExpReward());로 꽂아주는 방식.
    코드는 간결하나, 아군 영웅 객체 안에도 안 쓰는 expReward = 0 필드가 남는다는 문제가 있음

    방법 3: Monster extends Character 상속 분리
    영웅(Hero)과 몬스터(Monster)는 전투 스탯과 장비는 공유하지만(Character 또는 Combatant),
        Hero만 가지는 것: level, exp, inventory
        Monster만 가지는 것: expReward, dropTable, aiPattern
    이처럼 별도로 나눌 기준이 발생하므로, 규모가 커지면 Character 아래에 Hero와 Monster를 상속으로 나누는 것도 정석적인 리팩토링 방향

    여기서는 방법 1에 따라 Encounter 레코드를 새로 생성하고, EncounterService.generateEncounter()가 기존 enemyParty에서 인카운터 자체를 생성하도록 변경하는 작업을 추가적으로 해 봅시다.


    [과제 요구사항]

    1. Character.java에 성장 상태 및 적용 메서드 추가:
        - 필드 추가: private int level = 1;, private int exp = 0;
        - 메서드 추가:
        public void addExp(int amount): this.exp += amount;
        public void consumeExpForLevelUp(int requiredExp): this.exp -= requiredExp; this.level++;
        public void applyLevelUp(int hpGain, int mpGain, int stamGain, int strGain, int intGain, int spdGain):
            - 각 maxHp, maxMp, maxStamina, strength, intelligence, speed에 증가량을 더합니다.
            - 현재 currentHp, currentMp, currentStamina도 각각 증가량만큼 더해줍니다(또는 유효 최대치로 풀 회복!).
        - 게터 추가: getLevel(), getExp().

    2. event/LevelUpEvent.java & ConsoleLogListener.java 확장:
        - LevelUpEvent (Record, implements GameEvent): String characterName, int newLevel, int hpGain, int mpGain, int strGain, int intGain, int spdGain, Spell unlockedSpell (없으면 null).
        - ConsoleLogListener: if (event instanceof LevelUpEvent lvl)을 추가해 "🎉 [레벨 업!] 아더왕이(가) Lv.2가 되었습니다! (HP+16, 힘+4...)" 및 마법 해금 알림 출력!

    3. src/combat/ProgressionService.java (신규 성장 통제 엔진):
        - public static int getRequiredExp(int currentLevel): 예) 100 * currentLevel (Lv.1->2는 100, Lv.2->3은 200)
        - public static void awardExp(Character target, int gainedExp):
            사망한 캐릭터(!target.isAlive())에게는 경험치를 주지 않고 종료(정통 위저드리 룰!).
            target.addExp(gainedExp);
            while (target.getExp() >= getRequiredExp(target.getLevel())) 루프 실행:
                consumeExpForLevelUp(reqExp)
                기본 성장치(hp=12, mp=10, stam=8, str=3, intel=3, spd=2)에 target.getRace()와 target.getProfession() 배율을 곱해 Math.round + Math.max(1, ...)로 증가량 산출!
                target.applyLevelUp(...) 호출!
                (보너스 기믹!) 레벨업 시 직업별 마법 자동 습득 체크:
                    MAGE가 Lv.2 달성 시 ICE_LANCE, Lv.3 달성 시 FIREBALL 자동 learnSpell!
                    PRIEST가 Lv.2 달성 시 HEAL_WOUNDS, Lv.3 달성 시 BUFF_WARCRY 자동 learnSpell!
                EventBus.publish(new LevelUpEvent(...)) 발행!

   4. MonsterType.java & CombatState.java 연동:
        - MonsterType: 각 몬스터에 int expReward 필드 추가 (예: 고블린 정찰병 35, 고블린 전사 55, 스켈레톤 75, 화염 임프 60).
        - CombatState: 적 전멸(monsterParty.isAllWipedOut()) 승리 판정 시, monsterParty의 모든 몬스터의 expReward를 합산해 아군 생존 파티원들에게 ProgressionService.awardExp(p, totalExp) 지급! (단독으로 몰아주거나 파티원 수로 N분의 1 분배 중 선택!)

    5. 검증 테스트 (LevelUpTest.java 임시 main):
        - 드워프 전사(Lv.1)와 엘프 마법사(Lv.1)를 생성합니다.
        - 둘에게 한 번에 **350 EXP**를 지급(ProgressionService.awardExp)하여:
        while 루프 덕분에 Lv.1 -> Lv.2 -> Lv.3 2단 연속 레벨업이 정상 작동하는지,
        드워프 전사는 체력/힘 위주로, 엘프 마법사는 마나/지능 위주로 성장 수치가 갈리는지,
        엘프 마법사가 Lv.2, Lv.3이 되면서 자동으로 ICE_LANCE와 FIREBALL을 마법책에 습득하는지 확인해 보세요!

    */

    public static void main(String[] args) {

        // 복습 과제: 레벨업 시스템 구축

        EventBus.register(new ConsoleLogListener());

        System.out.println("==========================================================");
        System.out.println("     ★ 경험치 곡선 & 다중 레벨업 & 조우 보상 통합 검증 ★     ");
        System.out.println("==========================================================\n");

        // ------------------------------------------------------------------
        // [케이스 1] 350 EXP 일괄 획득 -> Lv.1 -> Lv.2 -> Lv.3 다중 레벨업 검증
        // ------------------------------------------------------------------
        System.out.println("▶ [케이스 1] 350 EXP 지급 시 요구 경험치(100, 200) 차감 및 종족/직업별 성장 격차");
        Character dwarfFighter = new Character("무라딘(드워프 전사)", Race.DWARF, Profession.FIGHTER, 100, 100, 80, 15, 20, 10);
        Character elfMage = new Character("실바나(엘프 마법사)", Race.ELF, Profession.MAGE, 100, 100, 80, 15, 20, 10);

        System.out.println("[성장 전 Lv.1]");
        printStats(dwarfFighter);
        printStats(elfMage);

        System.out.println("\n--- 350 EXP 지급! (기대 결과: Lv.3 달성, 잔여 EXP 50/300) ---");
        ProgressionService.awardExp(dwarfFighter, 350);
        ProgressionService.awardExp(elfMage, 350);

        System.out.println("\n[성장 후]");
        printStats(dwarfFighter);
        printStats(elfMage);
        System.out.println();


        // ------------------------------------------------------------------
        // [케이스 2] Lv.4 달성 & 마법 자동 해금 검증
        // ------------------------------------------------------------------
        System.out.println("▶ [케이스 2] 추가 300 EXP 지급 -> Lv.4 달성 및 FIREBALL 해금 확인");
        // 현재 Lv.3, 잔여 EXP 50 -> +300 = 350 >= 300 -> Lv.4, 잔여 EXP 50!
        ProgressionService.awardExp(elfMage, 300);
        System.out.println("엘프 마법사 마법책: " + elfMage.getSpellbook());
        System.out.println("ICE_LANCE 습득: " + elfMage.knowSpell(Spell.ICE_LANCE)
                + ", FIREBALL 습득: " + elfMage.knowSpell(Spell.FIREBALL));

        Character dwarfPriest = new Character("티란데(드워프 사제)", Race.DWARF, Profession.PRIEST, 100, 100, 80, 15, 20, 10);
        ProgressionService.awardExp(dwarfPriest, 100); // Lv.2 달성 -> HEAL_WOUNDS 자동 해금!
        System.out.println("드워프 사제 마법책: " + dwarfPriest.getSpellbook());
        System.out.println();


        // ------------------------------------------------------------------
        // [케이스 3] 장비(+MAX_HP 30) 착용 중 레벨업 시 유효 최대 체력 회복 확인
        // ------------------------------------------------------------------
        System.out.println("▶ [케이스 3] +HP 갑옷 착용 중 레벨업 시 체력이 깎이지 않고 유효 최대치로 채워지는지 확인");
        EquipmentItem lifeArmor = new Armor("생명의 판금 갑주", ArmorMaterial.PLATE, ArmorType.CHEST, 12, ElementType.NORMAL)
                .addItemModifier(StatType.MAX_HP, 30);
        dwarfFighter.equip(lifeArmor);
        dwarfFighter.heal(50); // 착용 보너스 포함 유효 최대치까지 채움
        System.out.println("레벨업 직전 HP: " + dwarfFighter.getCurrentHp() + "/" + dwarfFighter.getEffectiveMaxHp());

        // Lv.3 -> Lv.4 (현재 EXP 50 -> +250 = 300)
        ProgressionService.awardExp(dwarfFighter, 250);
        System.out.println("레벨업 직후 HP: " + dwarfFighter.getCurrentHp() + "/" + dwarfFighter.getEffectiveMaxHp()
                + " (기본 maxHp=" + dwarfFighter.getMaxHp() + "로 줄어들면 버그!)");
        System.out.println();


        // ------------------------------------------------------------------
        // [케이스 4] Encounter -> CombatState 전투 승리 -> 자동 경험치 분배 전체 연동!
        // ------------------------------------------------------------------
        System.out.println("▶ [케이스 4] Encounter -> CombatState -> 승리 보상 EXP 자동 분배 실전 연동");
        Party heroParty = new Party();
        heroParty.addMember(dwarfFighter);
        heroParty.addMember(elfMage);

        // 강력한 무기 장착시켜 빠르게 승리 유도
        dwarfFighter.equip(new Weapon("신화의 망치", WeaponCategory.MACE, WeaponGrip.TWO_HANDED, 40, 10, ElementType.FIRE));

        Encounter encounter = EncounterService.generateEncounter(1);
        System.out.println("조우 생성 완료! 총 보상 경험치: " + encounter.totalExpReward() + " EXP");

        GameContext context = new GameContext(heroParty, new CombatState(encounter));

        int expBeforeDwarf = dwarfFighter.getExp();
        int expBeforeElf = elfMage.getExp();

        // 몬스터들이 전멸해서 ExplorationState로 바뀔 때까지 FIGHT 자동 진행
        int round = 1;
        while (context.getDungeonMap() != null && round <= 10) {
            System.out.println("\n--- [자동 전투 라운드 " + round + "] ---");
            context.processInput("FIGHT");
            // 적들이 다 죽어서 ExplorationState로 복귀했으면 더 이상 FIGHT가 안 먹히므로 상태 확인 필요:
            // (단, 현재 GameContext에 getCurrentState() 게터가 없다면 monsterParty.isAllWipedOut()로 체크)
            if (encounter.monsterParty().isAllWipedOut() || heroParty.isAllWipedOut()) {
                break;
            }
            round++;
        }

        System.out.println("\n[전투 종료 후 경험치 변화 확인]");
        System.out.println("무라딘 EXP: " + expBeforeDwarf + " -> " + dwarfFighter.getExp() + " (Lv." + dwarfFighter.getLevel() + ")");
        System.out.println("실바나 EXP: " + expBeforeElf + " -> " + elfMage.getExp() + " (Lv." + elfMage.getLevel() + ")");
    }

    private static void printStats(Character c) {
        System.out.printf("  - %-16s [Lv.%d | EXP: %d/%d] HP:%3d MP:%3d 힘:%2d 지능:%2d 속도:%2d%n",
                c.getName(), c.getLevel(), c.getExp(), ProgressionService.getRequiredExp(c.getLevel()),
                c.getMaxHp(), c.getMaxMp(), c.getStrength(), c.getIntelligence(), c.getSpeed());
    }

}
