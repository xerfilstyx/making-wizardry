public class GameApp {

    // 주요 학습 목표: 스택과 힙의 개념 및 상호 작용

    public static void main(String[] args) {

        // 1. 스택(stack)에 파이터라는 주소 변수를 생성, 힙(heap)에 캐릭터 객체를 생성
        Character fighter = new Character("발키리", 100, 15);

        // 2. 기본형 변수
        int trapDamage = 40;

        // 함정 데미지의 값(40)이 "복사된" 다음, takeDamage()로 전달됨
        fighter.takeDamage(trapDamage);

        // 3. 참조형 변수: 다른 메서드에 "캐릭터 객체"를 전달
        applyPoisonTrap(fighter);

        // 결과 확인: applyPoisonTrap()은 내부에서 파이터 객체를 수정하였으므로,
        // 힙에 있는 원본 객체의 상태가 실제로 변화함 - 앞서 기본형 변수와의 차이에 주목
        System.out.println("독 함정 이후 체력: " + fighter.getCurrentHp());

    }

    // 헬퍼 메서드
    public static void applyPoisonTrap(Character target) {

        // target이라는 새로운 리모컨(주소값)이 스택에 생기고, 이는 힙의 동일한 객체를 가리킴
        System.out.println("\n[시스템] 독 안개가 분출됩니다!");
        target.takeDamage(25);

    }

}
