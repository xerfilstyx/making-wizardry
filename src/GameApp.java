public class GameApp {

    /*
    상속의 함정과 컴포지션 복습 과제
    1. **방어구(Armor) 컴포지션 추가:**
    *   `Armor` 클래스를 만드세요. 필드로 `String name`, `int defenseValue`(데미지 감소량)를 갖습니다.
    *   `Character` 클래스에 `private Armor equippedArmor;`를 추가하고, `equipArmor(Armor armor)` 메서드를 만드세요.
    *   (팁: 이미 장착 중인 장비가 있다면 "[기존 장비]를 벗고 [새 장비]를 장착했습니다" 같은 안내를 띄워주면 더욱 좋습니다!)*
    2. `attack(Character target)` 메서드 수정:
    *   타겟의 `null` 체크 및 공격자 생존 여부 체크.
    *   무기 착용 여부에 따른 스태미너 소모량 계산 및 차감.
     *   총 데미지(`strength + weapon.getBonusDamage()`)를 계산하여 `target.takeDamage(...)` 호출.
     *   `takeDamage(int damage)` 메서드 수정:
      *   방어구를 입고 있다면 들어온 `damage`에서 `armor.getDefenseValue()`를 차감.
      *   **경계값 처리:** 방어 후 최종 데미지가 0 이하가 될 경우, 최소 피해량을 `1`로 고정(Clamping)하거나 방어 성공 메시지 처리.
    3. **`GameApp`에서 시나리오 테스트:**
    *   파이터에게 강력한 대검(`Claymore`: 공격력 25, 소모 스태미너 15)을 쥐어줍니다.
    *   고블린에게 튼튼한 방패나 가죽 갑옷(`LeatherArmor`: 방어력 5)을 입혀봅니다.
    *   공격 시 방어구에 의해 데미지가 줄어드는지 콘솔 출력으로 확인해 보세요.
     */

    public static void main(String[] args) {

        // 파이터는 클레이모어를 장착, 고블린에게 가죽 갑옷 장착
        // 파이터가 고블린을 공격할 때 의도한 대로 동작하는지 확인
        Character fighter = new Character("파이터", 100, 15, 100);
        Character goblin = new Character("고블린", 30, 2, 50);

        Weapon claymore = new Weapon("클레이모어", 20, 15);
        Armor leatherArmor = new Armor("가죽 갑옷", 8);

        fighter.equipWeapon(claymore);
        goblin.equipArmor(leatherArmor);

        fighter.attack(goblin);

    }

    // 헬퍼 메서드

}
