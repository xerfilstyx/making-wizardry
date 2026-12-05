import character.Character;
import character.Profession;
import combat.AttackResult;
import combat.CombatEngine;
import combat.ElementType;
import exception.GameRuleException;
import item.Armor;
import item.HealingPotion;
import item.Usable;
import item.Weapon;

public class GameApp {

    // 엔티티와 서비스의 분리 + 복습 과제

    /*

    1. 직업(character.Profession) 시스템의 정교화: enum 활용
    *   **파이터(Fighter):** 높은 체력과 스태미너, 묵직한 근접 공격력 보너스.
    *   **로그(Rogue):** 극도로 빠른 속도, 가벼운 무기 사용, 기습 치명타 보너스.
    *   **메이지(Mage):** 낮은 체력, 강력한 마나와 원소 주문 활용.

    public enum character.Profession {
    FIGHTER("전사", 1.3, 1.2, 0.8), // 체력계수 1.3, 힘계수 1.2, 속도계수 0.8
    ROGUE("도적", 0.9, 0.9, 1.5),   // 체력계수 0.9, 힘계수 0.9, 속도계수 1.5 (초고속)
    MAGE("마법사", 0.7, 0.6, 1.0);  // 체력계수 0.7, 힘계수 0.6, 속도계수 1.0 ...}

    2. 가방(character.Inventory)의 독립: 컴포넌트화

    캐릭터 안에 `List<item.Item>`을 대충 넣어두지 않고, **독립된 `character.Inventory` 클래스**로 캡슐화합니다.
    *   가방 크기 제한(예: 10칸)이 있습니다.
    *   가방이 꽉 찼는데 아이템을 주우려 하면 앞서 배운 `exception.GameRuleException(exception.ErrorCode.INVENTORY_FULL)`을 던집니다.
    *   아이템 꺼내기, 넣기, 목록 보기가 오직 가방 객체의 책임이 됩니다.

    3. 전투 전담 두뇌 `combat.CombatEngine`

    드디어 `character.Character`에서 지저분한 계산 공식을 전부 뜯어내어 **`combat.CombatEngine`**으로 이관합니다.
    이제 `character.Character`는 단지 **"내가 가진 스탯을 알려주는 게터"**와 **"순수 피해를 받아들이는 `applyDamage(int amount)`"**만 가지면 됩니다!

    ```java
    public class combat.CombatEngine {

        public static combat.AttackResult executeAttack(character.Character attacker, character.Character target) {
            // 1. 생존 여부 검증

            // 2. 스태미너 소모량 계산 및 검증

            // 3. 기력 차감

            // 4. [직업 보너스가 반영된 공격력 계산]

            // 5. 속성 상성 및 방어력 감쇄 계산

            // 6. [핵심] 캐릭터에게 순수 계산 결과만 적용!
            target.applyDamage(finalDamage);

            // 7. 영수증 반환
            return new combat.AttackResult(attacker.getName(), target.getName(), finalDamage, elementMultiplier, !target.isAlive());
        }
    }
    ```

### [오늘의 복습 실습 과제]

진정한 RPG 엔진의 뼈대를 직접 조립해 볼 시간입니다!

> #### [과제 요구사항]
>
> 1. **`exception.ErrorCode.java` 확장:**
>    *   `INVENTORY_FULL("인벤토리가 가득 찼습니다.")` 상수를 추가하세요.
>
> 2. **`character.Profession.java` 작성:**
>    *   위의 예시처럼 `FIGHTER`, `ROGUE`, `MAGE` 직업을 가진 Enum을 작성하세요.
>
> 3. **`character.Inventory.java` 작성:**
>    *   슬롯 제한(`capacity`)을 가지며, `addItem()`, `removeItem()`, `getItems()`를 제공하는 인벤토리 클래스를 작성하세요.
>
> 4. **`character.Character.java`의 혁신적 다이어트:**
>    *   필드에 `character.Profession profession`과 `character.Inventory inventory`를 추가하세요.
>    *   생성자에서 기본 스탯을 받을 때, 직업의 배율(`hpMultiplier`, `speedMultiplier`)을 곱해 실제 최대 체력과 속도를 결정하도록 변경해 보세요!
>    *   기존의 비대한 `takeDamage(...)`와 `attack(...)` 계산식을 과감히 걷어내고:
>        *   `public void applyDamage(int amount)`: 순수 데미지만 받아 HP를 깎고 사망 판정만 하는 단순한 메서드로 축소하세요.
>        *   `public void consumeStamina(int amount)`: 스태미너만 차감하는 단순 메서드를 만드세요.
>
> 5. **`combat.CombatEngine.java` 작성:**
>    *   위의 가이드 코드처럼 `executeAttack(character.Character attacker, character.Character target)`을 구현하세요.
>
> 6. **`GameApp.java` 실전 시나리오 테스트:**
>    *   [전사(Fighter)]와 [도적(Rogue)] 캐릭터를 생성합니다. (직업 배율에 의해 기본 스탯이 달라진 것을 확인!)
>    *   전사의 인벤토리에 포션과 여분의 무기를 몇 개 집어넣어 보고 가방 출력을 확인합니다.
>    *   `combat.CombatEngine.executeAttack(fighter, rogue)`를 실행하여, 독립된 엔진이 전투를 완벽하게 시뮬레이션하고 영수증을 뱉어내는지 확인하세요!

    */

    public static void main(String[] args) {

        // 복습 과제: 엔티티와 서비스의 분리

        System.out.println("==================================================");
        System.out.println("   위저드리 8 엔진 4단계: 직업, 가방, 전투엔진 종합 검증   ");
        System.out.println("==================================================\n");

        // [검증 1] 직업(character.Profession)에 따른 동적 스탯 배율 검증
        System.out.println("▶ [1] 직업별 스탯 보정치(Multiplier) 확인");
        // 기본 인자: 체력 100, 힘 20, 기력 100, 속도 10
        character.Character fighter = new Character("바바리안", Profession.FIGHTER,100, 20, 100, 10);
        character.Character rogue = new character.Character("어쌔신",Profession.ROGUE, 100, 20, 100, 10);

        System.out.println(fighter.getName() + " [" + fighter.getProfession().getDisplayName() + "] -> " +
                "HP: " + fighter.getMaxHp() + "(x1.3), 힘: " + fighter.getStrength() + "(x1.2), 속도: " + fighter.getSpeed() + "(x0.8)");
        System.out.println(rogue.getName() + " [" + rogue.getProfession().getDisplayName() + "] -> " +
                "HP: " + rogue.getMaxHp() + "(x0.9), 힘: " + rogue.getStrength() + "(x0.9), 속도: " + rogue.getSpeed() + "(x1.5)");
        System.out.println();

        // [검증 2] 독립된 인벤토리(character.Inventory) 시스템 및 용량 초과 예외 검증
        System.out.println("▶ [2] 인벤토리 아이템 수납 및 10칸 초과(INVENTORY_FULL) 검증");
        try {
            System.out.println(fighter.getName() + "의 가방에 아이템 11개 수납 시도...");
            for (int i = 1; i <= 11; i++) {
                fighter.getInventory().addItem(new HealingPotion("체력 물약 " + i, 1, 15, 20));
                System.out.println("-> [성공] 가방에 물약 " + i + "번 수납 완료 (현재 " + fighter.getInventory().getItems().size() + "/10)");
            }
        } catch (GameRuleException e) {
            System.out.println("✔ 안전망 작동: " + e.getMessage() + " (에러코드: " + e.getErrorCode() + ")");
        }
        System.out.println();

        // [검증 3] CombatEngine을 통한 전투 공방 시뮬레이션
        System.out.println("▶ [3] CombatEngine을 통한 전투 공방 시뮬레이션");
        Weapon fireAxe = new Weapon("화염 도끼", 15, 12, ElementType.FIRE);
        Armor earthLeather = new Armor("대지의 가죽옷", 6, ElementType.EARTH);

        fighter.equipWeapon(fireAxe);
        rogue.equipArmor(earthLeather);

        try {
            System.out.println("\n[전투 발생] 바바리안이 어쌔신을 공격합니다!");
            // character.Character 내부 메서드가 아니라, 독립된 CombatEngine에 위임하여 계산!
            AttackResult result = CombatEngine.executeAttack(fighter, rogue);

            if (result.hasElementalAdvantage()) {
                System.out.println("★ 화염 속성이 대지 속성을 강타했습니다! (1.5배 피해)");
            }
            System.out.println("피해량: " + result.damage() + " 데미지!");
            System.out.println("어쌔신의 잔여 체력: " + rogue.getCurrentHp() + "/" + rogue.getMaxHp());
            System.out.println("바바리안의 잔여 기력: " + fighter.getCurrentStamina() + "/" + 100);

        } catch (GameRuleException e) {
            System.out.println("⚠️ 전투 에러: " + e.getMessage());
        }
        System.out.println();

        // [검증 4] 피격당한 도적의 물약 사용(다형성 useItem) 회복
        System.out.println("▶ [4] 다형성을 활용한 물약 사용 검증");
        Usable potion = new HealingPotion("특급 상처 치료제", 1, 150, 30);
        rogue.useItem(potion);

    }

}
