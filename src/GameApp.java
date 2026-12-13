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

    // 장비 컴포넌트 분리와 맵 컬렉션의 실전 활용 + 복습 과제 2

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

    2. 추가 논점

    ### [논점 1] "인터페이스의 디폴트 메서드로 `getSlotType()`의 중복을 없앨 수 있는가?"

    질문자님의 문제의식:
    > *"착용 가능하다면 어딘가에는 반드시 슬롯이 할당되어야 하는데, 하위 클래스마다 일일이 `getSlotType()`을 구현하는 것은 불필요한 반복이다. 인터페이스의 `default` 메서드를 쓸 수 없을까?"*

    결론부터 말씀드리면, **인터페이스의 `default` 메서드만으로는 이 문제를 해결할 수 없습니다.**
    2단계에서 우리가 나누었던 대화를 떠올려 보시면 그 이유가 즉각 드러납니다:

    *   **인터페이스는 인스턴스 필드(상태)를 가질 수 없습니다.**
    *   만약 `Equippable` 인터페이스에 `default SlotType getSlotType()`을 만든다면, 그 안에 변수(`this.slotType`)를 저장할 수 없기 때문에 오직 고정된 상수(예: `return SlotType.MAIN_HAND;`)만 반환할 수 있습니다.
    *   그러면 `Armor`가 투구(`HEAD`)인지, 장갑(`HANDS`)인지, 부츠(`FEET`)인지 구분해서 돌려줄 방법이 막힙니다.

    #### 베테랑의 해결책: "중간 추상 클래스 (`EquipmentItem`) 도입"
    이때 등장하는 자바 객체지향의 정석 패턴이 바로 **골격 구현(Skeletal Implementation) — 즉, 인터페이스와 구체 클래스 사이에 '추상 클래스'를 하나 더 세우는 것**입니다!

    ```text
    [abstract class Item] (모든 아이템의 뿌리: name, weight, goldValue)
          ├── HealingPotion, StaminaPotion (implements Usable)
          └── [abstract class EquipmentItem extends Item implements Equippable]  ◀── 신설!
                 │  (여기에 'slotType' 필드를 선언하고 getSlotType()을 딱 1번만 구현!)
                 ├── Weapon (공격력, 스태미너 소모, 원소 속성 보유)
                 ├── Armor  (방어력, 원소 속성 보유)
                 └── Accessory (추후 반지/목걸이용 스탯 보너스 보유)
    ```

    ### [논점 2] `Weapon`/`Armor` 클래스와 디아블로 2식 `SlotType`의 정합성 문제

    여기서 2가지 매우 중요한 설계 질문이 생깁니다:

    #### ① "투구, 갑옷, 장갑, 신발마다 클래스를 따로 만들어야 하나요?"
    **절대 아닙니다!** 질문자님이 걱정하신 대로 그렇게 하면 `Helmet`, `Gloves`, `Boots`, `Belt`, `BodyArmor` 같은 **클래스 폭발(Class Explosion)**이 일어납니다.
    *   투구든 갑옷이든 장갑이든 신발이든, 본질적으로 **"방어력(`defenseValue`)과 속성(`element`)을 제공한다"**는 데이터 구조가 100% 똑같습니다!
    *   따라서 **`Armor` 클래스는 단 하나만 유지**하고, 생성할 때 `SlotType`만 다르게 꽂아주면 됩니다:
        *   `new Armor("강철 투구", 5, SlotType.HEAD)`
        *   `new Armor("가죽 장갑", 2, SlotType.HANDS)`
        *   `new Armor("판금 갑옷", 12, SlotType.TORSO)`
    *   참고로 **방패(Shield)** 역시 방어력과 속성을 제공하는 방어구의 일종이므로 `new Armor("카이트 실드", 6, SlotType.OFF_HAND)`로 완벽히 수용됩니다!

    #### ② "디아블로 2의 숨겨진 함정: 반지(`RING_1`, `RING_2`)와 쌍수 무기(`MAIN_HAND`, `OFF_HAND`)!"
    질문자님이 만드신 `SlotType`을 자세히 들여다보면, 현실 세계의 아주 기묘한 모순이 하나 발견됩니다:

    > *"이 반지는 왼손 약지(`RING_1`) 전용 반지이고, 오른손 약지(`RING_2`)에는 못 끼우나요?"*
    > *"단검은 주 무기(`MAIN_HAND`)에도 들 수 있고, 보조 무기(`OFF_HAND`)에도 들 수 있지 않나요?"*

    만약 아이템이 `SlotType`을 **딱 1개만** 들고 있으면(`private SlotType slotType`), `"오른손 반지"`와 `"왼손 반지"`를 따로 구분해야 하는 우스꽝스러운 상황이 벌어집니다.

    #### 20년 차 아키텍트의 깔끔한 해법: "단일 슬롯" 대신 "장착 가능 슬롯 집합 (`Set<SlotType>`)"!
    우리가 3단계에서 배웠던 **`Set` 자료구조(특히 Enum 전용 초고속 `EnumSet`)**가 바로 여기서 빛을 발합니다!

    아이템은 자신이 "어느 슬롯에 들어갈 수 있는가?"를 **`Set<SlotType> allowedSlots`**로 들고 있게 만듭니다:
    *   **투구 (`Armor`):** `EnumSet.of(SlotType.HEAD)` (머리 슬롯에만 장착 가능)
    *   **양손 대검 (`Weapon`):** `EnumSet.of(SlotType.MAIN_HAND)` (주무기 슬롯에만 장착 가능)
    *   **단검 (`Weapon`):** `EnumSet.of(SlotType.MAIN_HAND, SlotType.OFF_HAND)` (주무기, 보조무기 양쪽 다 장착 가능!)
    *   **반지 (`Accessory`):** `EnumSet.of(SlotType.RING_1, SlotType.RING_2)` (반지 1, 반지 2 아무 곳에나 장착 가능!)

    그리고 `Equippable` 인터페이스는 이렇게 물어보면 됩니다:
    ```java
    public interface Equippable {
        Set<SlotType> getAllowedSlots(); // "네가 들어갈 수 있는 슬롯 목록을 줘봐"

        // [여기서 디폴트 메서드 활용!] 특정 슬롯에 낄 수 있는지 판정하는 공통 로직!
        default boolean canEquipIn(SlotType slot) {
            return getAllowedSlots().contains(slot);
        }
    }
    ```
    질문자님이 아까 언급하셨던 **인터페이스의 `default` 메서드**가 바로 이런 곳에 기가 막히게 쓰이는 것입니다!

    ---

    ### [제안] `item` 패키지 최종 리팩토링 청사진

    당분간 `item` 패키지에 집중하기로 했으니, 위 논의를 종합한 **`item` 패키지 설계 청사진**을 확인해 보십시오:

    ```text
    src/item/
     ├── SlotType.java       (Enum: 질문자님이 설계하신 디아블로2 스타일 10개 부위)
     ├── Item.java           (Abstract: name, weight, goldValue)
     ├── Usable.java         (Interface: void use(Character user))
     ├── Equippable.java     (Interface: Set<SlotType> getAllowedSlots() + default canEquipIn())
     ├── EquipmentItem.java  (Abstract extends Item implements Equippable: allowedSlots 보관!)
     ├── Weapon.java         (extends EquipmentItem: bonusDamage, staminaCost, element)
     ├── Armor.java          (extends EquipmentItem: defenseValue, element)
     ├── Accessory.java      (extends EquipmentItem: bonusStrength, bonusMaxHp, bonusSpeed 등 - 목걸이/반지용!)
     ├── HealingPotion.java  (extends Item implements Usable)
     └── StaminaPotion.java  (extends Item implements Usable)
    ```

    > #### [추가 과제 요구사항 (`src/item/` 내부만 작업)]
    > 1. `SlotType.java`: 작성하신 디아블로 2 스타일 10개 슬롯 유지.
    > 2. `WeaponGrip.java` (Enum): `ONE_HANDED("한손 무기")`, `TWO_HANDED("양손 무기")` 구현.
    > 3. `Equippable.java` (Interface):
    >    *   `Set<SlotType> getAllowedSlots();` 선언.
    >    *   `default boolean canEquipIn(SlotType slot) { return getAllowedSlots().contains(slot); }` 구현.
    > 4. `EquipmentItem.java` (Abstract Class):
    >    *   `extends Item implements Equippable`
    >    *   `private final Set<SlotType> allowedSlots;` 필드 선언 및 `Collections.unmodifiableSet(allowedSlots)`를 반환하는 `getAllowedSlots()` **단 한 번 구현!**
    > 5. `Weapon.java`:
    >    *   `extends EquipmentItem`
    >    *   필드: `bonusDamage`, `staminaCost`, `element`, `WeaponGrip grip`.
    >    *   생성자: `WeaponGrip`이 `ONE_HANDED`면 `EnumSet.of(SlotType.MAIN_HAND, SlotType.OFF_HAND)`를, `TWO_HANDED`면 `EnumSet.of(SlotType.MAIN_HAND)`를 부모 생성자(`super`)에 넘겨 자동 설정! *(기존 코드 호환용 오버로딩 생성자도 `ONE_HANDED` 기본값으로 유지해 두시면 편리합니다.)*
    > 6. `Armor.java`:
    >    *   `extends EquipmentItem`
    >    *   생성자에서 `SlotType`을 인자로 받아 `EnumSet.of(slotType)`으로 부모에 전달 (기본 생성자 오버로딩은 `SlotType.TORSO`).
    > 7. `Accessory.java`:
    >    *   `extends EquipmentItem`
    >    *   장신구 보너스 스탯(`bonusHp`, `bonusStrength`, `bonusSpeed` 등)과 허용 슬롯(반지면 `EnumSet.of(RING_1, RING_2)`, 목걸이면 `EnumSet.of(NECK)`)을 갖도록 자유롭게 설계해 보세요!

    */

    public static void main(String[] args) {

        // 복습 과제: 장비 컴포넌트 분리와 맵 컬렉션의 실전 활용 두 번째(일부 에러 부분은 건드리지 않음)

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
        Item plateArmor = new Armor("판금 갑옷", 10, SlotType.TORSO);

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
