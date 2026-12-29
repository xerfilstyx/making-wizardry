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

    // 도메인 확장을 통한 종족, 마나, 마법 시스템 구축 + 복습 과제

    /*

    ### [개념 설명] 도메인 확장의 핵심 설계 4가지

    #### 1. 종족(`Race`) × 직업(`Profession`)의 2차원 시너지
    위저드리 8의 캐릭터 개성은 종족과 직업의 조합에서 탄생합니다.
    *   `Race` Enum 신설 (`HUMAN`, `ELF`, `DWARF`, `FELPURR`):
        *   **인간(`HUMAN`):** 모든 능력치 균형 (`1.0배`)
        *   **엘프(`ELF`):** 체력/힘은 약하지만 **마나(`1.3배`)와 지능(`1.3배`)**이 뛰어난 마법 명가
        *   **드워프(`DWARF`):** 속도는 느리지만 **체력(`1.25배`)과 힘(`1.2배`)**이 막강한 강철의 전위
        *   **펠푸르(`FELPURR`):** 위저드리 전통의 고양이 수인족! **속도(`1.35배`)**가 극도로 빠른 닌자/도적 최적화 종족
    *   캐릭터 생성 시 **`기본값 × 종족 배율 × 직업 배율`**이 곱해지므로, 같은 전사라도 '드워프 전사'와 '엘프 전사'의 체급과 속도가 확연히 달라집니다!

    #### 2. `Set` 자료구조의 실전 복습: 마법책(`EnumSet<Spell>`)
    3단계에서 다루었던 **`Set`(중복 불허 집합)**을 캐릭터의 마법책(`spellbook`)에 투입합니다.
    *   `private final Set<Spell> spellbook = EnumSet.noneOf(Spell.class);`
    *   똑같은 '파이어볼' 마법 스크롤을 두 번 배우더라도 `Set`의 성질 덕분에 중복 저장되지 않습니다.
    *   시전 시 `spellbook.contains(spell)`로 **배우지 않은 마법 시전(`SPELL_NOT_LEARNED`)**을 $O(1)$ 속도로 차단합니다.

    #### 3. 단일 vs 광역(AoE) vs 치유: `SpellTargetType`
    마법이 물리 공격과 차별화되는 가장 큰 매력은 **적 파티 전체를 한꺼번에 불태우는 광역 마법(AoE)**입니다!
    *   `SpellTargetType` Enum:
        *   `SINGLE_ENEMY` (적 1명 타격: `FIRE_BOLT`, `ICE_LANCE`)
        *   `ALL_ENEMIES` (적 파티 전원 타격: **`FIREBALL`!**)
        *   `SINGLE_ALLY` (아군 1명 치유: `HEAL_WOUNDS`)
    *   **마법의 물리 장갑 관통:** 쇠 갑옷(`PLATE`/`CHAIN`)은 칼날은 잘 막지만 뜨거운 불길(`FIREBALL`)까지 다 막아주지는 못합니다! 따라서 마법 피해 계산 시에는 방어구의 물리 방어력을 일부만(예: `1/3`만) 감쇄 적용하여, 떡장갑 스켈레톤을 상대로 마법사가 활약할 수 있는 전략적 이유를 만들어 줍니다!

    #### 4. 기존 코드를 1줄도 깨뜨리지 않는 '생성자 하위 호환성'
    현재 프로젝트에는 `MonsterType`과 `IntegrationTest`, `GameApp` 등에서 기존 6개 인자 생성자(`new Character(이름, hp, str, stam, speed, 직업)`)를 호출하는 곳이 많습니다.
    *   기존 6개 인자 생성자를 지우지 않고, 내부에서 **`this(name, maxHp, 50, strength, 10, maxStamina, speed, Race.HUMAN, profession);`** 형태로 새 정식 생성자(9개 인자)에 위임합니다!
    *   `Race.HUMAN`의 배율이 모두 `1.0`이고, 기존 `FIGHTER/ROGUE/MAGE`의 체력·힘·속도 배율만 유지하면, **기존 `IntegrationTest`의 모든 기대값이 단 1도 변하지 않고 그대로 통과**됩니다!

    ---

    ### [설계 참고 가이드] `Spell.java` 구조 예시

    ```java
    package combat;

    public enum Spell {
        FIRE_BOLT("화염 탄환", 8, 20, ElementType.FIRE, SpellTargetType.SINGLE_ENEMY),
        FIREBALL("파이어볼", 22, 24, ElementType.FIRE, SpellTargetType.ALL_ENEMIES),
        ICE_LANCE("얼음 창", 12, 28, ElementType.WATER, SpellTargetType.SINGLE_ENEMY),
        HEAL_WOUNDS("상처 치유", 10, 30, ElementType.NORMAL, SpellTargetType.SINGLE_ALLY);

        private final String displayName;
        private final int mpCost;
        private final int basePower;
        private final ElementType element;
        private final SpellTargetType targetType;

        // 생성자 및 게터...
    }
    ```

    > #### [과제 요구사항]
    >
    > **1. 기존 Enum 확장 (`StatType`, `ErrorCode`, `Profession`):**
    > * **`StatType.java`:** `MAX_MP("최대 마나")`, `INTELLIGENCE("지능")` 추가.
    > * **`ErrorCode.java`:** `INSUFFICIENT_MANA("마나가 부족합니다.")`, `SPELL_NOT_LEARNED("습득하지 않은 마법입니다.")`, `INVALID_SPELL_TARGET("잘못된 마법 대상입니다.")` 추가.
    > * **`Profession.java`:** `mpMultiplier`, `intMultiplier` 필드를 추가하고 **`PRIEST("사제")`** 직업을 신설하세요!
    >   * *(기존 `FIGHTER`, `ROGUE`, `MAGE`의 `hp/str/spd` 배율은 기존 테스트 호환을 위해 그대로 유지해 주세요!)*
    >   * 권장 배율:
    >     * `FIGHTER`: hp 1.3, mp 0.5, str 1.2, int 0.6, spd 0.8
    >     * `ROGUE`: hp 0.9, mp 0.8, str 0.9, int 0.9, spd 1.5
    >     * `MAGE`: hp 0.7, mp 1.6, str 0.6, int 1.5, spd 1.0
    >     * `PRIEST`: hp 1.0, mp 1.4, str 0.8, int 1.3, spd 0.9
    >
    > **2. `src/character/Race.java` (Enum) 신규 작성:**
    > * `HUMAN` (모두 1.0)
    > * `ELF` (hp 0.9, mp 1.3, str 0.85, int 1.3, spd 1.1)
    > * `DWARF` (hp 1.25, mp 0.8, str 1.2, int 0.9, spd 0.8)
    > * `FELPURR` (hp 0.9, mp 1.1, str 0.95, int 1.1, spd 1.35)
    >
    > **3. `src/combat/SpellTargetType.java` & `src/combat/Spell.java` 신규 작성:**
    > * `SpellTargetType`: `SINGLE_ENEMY`, `ALL_ENEMIES`, `SINGLE_ALLY`
    > * `Spell`: 위의 4가지 마법 정의 (`toString()`으로 한글 이름 반환해 주면 보기 좋습니다!).
    >
    > **4. `Character.java` 확장 (하위 호환성 유지):**
    > * 필드 추가: `private final Race race;`, `private int maxMp;`, `private int currentMp;`, `private int intelligence;`, `private final Set<Spell> spellbook = EnumSet.noneOf(Spell.class);`
    > * **정식 생성자 (9개 인자):** `(name, maxHp, maxMp, strength, intelligence, maxStamina, speed, race, profession)` ➔ 각각 `race`와 `profession`의 배율을 모두 곱해서 초기화!
    > * **기존 호환 생성자 (6개 인자):** `this(name, maxHp, 50, strength, 10, maxStamina, speed, Race.HUMAN, profession);`로 위임!
    > * 메서드 추가:
    >   * `learnSpell(Spell spell)`: `spellbook.add(spell);`
    >   * `knowsSpell(Spell spell)`: `return spellbook.contains(spell);`
    >   * `getSpellbook()`: `Collections.unmodifiableSet(spellbook)`
    >   * `consumeMp(int usedMp)` / `recoverMp(int amount)` (유효 최대 마나 `getEffectiveMaxMp()` 상한 적용!)
    >   * `getEffectiveMaxMp()` / `getEffectiveIntelligence()` (`StatType.MAX_MP`, `StatType.INTELLIGENCE` 보너스 합산!)
    >
    > **5. `CombatEngine.java`에 마법 시전 로직 추가:**
    > * **`castOffensiveSpell(Character caster, Spell spell, Party enemyParty, Character singleTarget)`:**
    >   * 시전자 생존 체크, `spell.getTargetType() == SINGLE_ALLY`면 `INVALID_SPELL_TARGET` 예외, 미습득 시 `SPELL_NOT_LEARNED` 예외, 마나 부족 시 `INSUFFICIENT_MANA` 예외 후 마나 차감.
    >   * 마법 위력 계산: `int magicPower = spell.getBasePower() + (int) (caster.getEffectiveIntelligence() * 1.5);`
    >   * `ALL_ENEMIES`인 경우: `enemyParty`의 **살아있는 모든 적**을 순회하며 각각 속성 배율(`spell.getElement().getDamageMultiplier(...)`) 적용 후, 물리 방어력의 `1/3`만 차감(`Math.max(1, calculated - defense / 3)`)하여 피해 적용 및 `EventBus.publish(new AttackEvent(...))` 발행!
    >   * `SINGLE_ENEMY`인 경우: `singleTarget`에게만 동일하게 적용 (단일 타겟 사망/null 체크 포함).
    > * **`castHealingSpell(Character caster, Spell spell, Character target)`:**
    >   * 생존 체크, `spell.getTargetType() != SINGLE_ALLY`면 `INVALID_SPELL_TARGET`, 미습득/마나 체크 후 마나 차감.
    >   * 회복량: `spell.getBasePower() + caster.getEffectiveIntelligence()`를 계산해 `target.heal(...)` 호출!
    >
    > **6. 검증 테스트 (`MagicTest.java` 임시 `main`):**
    > * **`엘프 마법사`**, **`드워프 전사`**, **`드워프 사제`**, **`펠푸르 도적`**을 생성해 종족×직업 스탯 차이를 확인하고, 지능 반지/마력 지팡이를 착용해 `getEffectiveIntelligence()` / `getEffectiveMaxMp()`가 오르는지 확인하세요.
    > * 엘프 마법사에게 `FIREBALL`을 2번 배우게(`learnSpell`) 한 뒤 마법책 크기(`spellbook.size()`)가 `1`인지 확인하세요.
    > * 스켈레톤 병사 3마리(`MonsterType.SKELETON_SOLDIER` x 3)로 적 파티를 구성하고, 엘프 마법사가 **`FIREBALL` 한 방으로 3마리 모두에게 1.5배 화염 광역 데미지**를 입히는 장면을 확인하세요!
    > * 드워프 사제가 다친 드워프 전사에게 `HEAL_WOUNDS`를 시전해 회복시키며, 미습득 마법 및 마나 고갈 예외가 정상 작동하는지도 검증하세요!

    */

    public static void main(String[] args) {

        // 복습 과제: 도메인 확장을 통한 종족, 마나, 마법 시스템 구축

        EventBus.register(new ConsoleLogListener());

        System.out.println("==========================================================");
        System.out.println("       ★ 종족(Race) × 직업(Profession) & 마법 시스템 검증 ★       ");
        System.out.println("==========================================================\n");

        // ------------------------------------------------------------------
        // [케이스 1] 종족 × 직업 2차원 스탯 배율 & 지능/마나 장비 보너스 검증
        // ------------------------------------------------------------------
        System.out.println("▶ [케이스 1] 종족 × 직업 스탯 차이 및 마법 장비 보너스 확인");
        // 동일한 기본 스탯(HP 100, MP 100, 기력 80, 힘 15, 지능 20, 속도 10)으로 4개 조합 생성!
        Character elfMage = new Character("실바나(엘프 마법사)", Race.ELF, Profession.MAGE, 100, 100, 80, 15, 20, 10);
        Character dwarfFighter = new Character("무라딘(드워프 전사)", Race.DWARF, Profession.FIGHTER, 100, 100, 80, 15, 20, 10);
        Character dwarfPriest = new Character("티란데(드워프 사제)", Race.DWARF, Profession.PRIEST, 100, 100, 80, 15, 20, 10);
        Character felpurrRogue = new Character("루나(펠푸르 도적)", Race.FELPURR, Profession.ROGUE, 100, 100, 80, 15, 20, 10);

        printSummary(elfMage);      // MP: 100*1.3*1.6=208, INT: 20*1.3*1.5=39
        printSummary(dwarfFighter); // HP: 100*1.25*1.3=162, STR: 15*1.2*1.2=21
        printSummary(dwarfPriest);  // HP: 100*1.25*1.0=125, MP: 100*0.8*1.4=112
        printSummary(felpurrRogue); // SPD: 10*1.35*1.5=20 (초고속!)

        // 엘프 마법사에게 지능/마나 보너스가 붙은 지팡이와 반지 장착
        EquipmentItem arcaneStaff = new Weapon("현자의 지팡이", WeaponCategory.STAFF, WeaponGrip.TWO_HANDED, 5, 6, ElementType.NORMAL)
                .addItemModifier(StatType.INTELLIGENCE, 10)
                .addItemModifier(StatType.MAX_MP, 40);
        EquipmentItem wiseRing = new Accessory("지혜의 반지", AccessoryType.RING)
                .addItemModifier(StatType.INTELLIGENCE, 6);

        elfMage.equip(arcaneStaff);
        elfMage.equip(wiseRing);
        System.out.println("장비 착용 후 엘프 마법사 -> 유효 지능: " + elfMage.getEffectiveIntelligence()
                + ", 유효 최대 마나: " + elfMage.getEffectiveMaxMp());
        System.out.println();


        // ------------------------------------------------------------------
        // [케이스 2] EnumSet 마법책 중복 방지 & Spell 설명 출력
        // ------------------------------------------------------------------
        System.out.println("▶ [케이스 2] 마법책 중복 습득 방지(Set) 및 주문 도감 확인");
        elfMage.learnSpell(Spell.FIREBALL);
        elfMage.learnSpell(Spell.FIREBALL); // 실수로 같은 스크롤을 두 번 배움!
        elfMage.learnSpell(Spell.FIRE_BOLT);

        System.out.println("엘프 마법사 마법책 수: " + elfMage.getSpellbook().size() + " (기대값: 2)");
        System.out.println("주문 정보: " + Spell.FIREBALL);
        System.out.println();


        // ------------------------------------------------------------------
        // [케이스 3] 광역 파이어볼(ALL_ENEMIES) 시전 및 마나 1회 차감 검증!
        // ------------------------------------------------------------------
        System.out.println("▶ [케이스 3] 스켈레톤 3마리 상대 광역 파이어볼 (1.5배 상성 & 마나 1회만 차감 확인)");
        Party skeletonSquad = new Party();
        skeletonSquad.addMember(MonsterFactory.create(MonsterType.SKELETON_SOLDIER));
        skeletonSquad.addMember(MonsterFactory.create(MonsterType.SKELETON_SOLDIER));
        skeletonSquad.addMember(MonsterFactory.create(MonsterType.SKELETON_SOLDIER));

        int mpBeforeFireball = elfMage.getCurrentMp();
        List<AttackResult> results = CombatEngine.castOffensiveSpell(elfMage, null, Spell.FIREBALL,skeletonSquad);

        System.out.println("파이어볼 피격 대상 수: " + results.size() + "마리 (기대값: 3)");
        System.out.println("마나 변화: " + mpBeforeFireball + " -> " + elfMage.getCurrentMp()
                + " (정확히 22만 깎여야 성공! 66이 깎이면 버그!)");
        System.out.println();


        // ------------------------------------------------------------------
        // [케이스 4] 사제의 치유 마법(HEAL_WOUNDS) 검증
        // ------------------------------------------------------------------
        System.out.println("▶ [케이스 4] 사제의 치유 마법 시전");
        dwarfPriest.learnSpell(Spell.HEAL_WOUNDS);
        dwarfFighter.applyDamage(70);
        System.out.println("치료 전 드워프 전사 HP: " + dwarfFighter.getCurrentHp() + "/" + dwarfFighter.getEffectiveMaxHp());

        Party heroParty = new Party();
        heroParty.addMember(dwarfFighter);
        heroParty.addMember(dwarfPriest);

        CombatEngine.castHealingSpell(dwarfPriest, dwarfFighter, Spell.HEAL_WOUNDS, heroParty);
        System.out.println();


        // ------------------------------------------------------------------
        // [케이스 5] 마법 관련 3대 예외(미습득, 잘못된 대상, 마나 고갈) 검증
        // ------------------------------------------------------------------
        System.out.println("▶ [케이스 5] 마법 예외 안전망 3종 검증");

        // 5-A: 배우지 않은 ICE_LANCE 시전
        Character targetGoblin = MonsterFactory.create(MonsterType.GOBLIN_WARRIOR);
        try {
            CombatEngine.castOffensiveSpell(elfMage, targetGoblin, Spell.ICE_LANCE, null);
        } catch (GameRuleException e) {
            System.out.println("✔ 5-A 미습득 마법 차단: " + e.getMessage() + " (" + e.getErrorCode() + ")");
        }

        // 5-B: 공격 마법 메서드로 치유 마법(HEAL_WOUNDS) 시전 시도
        try {
            elfMage.learnSpell(Spell.HEAL_WOUNDS);
            CombatEngine.castOffensiveSpell(elfMage, targetGoblin, Spell.HEAL_WOUNDS, null);
        } catch (GameRuleException e) {
            System.out.println("✔ 5-B 잘못된 대상 차단: " + e.getMessage() + " (" + e.getErrorCode() + ")");
        }

        // 5-C: 사제의 마나를 바닥낸 뒤 치유 마법 시전 시도
        try {
            while (true) {
                CombatEngine.castHealingSpell(dwarfPriest, dwarfFighter, Spell.HEAL_WOUNDS, heroParty);
            }
        } catch (GameRuleException e) {
            System.out.println("✔ 5-C 마나 고갈 차단: " + e.getMessage() + " (" + e.getErrorCode() + ", 잔여 MP: " + dwarfPriest.getCurrentMp() + ")");
        }
    }

    private static void printSummary(Character c) {
        System.out.printf("  - %-16s | HP: %3d | MP: %3d | 힘: %2d | 지능: %2d | 속도: %2d%n",
                c.getName(), c.getMaxHp(), c.getMaxMp(), c.getStrength(), c.getIntelligence(), c.getSpeed());
    }

}
