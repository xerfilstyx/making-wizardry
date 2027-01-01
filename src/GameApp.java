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

    // 상태이상 시스템 구축 + 복습 과제

    /*

    1. 코드 리뷰를 통해 본 중간 개선 방향

    ### 1. 레거시 RPG(위저드리 8 · D&D) 대비 반드시 보강되어야 할 핵심 3가지

        #### ① 전투 '턴(Turn)'의 진짜 구조: "일괄 자동 타격" ➔ "명령 예약(Planning) & 일괄 실행(Resolution)"
        질문자님께서 정확히 짚으셨습니다! 현재 `CombatState`의 가장 큰 한계는 이것입니다:
        *   지금은 플레이어가 `FIGHT`를 누르면 **파티원 전원이 묻지도 따지지도 않고 앞줄 적에게 평타(`executeAttack`)만 칩니다.**
        *   기껏 `Spell`(파이어볼, 상처 치유)과 `HealingPotion`을 완벽하게 만들어 두셨는데, 정작 실전 전투 루프(`CombatState`) 안에서는 마법사도 지팡이질만 하고 사제도 힐을 못 씁니다!
        *   **위저드리 8의 정통 턴 구조 (3단계 라운드 사이클):**
            1. **명령 계획 단계 (Planning Phase):** 라운드 시작 시 살아있는 아군 1명씩 돌아가며 행동을 예약합니다.
               *(예: 무라딘 ➔ `[1] 공격`, 실바나 ➔ `[2] 마법: 화염 구체`, 티란데 ➔ `[3] 물약` 또는 `[4] 방어`)*
            2. **행동 실행 단계 (Resolution Phase):** 아군의 예약된 행동 객체(`CombatAction`)와 몬스터의 AI 행동을 **전부 `PriorityQueue`에 넣고 속도순으로 실행**합니다.
            3. **라운드 종료 정산 (End-of-Turn Tick):** 모든 행동이 끝나면, **독(Poison) 데미지가 들어가고, 버프/디버프 남은 턴이 1씩 깎이며, 자연 기력이 소폭 회복**됩니다!

        #### ② 상태이상과 버프/디버프의 "지속 턴(Duration)" 관리
        질문자님께서 `Spell.java`에 미리 만들어 두신 **`BUFF_WARCRY`(전투의 함성)**와 **`DEBUFF_CURSE_OF_AGONY`(고통의 저주)**가 아직 `CombatEngine`에서 미구현 상태입니다.
        *   단순히 `Set<StatusEffect>`만 쓰면 *"독에 걸렸나 안 걸렸나"*만 알 수 있지, **"독이 앞으로 몇 턴 남았는가?"**를 알 수 없습니다.
        *   실전 RPG에서는 **`EnumMap<StatusEffect, Integer>` (상태이상 종류 ➔ 남은 턴 수)**를 사용해야 3턴짜리 독이나 3턴짜리 전투의 함성이 턴마다 1씩 줄어들다(`3 -> 2 -> 1 -> 0`) 제때 풀리게 됩니다!
        *   이것이 완성되어야 **`POISON`(매 턴 피해), `PARALYSIS`(행동 불능), `ATTACK_UP`(함성 버프), `DEFENSE_DOWN`(저주 디버프)**가 턴 시스템과 완벽히 맞물려 돌아갑니다.

        #### ③ "100% 명중 + 고정 데미지"의 단조로움 ➔ 확률(RNG)과 방어/회복 행동
        *   **명중/회피와 치명타(Critical Hit):** 현재 `CombatEngine`은 무조건 100% 명중하고 데미지 숫자도 매번 똑같습니다. 속도가 빠른 **펠푸르 도적(`ROGUE`)**이 적의 칼을 날렵하게 회피하거나, 낮은 확률로 **치명타(1.5~2.0배, 닌자/도적은 확률 보너스!)**를 터뜨리고, 무기 데미지에 약간의 편차(예: `±15%` 또는 주사위 롤)가 들어가야 전투에 긴장감이 살아납니다!
        *   **전투 중 스태미너 고갈 락아웃 문제:** 현재 몬스터든 아군이든 스태미너가 바닥나면 `InsufficientStaminaException`만 뜨면서 영원히 아무것도 못 하는 바보가 됩니다. 턴에 **`DEFEND`(방어 & 숨 고르기)** 행동을 추가해서, 그 턴에 받는 피해를 반감시키는 대신 스태미너를 +15~20 회복하도록 만들면 전략성이 살아납니다!

    ### 2. 최신 코드를 전제로 본 구조적 개선 포인트 4가지

    현재 코드에서 리팩토링하면 훨씬 견고해질 지점들입니다:

        1. **`Party.printPartyStatus()` 정보 부족 및 버그:**
           * 아까 확인했듯이 `getMaxHp()` 대신 **`getEffectiveMaxHp()`**를 써야 장비 보너스가 반영됩니다. -> 이미 수정됨
           * 더불어 현재 **MP, 스태미너, 레벨, 그리고 걸려있는 상태이상(`[독:2턴]`)**까지 한눈에 보이도록 출력 정보를 업그레이드해야 합니다!
        2. **`Character.applyLevelUpSpells()`의 위치 이전:**
           * 지난번 질문자님이 짚으셨듯, `if (profession == MAGE)` 분기는 `Character`가 아니라 **`Profession` Enum 내부의 해금 테이블**로 옮기는 것이 훨씬 깔끔합니다.
        3. **`CombatEngine`의 마법 시전 코드 중복 & 이벤트 확장:**
           * `castOffensiveSpell`과 `castHealingSpell` 앞부분의 검증 로직이 거의 똑같이 중복되어 있습니다.
           * 마법이나 치유가 나갔을 때도 `AttackEvent`만 쓰지 않고 `SpellCastEvent`나 `HealEvent` / `StatusEvent`를 발행하면 콘솔(및 향후 GUI) 로그가 훨씬 RPG다워집니다!
        4. **탐험과 전투의 보상 고리 완성 (골드 & 층수 스케일링):**
           * `EncounterService.generateEncounter(int floor)`가 인자로 `floor`를 받아놓고 전혀 안 쓰고 있습니다.
           * 또한 아이템에 `goldValue`를 공들여 구현해 두셨는데 정작 파티의 **소지 골드(`gold`)**와 **몬스터 처치 시 골드/포션 드롭**이 없어서, 인벤토리가 비어 있는 상태입니다!

    2. 상태이상 시스템 구축시 알아야 할 개념

    #### 1. `EnumMap`을 활용한 TTL(남은 턴) 관리와 `ConcurrentModificationException` 회피
        단순히 "독에 걸렸는가?"(`boolean`)만 따진다면 `EnumSet`으로 충분하지만, **"독이 앞으로 몇 턴 남았는가?"**를 세려면 **`Map<StatusEffect, Integer>` (`EnumMap`)**가 필요합니다.
        *   **중복 적용 시 `Math::max` 병합:** 2턴 남은 독에 3턴짜리 독을 또 맞으면 `activeEffects.merge(POISON, 3, Math::max);`로 더 긴 시간으로 갱신합니다.
        *   **⚠️ 가장 중요한 자바 컬렉션 함정 (`ConcurrentModificationException`):**
            턴이 끝날 때마다 모든 효과의 남은 턴을 `1`씩 깎고, `0`이 되면 맵에서 지워야 합니다. 이때 **일반 `for-each` 루프 안에서 `map.remove(key)`를 호출하면 자바는 즉시 예외를 던지며 터집니다!**
            따라서 순회 중 안전하게 삭제하려면 반드시 **`Iterator`의 `it.remove()`** (또는 자바 8의 `removeIf`)를 써야 합니다:

        ```java
        // [간략 예시] 컬렉션 순회 중 안전하게 턴 차감 및 만료 삭제하기
        Iterator<Map.Entry<StatusEffect, Integer>> it = activeEffects.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<StatusEffect, Integer> entry = it.next();
            int remaining = entry.getValue() - 1;
            if (remaining <= 0) {
                it.remove(); // map.remove() 대신 반드시 Iterator의 remove() 사용!
            } else {
                entry.setValue(remaining);
            }
        }
        ```

    #### 2. 확률 클램핑(Clamping)과 난수 편차(Variance) 알고리즘
        모든 공격이 100% 명중하고 매번 똑같은 숫자가 깎이면 시뮬레이션이 아니라 단순 덧셈기입니다. 게임에서는 두 가지 확률 공식을 씁니다:
        *   **구간 고정 (`Math.clamp` — Java 21+ / 또는 `Math.max/min`):**
            속도 차이에 따라 명중률을 계산하되, 아무리 느려도 최소 30%는 맞고 아무리 빨라도 최대 98%를 넘지 않게 가둡니다.
            ```java
            // [간략 예시] Java 21의 Math.clamp(값, 최소, 최대) 활용! (Java 17 이하면 Math.max/min 조합)
            double rawChance = 85.0 + (attacker.getEffectiveSpeed() - target.getEffectiveSpeed()) * 1.5;
            double hitChance = Math.clamp(rawChance, 30.0, 98.0);
            boolean isHit = (Math.random() * 100) < hitChance;
            ```
        *   **범위 난수 편차:** 고정 데미지 대신 `0.85 ~ 1.15` 사이의 배율을 곱해 `±15%`의 주사위 손맛을 만듭니다: `0.85 + (Math.random() * 0.30)`.

    #### 3. 동적 버프/디버프 보정 (원복 버그 원천 차단)
        *   `WARCRY`(공격력 +8)나 `CURSE`(방어력 -5)가 걸렸을 때 **`Character.strength` 필드 자체를 더하고 빼면**, 나중에 마법이 풀릴 때 원복 숫자가 꼬이기 쉽습니다.
        *   대신 **`Character`는 맵에 이름표(`WARCRY: 3턴`)만 쥐고 있고, `CombatEngine`이 데미지를 계산할 때마다 `if (attacker.hasStatus(WARCRY))`를 확인해 동적으로 가감**합니다. 3턴 뒤 `it.remove()`로 이름표가 지워지면 버프도 흔적 없이 깔끔히 사라집니다!


    [과제 요구사항]
>
> **1. `src/combat/StatusEffect.java` (Enum) & `ErrorCode` 확장:**
> *   `StatusEffect`: `POISON("독")`, `PARALYSIS("마비")`, `WARCRY("전투의 함성")`, `CURSE("고통의 저주")` 정의 (`toString()`에서 한글명 반환).
> *   `ErrorCode`: `PARALYZED("마비 상태여서 행동할 수 없습니다.")` 추가.
>
> **2. `Character.java`에 상태이상 관리 및 턴 정산(`tick`) 구현:**
> *   필드: `private final Map<StatusEffect, Integer> activeEffects = new EnumMap<>(StatusEffect.class);`
> *   메서드:
>     *   `applyStatus(StatusEffect effect, int duration)`: 사망자가 아니면 `merge(..., Math::max)`로 적용.
>     *   `hasStatus(StatusEffect effect)` / `getActiveEffects()` (`Collections.unmodifiableMap`).
>     *   `tickStatusEffects()`:
>         *   `hasStatus(POISON)`이면 독 피해 적용 (`Math.max(1, getEffectiveMaxHp() / 10)`만큼 `applyDamage()`).
>         *   위의 **`Iterator` 안전 순회 알고리즘**으로 모든 상태이상의 남은 턴을 1씩 줄이고, 0 이하가 되면 안전하게 제거! *(사망 시 상태이상 전체 `clear()` 처리도 추가하면 좋습니다.)*
>
> **3. `event/AttackEvent` / `StatusEvent` & `ConsoleLogListener` 확장:**
> *   `AttackEvent`: `boolean isHit`, `boolean isCritical` 필드를 추가하거나, 빗나갔을 때 `"💨 빗나감!"`과 치명타 때 `"💥 치명타!"`가 콘솔에 출력되도록 확장해 보세요!
> *   `StatusEvent` (Record, `implements GameEvent`): 상태이상 부여 / 독 틱 피해 / 지속시간 만료 해제를 발행해 `ConsoleLogListener`가 출력하게 구성해 보세요. *(선택 시 `Character.tickStatusEffects()`나 `CombatEngine`에서 발행)*
>
> **4. `CombatEngine.java` 고도화 (확률 + 상태이상 + 버프/디버프 마법):**
> *   **물리 공격 (`executeAttack` / `performSingleStrike`):**
>     *   공격 전 `attacker.hasStatus(PARALYSIS)`면 `GameRuleException(ErrorCode.PARALYZED)` 예외 던지기!
>     *   **명중 판정:** 위 예시의 `hitChance` 계산 후 빗나가면 스태미너는 소모되지만 데미지 `0` 처리 (`AttackEvent`로 빗나감 알림).
>     *   **치명타 & 편차:** 명중 시 `ROGUE`는 `25%`, 그 외 직업은 `10%` 확률로 치명타(`1.5배`)! 최종 데미지에 `0.85 ~ 1.15` 편차 배율 적용!
>     *   **버프/디버프 반영:** `WARCRY` 시 공격력 `+8`, `CURSE` 시 공격력 `0.8배` 및 방어력 `-5` (최소 0)!
> *   **지원 마법 (`BUFF_WARCRY`) & 저주 마법 (`DEBUFF_CURSE_OF_AGONY`) 구현:**
>     *   `BUFF_WARCRY` 시전 시 아군 파티 전원에게 `WARCRY` **3턴** 부여!
>     *   `DEBUFF_CURSE_OF_AGONY` 시전 시 적 파티 전원에게 `CURSE` **3턴** 부여! *(기존 `castHealingSpell` / `castOffensiveSpell`을 `SpellEffectType`에 따라 분기하도록 확장해 보세요!)*
>
> **5. `Party.java` UI 보완 & 검증 테스트 (`StatusAndRngTest.java`):**
> *   `Party.printPartyStatus()`: `getEffectiveMaxHp()`로 수정하고, 걸려있는 상태이상(`getActiveEffects()`)도 함께 표시!
> *   테스트 시나리오에서 확인하실 것:
>     1. **TTL 카운트다운:** 독(`3턴`)과 함성(`2턴`)을 건 뒤 `tickStatusEffects()`를 3번 호출하며 **예외(`ConcurrentModificationException`) 없이 독 데미지가 들어가고 2턴/3턴 후 각각 정확히 해제되는지** 확인!
>     2. **마비 차단:** `PARALYSIS` 걸린 캐릭터가 공격 시 `PARALYZED` 예외로 막히는지 확인!
>     3. **버프/디버프 & 확률 전투:** 함성(`WARCRY`)을 쓴 닌자와 저주(`CURSE`)에 걸린 적의 데미지 변화, 그리고 10회 연속 공격 시 **회피(Miss)와 치명타(Crit), 데미지 편차**가 다채롭게 터지는지 확인!

    */

    public static void main(String[] args) {

        // 복습 과제: 상태이상 시스템 구축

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
