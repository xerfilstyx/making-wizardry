import character.Character;
import character.*;
import combat.*;
import event.ConsoleLogListener;
import event.EventBus;
import exception.*;
import gui.DungeonWindow;
import item.*;
import state.*;

import javax.swing.*;
import java.util.Scanner;

public class GameApp {

    // 컴뱃 엔진 리팩토링과 스태틱 메서드의 활용 + 복습 과제

    /*

    ### [2] 전략적 해법: "쌍수 무기(보조무기 추가 공격)를 어떻게 우아하게 설계할 것인가?"

    질문자님께서 고민하신 내용:
    > *"CombatState에서 보조무기가 있으면 `executeAttack()`을 한 번 더 부르려니 인자도 추가해야 하고, 리턴값 `AttackResult`도 2개가 되어 어색하다. 좋은 전략적 접근이 있을까?"*

    #### 대원칙: `CombatState`는 공격자가 쌍수인지 방패인지 몰라야 합니다!
    `CombatState`는 오직 **"이번 턴에 닌자가 고블린을 공격한다"(`CombatEngine.executeAttack(attacker, target)`)**고 명령만 내립니다.
    그 공격이 1타로 끝날지, 닌자의 양손 단검에 의해 2연타로 터질지는 **전적으로 `CombatEngine` 내부의 몫**입니다.

    #### 질문자님이 이미 만들어 두신 기적의 퍼즐!
    자신이 작성하신 `CombatEngine.java`의 헬퍼 메서드들을 다시 한번 쳐다보십시오:
    *   `calculateConsumedStamina(Character attacker, Weapon weapon)`
    *   `calculateTotalAttackPower(Character attacker, Weapon weapon)`
    *   `calculateElementMultiplier(Character target, Weapon weapon)`

    **보이시나요?** 질문자님께서는 이미 이 3개의 메서드 모두에 **`Weapon weapon`을 인자로 따로 받도록 완벽하게 분리**해 두셨습니다! (아마 본능적으로 이렇게 짜두신 것 같습니다!)

    따라서 `CombatEngine` 내부에 **"단일 타격(1회 휘두르기)"을 전담하는 `private` 헬퍼 메서드** 하나만 딱 뽑아내면, 쌍수 무기 2연타가 마법처럼 깔끔해집니다:

    ```java
    // [CombatEngine.java 내부 전략적 리팩토링]

    // 1. 외부(CombatState)가 부르는 공개 창구: 시그니처 변경 없음!
    public static List<AttackResult> executeAttack(Character attacker, Character target) {
        if (!attacker.isAlive()) {
            throw new GameRuleException(ErrorCode.DEAD_ACTION, attacker.getName() + " 은(는) 사망한 상태입니다.");
        }
        if (!target.isAlive()) {
            throw new GameRuleException(ErrorCode.DEAD_ACTION, "이미 쓰러진 대상을 공격할 수 없습니다.");
        }

        List<AttackResult> results = new ArrayList<>();

        // [1타: 주무기 공격 (맨손 포함)] - 100% 위력
        Weapon mainWeapon = attacker.getEquipment().getMainWeapon();
        results.add(performSingleStrike(attacker, target, mainWeapon, 1.0));

        // [2타: 보조무기 추가 공격 (쌍수 무기일 때만!)]
        Weapon offWeapon = attacker.getEquipment().getOffHandWeapon();

        // [중요한 현실 예외 2가지 방어!]
        // 1) 1타를 맞고 타겟이 이미 죽었다면 시체를 때리지 않음 (target.isAlive())
        // 2) 주무기는 쳤는데 보조무기 휘두를 기력이 모자라면, 턴 전체를 에러로 취소하지 않고 2타만 조용히 생략!
        if (offWeapon != null && target.isAlive() && attacker.getCurrentStamina() >= offWeapon.getStaminaCost()) {
            // 정통 RPG 룰: 보조무기(왼손)는 보통 위력이 60% 정도만 발휘됨!
            results.add(performSingleStrike(attacker, target, offWeapon, 0.6));
        }

        return results;
    }

    // 2. 한 번의 칼질을 수행하고 이벤트를 쏘는 내부 전담 일꾼!
    private static AttackResult performSingleStrike(Character attacker, Character target, Weapon weapon, double damageScale) {
        calculateConsumedStamina(attacker, weapon);
        int totalAttackPower = (int) (calculateTotalAttackPower(attacker, weapon) * damageScale);
        double elementMultiplier = calculateElementMultiplier(target, weapon);
        int finalDamage = calculateFinalDamage(target, totalAttackPower, elementMultiplier);

        target.applyDamage(finalDamage);

        AttackResult result = new AttackResult(attacker.getName(), target.getName(), finalDamage, elementMultiplier, !target.isAlive());

        // 타격할 때마다 이벤트 버스에 방송! (1타면 1번, 2타면 2번 로그가 알아서 찍힘!)
        EventBus.publish(new AttackEvent(
                result.attackerName(), result.targetName(), result.damage(),
                result.hasElementalAdvantage(), result.isTargetKilled()
        ));

        return result;
    }
    ```
    ### 이 설계가 완벽한 3가지 이유 (질문자님의 모든 고민 해결!)

    1. **`CombatState` 코드는 단 한 글자도 바꿀 필요가 없습니다.**
       `CombatState`는 그저 `CombatEngine.executeAttack(attacker, target);` 한 줄만 부를 뿐, 공격자가 쌍수든 양손검이든 신경 쓰지 않습니다.
    2. **예외 상황의 우아한 통제 (시체 난타 방지 & 기력 부족 처리):**
       * 1타(주무기)에 적이 죽었으면 `target.isAlive()`가 거짓이 되어 보조무기 2타가 나가지 않습니다.
       * 1타는 때렸는데 2타를 칠 기력이 부족할 때 예외(`throw`)를 던져버리면 *1타까지 취소된 것처럼 보일 수 있으므로*, `if (currentStamina >= cost)`로 안전하게 2타만 스킵합니다! (만약 1타부터 기력이 없으면 당연히 예외가 던져집니다.)
    3. **`AttackResult` 중복/리턴값 문제의 자연스러운 해소:**
       * 반환 타입을 `List<AttackResult>`로 바꾸면(또는 지난번 논의처럼 `EventBus`에 맡기고 `void`로 두면) 한 번의 `executeAttack`에서 1타든 2타든(심지어 나중에 3연타 스킬이 나와도!) 몇 번의 타격 결과라도 모순 없이 깔끔하게 담아낼 수 있습니다.
       * 그리고 `performSingleStrike` 안에서 타격마다 `EventBus.publish(new AttackEvent(...))`를 쏘기 때문에, 콘솔 창에는 1타 로그와 2타 로그가 순서대로 멋지게 찍혀 나옵니다!

    지금까지 우리가 수정하고 확장한 **10칸 장비창(`Equipment`), 가방 트랜잭션(`Inventory`), 다중 스탯(`StatType`), 양손/쌍수 충돌 규칙, 그리고 `CombatEngine` 연동**이 단 하나의 오차도 없이 돌아가는지 샅샅이 검증할 수 있는 **7대 종합 테스트 시나리오(`IntegrationTest.java`)**를 작성했습니다!

    기존 `GameApp.java`의 스윙 윈도우 코드를 건드리지 않고 편하게 콘솔에서 결과만 딱 확인하실 수 있도록, `src/IntegrationTest.java` 파일을 하나 새로 만들어 아래 코드를 그대로 붙여넣고 실행해 보세요.


    */

    public static void main(String[] args) {

        // 복습 과제: 컴뱃 엔진 리팩토링과 스태틱 메서드의 활용

        EventBus.register(new ConsoleLogListener());

        System.out.println("==========================================================");
        System.out.println("     ★ 10칸 장비창 & 인벤토리 & 전투엔진 종합 검증 테스트 ★     ");
        System.out.println("==========================================================\n");

        // ------------------------------------------------------------------
        // [테스트 1] 다중 스탯 옵션 합산 & getTotalDefense() 버그 수정 확인
        // ------------------------------------------------------------------
        System.out.println("▶ [케이스 1] 부위별 방어구 + 다중 스탯 보너스 + 유효 스탯 검증");
        // 전사 기본: HP 100(x1.3=130), 힘 20(x1.2=24), 기력 100, 속도 10(x0.8=8)
        Character hero = new Character("아더왕", Profession.FIGHTER, 100, 20, 100, 10);

        EquipmentItem helm = new Armor("판금 투구", ArmorMaterial.PLATE, ArmorType.HELMET, 5, ElementType.NORMAL);
        EquipmentItem chest = new Armor("생명의 판금 갑주", ArmorMaterial.PLATE, ArmorType.CHEST, 12, ElementType.NORMAL)
                .addItemModifier(StatType.MAX_HP, 30);
        EquipmentItem boots = new Armor("신속의 가죽 장화", ArmorMaterial.LEATHER, ArmorType.BOOTS, 2, ElementType.NORMAL)
                .addItemModifier(StatType.SPEED, 4);
        EquipmentItem defRing = new Accessory("수호의 반지", AccessoryType.RING)
                .addItemModifier(StatType.DEFENSE, 3); // 방어구 외 액세서리에 붙은 DEFENSE 옵션!

        hero.getInventory().addItem(helm);
        hero.getInventory().addItem(chest);
        hero.getInventory().addItem(boots);
        hero.getInventory().addItem(defRing);

        hero.equipFromInventory(helm);
        hero.equipFromInventory(chest);
        hero.equipFromInventory(boots);
        hero.equipFromInventory(defRing);

        System.out.println("기본 HP: " + hero.getMaxHp() + " -> 유효 최대 HP: " + hero.getEffectiveMaxHp() + " (기대값: 160)");
        System.out.println("기본 속도: " + hero.getSpeed() + " -> 유효 속도: " + hero.getEffectiveSpeed() + " (기대값: 12)");
        // 투구(5) + 갑주(12) + 장화(2) + 수호의반지(3) = 22 (만약 for문 버그가 남아있으면 22가 아니라 31이 나옴!)
        System.out.println("총 합산 방어력: " + hero.getEquipment().getTotalDefense() + " (기대값: 22)");
        System.out.println("장착 후 남은 가방 아이템 수: " + hero.getInventory().getItems().size() + " (기대값: 0)");
        System.out.println();


        // ------------------------------------------------------------------
        // [테스트 2] 반지 1/2 자동 슬롯 배정 및 기존 반지 가방 복귀 검증
        // ------------------------------------------------------------------
        System.out.println("▶ [케이스 2] 반지 자동 빈 슬롯 탐색(RING_1 -> RING_2 -> 교체)");
        EquipmentItem strRing = new Accessory("거인의 반지", AccessoryType.RING)
                .addItemModifier(StatType.STRENGTH, 5);
        EquipmentItem stamRing = new Accessory("활력의 반지", AccessoryType.RING)
                .addItemModifier(StatType.MAX_STAMINA, 20);

        hero.getInventory().addItem(strRing);
        hero.getInventory().addItem(stamRing);

        // 현재 RING_1에는 defRing이 차 있으므로, strRing은 자동으로 RING_2에 들어가야 함!
        hero.equipFromInventory(strRing);
        System.out.println("RING_1: " + ((Item) hero.getEquipment().getEquipped(SlotType.RING_1)).getName());
        System.out.println("RING_2: " + ((Item) hero.getEquipment().getEquipped(SlotType.RING_2)).getName());

        // 양쪽 반지가 다 찬 상태에서 stamRing을 끼우면? -> 첫 번째 슬롯(RING_1)의 수호의 반지가 가방으로 돌아와야 함!
        hero.equipFromInventory(stamRing);
        System.out.println("교체 후 RING_1: " + ((Item) hero.getEquipment().getEquipped(SlotType.RING_1)).getName());
        System.out.println("유효 힘: " + hero.getEffectiveStrength() + " (기대값: 29), 유효 기력: " + hero.getEffectiveMaxStamina() + " (기대값: 120)");
        System.out.println("가방 복귀 확인 (수호의 반지 있어야 함): " + hero.getInventory().getItems());
        System.out.println();


        // ------------------------------------------------------------------
        // [테스트 3] 양손 무기 vs 한손 검 + 방패 (2-for-1 동시 해제 및 역해제)
        // ------------------------------------------------------------------
        System.out.println("▶ [케이스 3] 양손 무기 장착 시 주무기+방패 동시 해제 & 역방향 해제");
        EquipmentItem sword = new Weapon("강철 장검", WeaponCategory.SWORD, WeaponGrip.ONE_HANDED, 12, 8, ElementType.NORMAL);
        EquipmentItem shield = new Armor("기사 방패", ArmorMaterial.PLATE, ArmorType.SHIELD, 8, ElementType.NORMAL);
        EquipmentItem twoHandAxe = new Weapon("화염 대도끼", WeaponCategory.AXE, WeaponGrip.TWO_HANDED, 25, 15, ElementType.FIRE)
                .addItemModifier(StatType.BONUS_DAMAGE, 5);

        hero.getInventory().addItem(sword);
        hero.getInventory().addItem(shield);
        hero.getInventory().addItem(twoHandAxe);

        hero.equipFromInventory(sword);  // MAIN_HAND 장착
        hero.equipFromInventory(shield); // OFF_HAND 장착
        System.out.println("[한손+방패 상태] 총 방어력: " + hero.getEquipment().getTotalDefense() + " (방패+8 포함 27이어야 함)");

        // 양손 도끼 장착 시도! -> 검과 방패가 동시에 벗겨져 가방으로 가야 함
        hero.equipFromInventory(twoHandAxe);
        System.out.println("[양손 도끼 장착 후] 주무기: " + hero.getEquipment().getMainWeapon().getName()
                + ", 보조무기: " + hero.getEquipment().getEquipped(SlotType.OFF_HAND) + " (기대값: null)");
        System.out.println("[양손 도끼 장착 후] 가방 개수: " + hero.getInventory().getItems().size() + " (검, 방패, 수호반지 = 3개)");

        // 반대로, 양손 도끼 상태에서 다시 방패를 끼면? -> 양손 도끼가 벗겨져야 함!
        hero.equipFromInventory(shield);
        System.out.println("[방패 재장착 후] 주무기: " + hero.getEquipment().getMainWeapon() + " (기대값: null), 보조무기: "
                + ((Item) hero.getEquipment().getEquipped(SlotType.OFF_HAND)).getName());

        // 테스트 4를 위해 다시 한손 검도 마저 장착
        hero.equipFromInventory(sword);
        System.out.println();


        // ------------------------------------------------------------------
        // [테스트 4] 10/10 꽉 찬 가방에서의 원자적 트랜잭션(증발 방지) 검증
        // ------------------------------------------------------------------
        System.out.println("▶ [케이스 4] 10/10 만석 가방에서 2-for-1 스왑 차단 및 1-for-1 스왑 성공 검증");
        // 현재 가방에는 [수호반지, 화염대도끼] 2개가 있고, 손에는 [강철장검, 기사방패]가 들려 있음.
        // 물약 7개 + 여분의 천 갑옷 1개를 넣어 정확히 10/10칸을 채움!
        for (int i = 1; i <= 7; i++) {
            hero.getInventory().addItem(new HealingPotion("물약" + i, 1, 20, 20));
        }
        EquipmentItem spareArmor = new Armor("여분의 사슬 갑주", ArmorMaterial.CHAIN, ArmorType.CHEST, 8, ElementType.NORMAL);
        hero.getInventory().addItem(spareArmor);

        System.out.println("현재 가방 상태: " + hero.getInventory().getItems().size() + "/" + hero.getInventory().getCapacity());

        // 4-A: 10/10 가방에서 검+방패(2개)를 벗고 화염대도끼(1개)를 끼우려 시도 -> 용량 부족으로 실패해야 함!
        try {
            hero.equipFromInventory(twoHandAxe);
            System.out.println("❌ 버그: 만석 가방에서 2-for-1 장착이 허용되어 버렸습니다!");
        } catch (GameRuleException e) {
            System.out.println("✔ 4-A 방어 성공 (" + e.getErrorCode() + "): " + e.getMessage());
            System.out.println("  -> 아이템 증발 여부 확인: 주무기=" + hero.getEquipment().getMainWeapon().getName()
                    + ", 보조무기=" + ((Item) hero.getEquipment().getEquipped(SlotType.OFF_HAND)).getName()
                    + ", 가방개수=" + hero.getInventory().getItems().size() + "/10");
        }

        // 4-B: 10/10 가방에서 갑주 <-> 여분의 사슬 갑주 (1-for-1 교체) -> 성공해야 정상!
        hero.equipFromInventory(spareArmor);
        System.out.println("✔ 4-B 성공: 10/10 만석 가방에서도 1-for-1 장비 교체는 정상 동작! (현재 갑주: "
                + ((Item) hero.getEquipment().getEquipped(SlotType.TORSO)).getName() + ", 가방개수: "
                + hero.getInventory().getItems().size() + "/10)");
        System.out.println();


        // ------------------------------------------------------------------
        // [테스트 5] 잘못된 슬롯 & 가방 미보유 예외 검증
        // ------------------------------------------------------------------
        System.out.println("▶ [케이스 5] 잘못된 슬롯(신발->머리) & 가방 미보유 아이템 장착 예외 검증");
        try {
            hero.getEquipment().equip(boots, SlotType.HEAD);
        } catch (GameRuleException e) {
            System.out.println("✔ 잘못된 슬롯 차단: " + e.getMessage() + " (" + e.getErrorCode() + ")");
        }

        EquipmentItem unownedSword = new Weapon("남의 검", 10, 5);
        try {
            hero.equipFromInventory(unownedSword);
        } catch (GameRuleException e) {
            System.out.println("✔ 가방 미보유 차단: " + e.getMessage() + " (" + e.getErrorCode() + ")");
        }
        System.out.println();


        // ------------------------------------------------------------------
        // [테스트 6] 몬스터 팩토리 + 전투 엔진 합산 + 확장된 최대 체력 회복 검증
        // ------------------------------------------------------------------
        System.out.println("▶ [케이스 6] MonsterFactory + CombatEngine 공방 + 유효 최대 체력(160) 회복");
        // 1) 화염 대도끼를 위해 가방에서 물약 하나를 버리고 양손 도끼로 갈아입기
        hero.getInventory().removeItem(hero.getInventory().getItems().get(2)); // 물약1 버림 -> 9/10
        hero.equipFromInventory(twoHandAxe); // 이제 주무기가 화염 대도끼(FIRE, +25공격, +5추가공격)
        hero.equipFromInventory(chest);      // 다시 생명의 판금 갑주(HP+30, 방어12) 착용

        System.out.println(hero.getEquipment().printEquipmentStatus());

        // 2) 스켈레톤 병사 생성 (대지 속성 갑주 방어 12, 대지 속성 검 공격 10)
        Character skeleton = MonsterFactory.create(MonsterType.SKELETON_SOLDIER);
        System.out.println("적 등장: " + skeleton.getName() + " (HP: " + skeleton.getCurrentHp() + ", 힘: " + skeleton.getStrength() + ")");

        // 3) 아더왕(화염) -> 스켈레톤(대지) 공격! (1.5배 상성 + 힘29 + 무기25 + 반지보너스5)
        CombatEngine.executeAttack(hero, skeleton);
        // 4) 살아있다면 스켈레톤 -> 아더왕 반격! (아더왕의 투구+갑주+장화 합산 방어력으로 감쇄 확인)
        if (skeleton.isAlive()) {
            CombatEngine.executeAttack(skeleton, hero);
        }

        // 5) 체력 피해를 강제로 40 입힌 뒤 특급 포션으로 유효 최대 체력(160)까지 회복되는지 확인
        hero.applyDamage(40);
        System.out.println("피격 후 아더왕 HP: " + hero.getCurrentHp() + "/" + hero.getEffectiveMaxHp());
        hero.useItem(new HealingPotion("특급 물약", 1, 200, 100)); // 130이 아니라 160까지 차야 성공!
        System.out.println();


        // ------------------------------------------------------------------
        // [테스트 7] 쌍수 무기(Dual Wield) 장착 및 공격 확인
        // ------------------------------------------------------------------
        System.out.println("▶ [케이스 7] 쌍수 무기 닌자 생성 및 장착 확인");
        Character ninja = new Character("그림자 닌자", Profession.ROGUE, 80, 15, 100, 15);
        Weapon katana = new Weapon("닌자도", WeaponCategory.SWORD, WeaponGrip.ONE_HANDED, 14, 7, ElementType.NORMAL);
        Weapon kunai = new Weapon("암살 단검", WeaponCategory.DAGGER, WeaponGrip.ONE_HANDED, 8, 4, ElementType.FIRE);

        ninja.equip(katana); // MAIN_HAND 자동 배정
        ninja.equip(kunai);  // OFF_HAND 자동 배정!
        System.out.println(ninja.getEquipment().printEquipmentStatus());

        Character dummyGoblin = MonsterFactory.create(MonsterType.GOBLIN_WARRIOR);
        CombatEngine.executeAttack(ninja, dummyGoblin);


    }

}
