public class GameApp {

    // DTO 개념과 자바의 레코드 + 복습 과제

    /*

    1. DTO(Data Transfer Object): **"게임 로직(수치 계산)과 표현(화면 출력/UI)은 철저히 분리되어야 한다."** -> 공격의 결과 데이터를 담은 불변의 영수증(DTO)이 필요

    2. 자바 record

    최신 자바(Java 16부터 정식 도입)에서는 **`record`**라는 혁명적인 문법이 등장했습니다.

    // [현대 자바의 Record: 단 한 줄!]
    public record AttackResult(String attackerName, String targetName, int damage, double multiplier, boolean isTargetKilled) {}

    이 단 한 줄만 선언하면 자바 컴파일러가 알아서:
    1.  모든 필드를 **`private final`**(수정 불가능한 불변 상태)로 만듭니다.
    2.  모든 값을 초기화하는 **생성자**를 자동으로 만듭니다.
    3.  데이터를 꺼내는 **게터 메서드**를 자동으로 만듭니다. (이름은 `damage()`처럼 필드명 그대로 쓰입니다.)
    4.  내용물이 같으면 같은 객체로 판정하는 **`equals()`와 `hashCode()`**, 그리고 콘솔에 예쁘게 찍히는 **`toString()`**을 자동으로 완성해 줍니다.

    > #### [과제 요구사항]
>
> 1. **`AttackResult.java` 작성:**
>    *   자바의 `record` 키워드를 사용하여 작성하세요.
>    *   포함할 데이터: `String attackerName`, `String targetName`, `int damageDealt`, `double multiplier`, `boolean isTargetKilled`.
>
> 2. **`Character.java` 수정:**
>    *   `takeDamage(...)`가 위에서 정의한 `AttackResult` 객체를 반환하도록 수정하세요. (내부의 `System.out.println` 출력문은 제거하거나 주석 처리)
>    *   `attack(Character target)` 메서드도 타겟의 `takeDamage`를 호출하고, 그 결과인 `AttackResult`를 **그대로 반환(`return`)**하도록 변경하세요. (만약 스태미너 부족 등으로 공격이 불발되면 `null`을 반환하거나 별도 처리)
>
> 3. **`GameApp.java` 검증 시나리오:**
>    *   파이터가 고블린을 공격하고, 돌려받은 `AttackResult` 영수증을 확인합니다.
>    *   `System.out.println(result);`를 찍어서 자바 레코드가 자동으로 만들어준 예쁜 문자열을 확인해 보세요.
>    *   영수증의 게터(`result.damageDealt()`, `result.isTargetKilled()`)를 이용해 전투 로그를 `GameApp`에서 직접 출력해 보세요.

    */

    public static void main(String[] args) {

        Character fighter = new Character("파이터", 100, 15, 100);
        Character goblinA = new Character("고블린 A", 30, 2, 50);
        Character goblinB = new Character("고블린 B", 30, 2, 50);

        Weapon burningSpear = new Weapon("불타오르는 창", 10, 7, ElementType.FIRE);
        Armor raggedEarthArmor = new Armor("대지의 누더기옷", 2, ElementType.EARTH);
        Armor iceDragonArmor = new Armor("빙룡의 갑옷", 999, ElementType.ICE);

        // 복습 과제

        // 파이터와 고블린 A, B의 장비 착용
        fighter.equipWeapon(burningSpear);
        goblinA.equipArmor(raggedEarthArmor);
        goblinB.equipArmor(iceDragonArmor);

        System.out.println("\n=== === === ===\n");

        // 파이터의 고블린 A 공격 후 DTO(AttackResult record)를 받아 처리
        AttackResult resultA = fighter.attack(goblinA);
        AttackResult resultB = fighter.attack(goblinB);

        // 자바 레코드의 문자열 기능 확인
        System.out.println(resultA);
        System.out.println(resultB);

        // 기타 UI에서 상황에 맞게 콘솔 출력 가능 확인 (result A)
        if (resultA.hasElementalAdvantage()) {
            System.out.println("★ 효과가 굉장했다! (속성 상성 +)");
        }

        System.out.println(resultA.attackerName() + "이(가) " + resultA.targetName() + "에게 " + resultA.damage() + "의 피해를 입혔습니다!");

        if (resultA.isTargetKilled()) {
            System.out.println("☠ " + resultA.targetName() + "이(가) 쓰러졌습니다!");
        }

        // 기타 UI에서 상황에 맞게 콘솔 출력 가능 확인 (result B)
        if (resultB.hasElementalAdvantage()) {
            System.out.println("★ 효과가 굉장했다! (속성 상성 +)");
        } // 실행되지 않음 (속성 상성 0.5)

        System.out.println(resultB.attackerName() + "이(가) " + resultB.targetName() + "에게 " + resultB.damage() + "의 피해를 입혔습니다!");

        if (resultB.isTargetKilled()) {
            System.out.println("☠ " + resultB.targetName() + "이(가) 쓰러졌습니다!");
        } // 실행되지 않음 (고블린 B는 사망하지 않음)

    }

    // 헬퍼 메서드

}
