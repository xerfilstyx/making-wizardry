public class Character {

    /*
    복습 과제
1. 스태미너(Stamina) 시스템 추가:
캐릭터에 maxStamina, currentStamina 필드를 추가하세요. (생성자에서도 초기화 필요)
스태미너 역시 HP처럼 최대치를 넘을 수 없으며, 0 밑으로 떨어질 수 없습니다.
2. attack(Character target) 메서드 구현:
공격하는 주체(나)의 isAlive가 false라면 "행동 불가" 메시지를 띄우고 종료합니다.
공격할 때마다 스태미너(기력) 10을 소모합니다. 만약 스태미너가 10 미만이라면 "스태미너가 부족하여 공격할 수 없습니다!"를 출력하고 공격하지 못합니다.
스태미너가 충분하다면, 자신의 strength 수치만큼의 데미지를 target.takeDamage(...)를 호출하여 상대방에게 입힙니다.
3. 검증 시나리오 작성 (main 메서드):
두 캐릭터(예: "파이터", "고블린")를 생성합니다.
파이터가 고블린을 여러 번 공격하여 고블린의 체력이 0이 되어 사망하는 과정, 혹은 파이터의 스태미너가 바닥나는 상황을 테스트해 보세요.
     */

    // 상태(field): 외부 조작 방지를 위한 private
    private String name;
    private int maxHp;
    private int currentHp;
    private int strength;
    private boolean isAlive;
    private int maxStamina;
    private int currentStamina;

    // 생성자(constructor): 객체 생성시 올바른 초기 상태 보장
    public Character(String name, int maxHp, int strength, int maxStamina) {
        this.name = name;
        this.maxHp = maxHp;
        this.currentHp = maxHp;         // 처음엔 최대 체력으로 시작
        this.strength = strength;
        this.isAlive = true;
        this.maxStamina = maxStamina;
        this.currentStamina = maxStamina;       // 처음에는 최대 기력으로 시작
    }

    // 행동(method): 단순한 게터/세터를 넘어서, 게임의 규칙 설정
    public void attack(Character target) {
        // 공격 주체가 사망한 상태라면, "행동 불가" 메시지를 띄우고 종료
        if (!this.isAlive) {
           System.out.println(this.name + "은(는) 사망하여 행동이 불가능합니다.");
           return;
        }

        // 공격시 기력 10 소모, 현재 기력이 10 미만이면 "기력 부족" 메시지를 띄우고 종료
        if (this.currentStamina < 10) {
            System.out.println(this.name + "은(는) 기력이 부족하여 공격할 수 없습니다!");
            return;
        }

        this.currentStamina -= 10;
        System.out.println(this.name + "은(는) 기력을 소모하여 공격합니다. (현재 기력: " + this.currentStamina + "/" + this.maxStamina + ")");

        // 기력 소모 후 현재 기력 수치가 음수가 되지 않도록 보정
        if (this.currentStamina < 0) {
            this.currentStamina = 0;
        }

        // 성공적인 기력 소모 후 자신의 힘 수치만큼 대상에게 데미지를 입힘
        target.takeDamage(this.strength);
    }

    public void takeDamage(int damage) {
        if (!this.isAlive) {
            System.out.println(this.name + "은(는) 이미 쓰러져 있어 피해를 입지 않습니다.");
            return;
        }

        this.currentHp -= damage;
        System.out.println(this.name + "이(가) " + damage + "의 피해를 입었습니다! (남은 HP: " + this.currentHp + "/" + this.maxHp + ")");

        // 사망 판정(체력이 0 이하로 떨어지는 현상 방지, 상태 갱신)
        if (this.currentHp <= 0) {
            this.currentHp = 0;
            this.isAlive = false;
            System.out.println("☠ " + this.name + "이(가) 전사했습니다!");
        }
    }

    public void heal(int amount) {
        if (!this.isAlive) {
            System.out.println(this.name + "은(는) 사망한 상태여서 일반 치료로는 회복할 수 없습니다.");
            return;
        }

        this.currentHp += amount;

        // 치유된 체력이 최대 체력을 초과하지 않도록 보정
        if (this.currentHp > this.maxHp) {
            this.currentHp = this.maxHp;
        }

        System.out.println(this.name + "의 체력이 회복되었습니다. (현재 HP: " + this.currentHp + "/" + this.maxHp + ")");
    }

    // 조회용 메서드: 이른바 게터
    public String getName() { return name; }
    public int getCurrentHp() { return currentHp; }
    public boolean isAlive() { return isAlive; }
    public int getStrength() { return strength; }
    public int getCurrentStamina() { return currentStamina; }

}
