public class GameApp {

    // 다형성 개념과 필요성

    /*
    1. 왜 필요한가: 각각의 아이템 사용에 관하여 개별 처리한다면 'switch-case' 지옥이나 조건문 덩어리 -> "사용할 수 있는 것(Usable)"으로 처리. 캐릭터는 아이템의 종류나 특성을 몰라도, 스스로를 사용해라 "(item.use(this))"라고 명령만 내리면 된다. '다이나믹 디스패치(Dynamic Dispatch)'라고도 부르는 개념.

    2. 추상 클래스와 인터페이스의 차이: 
    | 구분 | 추상 클래스 (`abstract class`) | 인터페이스 (`interface`) |
    | :--- | :--- | :--- |
    | **철학적 의미** | **"~의 일종이다 (is-a)"** (정체성, 혈통) | **"~를 할 수 있다 (can-do)"** (능력, 자격) |
    | **주요 목적** | 공통된 상태(필드)와 코드의 재사용 | 행동에 대한 엄격한 '규약(계약)' 선언 |
    | **자바의 제약** | 단일 상속만 가능 (부모는 하나) | **다중 구현 가능** (자격증은 수십 개 취득 가능) |
    | **RPG 예시** | `Item` (이름, 무게, 가치, 내구도 보유) | `Usable`(사용 가능), `Sellable`(판매 가능) |

    예컨대 물약이라면, 그 정체성은 아이템이지만(Potion extends (abstract class) Item), 사용 가능(usable)하면서 판매 가능(sellable)하므로 이들 "기능"을 인터페이스로 구현한다. (implements Usable, Sellable)

    > #### [과제 요구사항]
>
> 1. **기반 구조 작성:**
>    *   위의 `Item.java` (추상 클래스)와 `Usable.java` (인터페이스)를 작성하세요.
> 2. **두 종류의 소모품 아이템 구현:**
>    *   `HealingPotion.java`: `Item`을 상속받고 `Usable`을 구현. 사용 시 유저의 체력을 `healAmount`만큼 회복.
>    *   `StaminaPotion.java`: `Item`을 상속받고 `Usable`을 구현. 사용 시 유저의 스태미너를 회복시키는 `recoverStamina(int amount)` 메서드를 호출하도록 구현.
> 3. **`Character.java` 확장:**
>    *   스태미너를 회복시키는 `recoverStamina(int amount)` 메서드를 추가하세요. (최대 스태미너를 넘지 않도록 보정 필수!)
>    *   아이템을 사용하는 `useItem(Usable item)` 메서드를 추가하세요.
> 4. **`GameApp.java` 검증 시나리오:**
>    *   파이터가 적을 공격하여 스태미너와 체력이 모두 깎인 상태를 만듭니다.
>    *   파이터에게 `HealingPotion`과 `StaminaPotion`을 각각 사용해 봅니다.
>    *   **핵심:** `useItem`이라는 동일한 메서드 하나로 두 개의 전혀 다른 아이템(체력 회복 vs 스태미너 회복)이 완벽히 작동하는지 확인하세요.

    */

    public static void main(String[] args) {

        Character fighter = new Character("파이터", 100, 15, 100);
        Character goblin = new Character("고블린", 30, 2, 50);

        // [복습 과제] 파이터가 고블린을 공격한 뒤, 스태미너 물약을 사용하여 회복하는지를 확인, 이후 고블린이 체력 회복 물약을 사용하여 회복하는지를 확인
        Weapon claymore = new Weapon("클레이모어", 20, 20);
        Armor leatherArmor = new Armor("가죽 갑옷", 8);
        Usable staminaPotion = new StaminaPotion("스태미너 물약", 1, 10, 10);
        Usable healingPotion = new HealingPotion("체력 회복 물약", 1, 20,15);

        fighter.equipWeapon(claymore);
        goblin.equipArmor(leatherArmor);

        // 파이터가 고블린을 공격
        fighter.attack(goblin);
        // 스태미너 회복
        fighter.useItem(staminaPotion);
        // 고블린이 체력 회복
        goblin.useItem(healingPotion);

    }

    // 헬퍼 메서드

}
