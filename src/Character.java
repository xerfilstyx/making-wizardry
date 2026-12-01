public class Character {

    // 상태(field): 외부 조작 방지를 위한 private
    private String name;
    private int maxHp;
    private int currentHp;
    private int strength;
    private boolean isAlive;

    // 생성자(constructor): 객체 생성시 올바른 초기 상태 보장
    public Character(String name, int maxHp, int strength) {
        this.name = name;
        this.maxHp = maxHp;
        this.currentHp = maxHp;         // 처음엔 최대 체력으로 시작
        this.strength = strength;
        this.isAlive = true;
    }

    // 행동(method): 단순한 게터/세터를 넘어서, 게임의 규칙 설정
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

}
