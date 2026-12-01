public class Weapon {

    // 위저드리의 캐릭터는 순수 힘과 무기를 통해 자신의 공격력을 결정한다고 전제하고 로직을 구성
    private String name;
    private int bonusDamage;        // 무기 추가 공격력
    private int staminaCost;        // 무기 공격 시 소모 기력

    public Weapon(String name, int bonusDamage, int staminaCost) {
        this.name = name;
        this.bonusDamage = bonusDamage;
        this.staminaCost = staminaCost;
    }

    public String getName() { return name; }
    public int getBonusDamage() { return bonusDamage; }
    public int getStaminaCost() { return staminaCost; }

}