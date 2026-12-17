import character.Character;
import character.*;
import event.ConsoleLogListener;
import event.EventBus;
import gui.DungeonWindow;
import item.*;
import state.*;

import javax.swing.*;
import java.util.Scanner;

public class GameApp {

    // 아이템 클래스의 리팩토링 + 복습 과제

    /*

    디아블로 2 스타일 `item` 패키지 최종 골격

    이번 리팩토링에서는 앞서 짚었던 **3가지 수정 사항**과 **무게·가격·재질·무기군 구분**을 모두 반영합니다. 단, 앞서 약속했듯이 *랜덤성(Random)*과 *물리 피해 상성(베기/찌르기/둔기)*은 스코프가 과도하게 커지는 것을 막기 위해 이번 단계에서는 제외하고 결정론적(Deterministic) 모델로 깔끔하게 닫겠습니다.

    #### 새롭게 추가 및 보강되는 축(Axis)
    1. **`ArmorType` (방어구 부위) + `ArmorMaterial` (방어구 재질: 천/가죽/사슬/판금):**
       * 부위마다 기본 무게(`baseWeight`)를 두고, 재질마다 무게 배율(`weightMultiplier`)과 가치 배율(`valueMultiplier`)을 곱해 현실적인 무게와 가격을 산출합니다!
    2. **`WeaponCategory` (무기 군: 단검/검/둔기/도끼/지팡이) + `WeaponGrip` (한손/양손):**
       * 무기 종류별 기본 무게에 양손 무기 여부(`x 1.8배`)를 반영하여 단검(1kg)과 양손 도끼(10kg)의 체급 차이를 구현합니다!
    3. **생성자 오버로딩 (정식 생성자 vs 스마트 간편 생성자):**
       * **정식 생성자:** `weight`와 `goldValue`를 직접 입력받음 (향후 `ItemFactory`와 세이브/로드용).
       * **간편 생성자:** 부위/재질/성능 공식을 이용해 무게와 골드 가치를 자동 계산한 뒤 정식 생성자(`this(...)`)로 위임!

    ---

    ### [참고 코드 가이드] 재질과 부위의 산출 공식 예시

    #### ① `src/item/ArmorMaterial.java` (신규 Enum)
    ```java
    package item;

    public enum ArmorMaterial {
        CLOTH("천/누더기", 0.3, 0.5),
        LEATHER("가죽", 0.6, 1.0),
        CHAIN("사슬", 1.1, 1.6),
        PLATE("판금", 1.8, 2.5);

        private final String displayName;
        private final double weightMultiplier;
        private final double valueMultiplier;

        ArmorMaterial(String displayName, double weightMultiplier, double valueMultiplier) {
            this.displayName = displayName;
            this.weightMultiplier = weightMultiplier;
            this.valueMultiplier = valueMultiplier;
        }

        public String getDisplayName() { return displayName; }
        public double getWeightMultiplier() { return weightMultiplier; }
        public double getValueMultiplier() { return valueMultiplier; }
    }
    ```

    #### ② `src/item/WeaponCategory.java` (신규 Enum)
    ```java
    package item;

    public enum WeaponCategory {
        DAGGER("단검", 1),
        STAFF("지팡이", 3),
        SWORD("검", 4),
        MACE("둔기", 5),
        AXE("도끼", 6);

        private final String displayName;
        private final int baseWeight;

        WeaponCategory(String displayName, int baseWeight) {
            this.displayName = displayName;
            this.baseWeight = baseWeight;
        }

        public String getDisplayName() { return displayName; }
        public int getBaseWeight() { return baseWeight; }
    }
    ```

    ---

    ### [오늘의 리팩토링 실습 과제] `src/item/` 패키지 완성

    > #### [과제 요구사항]
    >
    > **1. 기존 3곳의 잔손질 마무리:**
    > * **`Accessory.java`:** `for-each` 반복문을 사용해 `RING_1`, `RING_2` 슬롯이 모두 `allowedSlots`에 들어가도록 수정하고, `getAccessoryType()` 게터 추가.
    > * **`WeaponGrip.java`:** `private final String displayName;` 필드와 `getDisplayName()` 게터 추가.
    > * **`Weapon.java`:** `TWO_HANDED` 비교문도 `==` 연산자로 통일.
    >
    > **2. 재질 및 무기군 Enum 추가 & 부위 Enum 보강:**
    > * **`ArmorMaterial.java`** 및 **`WeaponCategory.java`**를 위 가이드처럼 작성하세요.
    > * **`ArmorType.java`:** 각 부위마다 `int baseWeight` 필드를 추가하세요.
    >   * 예: `HELMET(..., 3)`, `CHEST(..., 10)`, `GLOVES(..., 2)`, `BELT(..., 2)`, `BOOTS(..., 3)`, `SHIELD(..., 6)`.
    >
    > **3. 다중 생성자 오버로딩 적용 (`Weapon`, `Armor`, `Accessory`):**
    > * **`Weapon.java`:**
    >   * 필드 `WeaponCategory category` 추가.
    >   * **정식 생성자:** `(name, weight, goldValue, category, grip, bonusDamage, staminaCost, element)`
    >   * **간편 생성자:** `(name, category, grip, bonusDamage, staminaCost, element)` ➔ 무게는 `(int) Math.max(1, category.getBaseWeight() * (grip == WeaponGrip.TWO_HANDED ? 1.8 : 1.0))`, 가격은 `50 + (bonusDamage * 20) + (element != ElementType.NORMAL ? 100 : 0)` 공식으로 계산해 정식 생성자 호출!
    >   * **최소 호환 생성자:** `(name, bonusDamage, staminaCost)` ➔ `SWORD`, `ONE_HANDED`, `NORMAL` 기본값으로 위임.
    > * **`Armor.java`:**
    >   * 필드 `ArmorMaterial material` 추가 (기존 `defenseValue` 필드는 그대로 유지!).
    >   * **정식 생성자:** `(name, weight, goldValue, armorType, material, defenseValue, element)`
    >   * **간편 생성자:** `(name, armorType, material, defenseValue, element)` ➔ 무게는 `(int) Math.max(1, armorType.getBaseWeight() * material.getWeightMultiplier())`, 가격은 `(int) ((30 + defenseValue * 15) * material.getValueMultiplier()) + (element != ElementType.NORMAL ? 100 : 0)`로 계산해 정식 생성자 호출!
    >   * **최소 호환 생성자:** `(name, defenseValue)` ➔ `CHEST`, `LEATHER`, `NORMAL` 기본값으로 위임.
    > * **`Accessory.java`:**
    >   * **정식 생성자:** `(name, weight, goldValue, accessoryType)`
    >   * **간편 생성자:** `(name, accessoryType)` ➔ 무게 `1`, 가격(`RING`이면 150, `NECKLACE`면 200)으로 정식 생성자 호출!
    >
    > **4. 아이템 검증용 출력 (`toString()` 오버라이드 또는 임시 테스트):**
    > * 각 장비 클래스(또는 `ItemTest.java` 임시 `main` 메서드)에서 아래 4가지 아이템을 생성해 **이름, 무게, 가격, 허용 슬롯, 다중 스탯 옵션**이 현실감 있게 찍히는지 확인해 보세요!
    >   * `누더기 튜닉` (`CHEST`, `CLOTH`, 방어 2)
    >   * `판금 풀 플레이트` (`CHEST`, `PLATE`, 방어 18, `+MAX_HP 30`)
    >   * `양손 전투 도끼` (`AXE`, `TWO_HANDED`, 공격 24, 기력 15, `FIRE`)
    >   * `거인의 반지` (`RING`, `+STRENGTH 5`, `+MAX_STAMINA 20`)

    */

    public static void main(String[] args) {

        // 복습 과제: 아이템 클래스의 리팩토링 -> 콘솔 테스트는 item\ItemTest.java에서 시행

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

        Item leatherHelm = new Armor("가죽 투구", ArmorType.HELMET, 3);
        Item ironHelm = new Armor("강철 투구", ArmorType.HELMET, 7);
        Item plateArmor = new Armor("판금 갑옷", ArmorType.CHEST, 10);

        warrior.getInventory().addItem(leatherHelm);
        warrior.getInventory().addItem(ironHelm);
        warrior.getInventory().addItem(plateArmor);

        System.out.println("현재 전사의 가방 아이템 목록: " + warrior.getInventory().getItems());
        System.out.println(warrior.getName() + "이(가) 다음의 아이템을 장착하려고 합니다: " + leatherHelm.getName() + ", " + plateArmor.getName());
        warrior.equipFromInventory((Equippable) leatherHelm);
        warrior.equipFromInventory((Equippable) plateArmor);
        System.out.println("현재 전사의 가방 아이템 목록: " + warrior.getInventory().getItems());
        System.out.println(warrior.getName() + "의 방어력(기대 수치 13): " + warrior.getEquipment().getTotalDefense());
        System.out.println(warrior.getName() + "이(가) 다음의 아이템을 장착하려고 합니다: " + ironHelm.getName());
        warrior.equipFromInventory((Equippable) ironHelm);
        System.out.println(warrior.getName() + "의 방어력(기대 수치 17): " + warrior.getEquipment().getTotalDefense());
        System.out.println("현재 전사의 가방 아이템 목록: " + warrior.getInventory().getItems());

        // 2. 게임 컨텍스트 생성 (탐험 상태로 시작)
        GameContext game = new GameContext(myParty, new ExplorationState());

        // SwingUtilities.invokeLater(() -> new DungeonWindow(game));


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
