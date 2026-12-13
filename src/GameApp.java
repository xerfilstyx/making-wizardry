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

    // 장비 컴포넌트 분리와 맵 컬렉션의 실전 활용 + 복습 과제

    /*

    1. 장비(`Equipment`) 컴포넌트 분리와 맵(`Map`) 컬렉션의 실전 활용

    **매우 중요한 아키텍처 결함 2가지** -> "무기(`Weapon`)와 갑옷(`Armor`)이 아이템(`Item`)이 아니다?!" 부분, `Character`의 장비 슬롯 하드코딩 부분 해결을 위한 리팩토링의 필요성이 존재!

    이 두 가지 문제를 한 번에 해결하며, 우리가 3단계에서 개념만 훑었던 **`Map<Key, Value>` 자료구조**까지 실전으로 완벽하게 복습해 보겠습니다!

    #### 1. 모든 장비의 통합: `Item` 상속 + `Equippable` 인터페이스
    *   `Weapon`과 `Armor`가 모두 **`extends Item implements Equippable`**을 선언합니다.
    *   이제 검, 도끼, 투구, 갑옷 모두 당당하게 `Item`의 일원이 되어 가방(`Inventory`)에 들어갈 수 있습니다!
    *   `SlotType` Enum을 정의합니다: `MAIN_HAND`(주무기), `HEAD`(머리), `BODY`(몸통), `ACCESSORY`(장신구).
    *   `Equippable` 인터페이스는 **`SlotType getSlotType();`** 메서드 하나를 강제합니다. ("너는 몸의 어느 부위에 끼우는 장비니?")

    #### 2. `Equipment` 컴포넌트와 `EnumMap<SlotType, Equippable>`
    캐릭터의 몸에 걸치는 모든 장비를 전담 관리하는 **`Equipment` 클래스**를 `character` 패키지에 신설합니다.

    ```java
    package character;

    import item.Equippable;
    import item.SlotType;
    import java.util.EnumMap;
    import java.util.Map;

    public class Equipment {
        // [자료구조 복습] 키(Key)가 Enum일 때 세상에서 가장 빠른 성능을 내는 Map 구현체: EnumMap!
        private final Map<SlotType, Equippable> slots = new EnumMap<>(SlotType.class);

        // 장비를 해당 슬롯에 장착하고, 만약 기존에 끼고 있던 장비가 있었다면 빼서 반환(Return)!
        public Equippable equip(Equippable item) {
            SlotType slot = item.getSlotType();
            Equippable previous = slots.get(slot); // 기존 장비 확인 (없으면 null)
            slots.put(slot, item);                 // 새 장비 덮어쓰기
            return previous;                       // 기존 장비 돌려주기 (가방에 도로 넣어야 하므로!)
        }

        public Equippable getEquipped(SlotType slot) {
            return slots.get(slot);
        }
        // ... 전체 방어력 합산 메서드 등 ...
    }
    ```
    *   **`EnumMap` 팁:** 일반 `HashMap` 대신 키(Key)가 `Enum`일 때 `EnumMap`을 쓰면, 내부적으로 해시 계산 없이 **배열 인덱스**로 바로 꽂히기 때문에 메모리를 거의 쓰지 않고 속도가 극도로 빠릅니다. 현업 자바 고수들이 즐겨 쓰는 고급 테크닉입니다.

    #### 3. 가방(`Inventory`) ↔ 장비창(`Equipment`)의 완벽한 순환 스왑
    이제 `Character`는 `equippedWeapon`, `equippedArmor` 필드를 싹 지우고, 오직 `private final Equipment equipment;`만 가집니다.

    캐릭터가 가방에서 장비를 꺼내 입는 메서드(`equipFromInventory`)의 흐름은 현실 세계의 인간 행동과 완벽히 똑같아집니다:
    1.  가방에서 새 장비(예: 강철 투구)를 꺼낸다 (`inventory.removeItem`).
    2.  장비창의 머리(`HEAD`) 슬롯에 끼운다 (`equipment.equip`).
    3.  만약 기존에 쓰고 있던 가죽 투구가 벗겨져 나왔다면? ➔ **자동으로 가방(`inventory.addItem`)에 다시 집어넣는다!**

    ---

> #### [과제 요구사항]
>
> 1. **`item` 패키지 통합 및 확장:**
>    *   `src/item/SlotType.java` (Enum): `MAIN_HAND("주무기")`, `HEAD("투구")`, `BODY("갑옷")` 추가.
>    *   `src/item/Equippable.java` (Interface): `SlotType getSlotType();` 선언.
>    *   **`Weapon.java` 수정:** `extends Item implements Equippable` 추가. `getSlotType()`은 `SlotType.MAIN_HAND` 반환. *(기존 3개/4개 인자 생성자들이 깨지지 않도록 내부에서 `super(name, 2, 100)` 호출로 하위 호환성 유지!)*
>    *   **`Armor.java` 수정:** `extends Item implements Equippable` 추가. 필드 `private SlotType slotType;` 추가 (생성자에서 투구인지 갑옷인지 지정, 미지정 시 기본 `SlotType.BODY`로 오버로딩).
>
> 2. **`src/character/Equipment.java` 신규 작성:**
>    *   `Map<SlotType, Equippable> slots = new EnumMap<>(SlotType.class);` 보유.
>    *   `public Equippable equip(Equippable item)`: 슬롯에 장착 후 기존 장비 반환.
>    *   `public Weapon getMainWeapon()`: `MAIN_HAND` 슬롯에 무기가 있으면 `Weapon`으로 반환 (없으면 `null`).
>    *   `public int getTotalDefense()`: `slots.values()`를 순회하면서 `Armor` 타입인 모든 장비의 방어력을 합산해 반환! *(투구 + 갑옷 방어력 합산!)*
>    *   `public ElementType getDefenseElement()`: `BODY` 슬롯의 방어구 속성을 반환 (없으면 `ElementType.NORMAL`).
>
> 3. **`Character.java` 리팩토링 (장비 슬롯 다이어트 & 인벤토리 연동):**
>    *   기존 `equippedWeapon`, `equippedArmor` 필드와 `equipWeapon()`, `equipArmor()` 메서드를 제거하고, `private final Equipment equipment = new Equipment();`를 도입하세요!
>    *   `public void equip(Equippable item)` (직접 장착 - 몬스터 팩토리 등에서 사용) 및 `public void equipFromInventory(Equippable item)` (가방에서 꺼내 장착하고 기존 장비는 가방으로 되돌리는 메서드)을 구현해 보세요.
>    *   `getEquipment()` 게터 추가.
>
> 4. **`CombatEngine.java` 및 `MonsterFactory.java` 연동 수정:**
>    *   `CombatEngine`: `attacker.getEquipment().getMainWeapon()`, `target.getEquipment().getTotalDefense()`, `target.getEquipment().getDefenseElement()`를 사용하도록 교체하세요.
>    *   `MonsterFactory`: `monster.equip(...)` 호출로 교체하세요.
>
> 5. **테스트 시나리오 (`main` 또는 임시 테스트):**
>    *   전사 가방에 `[가죽 투구(방어 3)]`, `[강철 투구(방어 7)]`, `[판금 갑옷(방어 10)]`을 넣습니다.
>    *   가방에서 `가죽 투구`와 `판금 갑옷`을 장착하고 총 방어력이 `13`이 되는지 확인합니다.
>    *   이어서 가방의 `강철 투구`로 갈아 끼웠을 때, 가방 속 내용물을 출력해 보면 **`강철 투구`는 가방에서 사라지고, 벗겨진 `가죽 투구`가 가방 안으로 다시 들어와 있는지** 확인하세요!

    */

    public static void main(String[] args) {

        // 복습 과제: 장비 컴포넌트 분리와 맵 컬렉션의 실전 활용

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

        Item leatherHelm = new Armor("가죽 투구", 3, SlotType.HEAD);
        Item ironHelm = new Armor("강철 투구", 7, SlotType.HEAD);
        Item plateArmor = new Armor("판금 갑옷", 10, SlotType.BODY);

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
