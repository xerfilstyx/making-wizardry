public class GameApp {

    // 다형성 개념과 필요성

    /*
    1. 왜 필요한가: 'switch-case' 지옥이나 조건문 덩어리 -> "사용할 수 있는 것(Usable)"으로 처리. 캐릭터는 아이템의 종류나 특성을 몰라도, 스스로를 사용해라 "(item.use(this))"라고 명령만 내리면 된다. '다이나믹 디스패치(Dynamic Dispatch)'라고도 부르는 개념.

    2. 추상 클래스와 인터페이스의 차이: 
    | 구분 | 추상 클래스 (`abstract class`) | 인터페이스 (`interface`) |
    | :--- | :--- | :--- |
    | **철학적 의미** | **"~의 일종이다 (is-a)"** (정체성, 혈통) | **"~를 할 수 있다 (can-do)"** (능력, 자격) |
    | **주요 목적** | 공통된 상태(필드)와 코드의 재사용 | 행동에 대한 엄격한 '규약(계약)' 선언 |
    | **자바의 제약** | 단일 상속만 가능 (부모는 하나) | **다중 구현 가능** (자격증은 수십 개 취득 가능) |
    | **RPG 예시** | `Item` (이름, 무게, 가치, 내구도 보유) | `Usable`(사용 가능), `Sellable`(판매 가능) |

    예컨대 물약이라면, 그 정체성은 아이템이지만(Potion extends (abstract class) Item), 사용 가능(usable)하면서 판매 가능(sellable)하므로 이들 "기능"을 인터페이스로 구현한다. (implements Usable, Sellable)
    */

    public static void main(String[] args) {

        // 파이터는 클레이모어를 장착, 고블린에게 가죽 갑옷 장착
        // 파이터가 고블린을 공격할 때 의도한 대로 동작하는지 확인
        Character fighter = new Character("파이터", 100, 15, 100);
        Character goblin = new Character("고블린", 50, 2, 50);

        Weapon claymore = new Weapon("클레이모어", 20, 15);
        Armor leatherArmor = new Armor("가죽 갑옷", 8);

        fighter.equipWeapon(claymore);
        goblin.equipArmor(leatherArmor);

        fighter.attack(goblin);

        // [시나리오 1: 맨손 공격 테스트]
        Character monk = new Character("수도사", 80, 10, 50); // 무기 없음
        monk.attack(goblin); // 맨손 공격 시 스태미너 5 소모 및 기본 힘 10만 적용되는지 확인

        // [시나리오 2: 무기 교체 테스트]
        Weapon dagger = new Weapon("단검", 5, 5);
        fighter.equipWeapon(dagger); // 클레이모어(20/15)에서 단검(5/5)으로 교체 후 스탯 정상 변동 확인

        // [시나리오 3: 절대 방어 (데미지 경감 및 1뎀 보정) 테스트]
        Armor dragonArmor = new Armor("드래곤 아머", 999);
        goblin.equipArmor(dragonArmor);
        fighter.attack(goblin); // 35 데미지가 들어와도 방어력 999 때문에 '최소 데미지 1'만 들어가는지 확인

        // [시나리오 4: 스태미너 바닥 시 공격 불발 테스트]
        // 스태미너가 무기 요구치보다 적을 때 공격이 안전하게 차단되는지 확인

    }

    // 헬퍼 메서드

}
