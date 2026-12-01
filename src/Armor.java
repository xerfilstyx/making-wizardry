public class Armor {

    // 방어구 컴포지션
    private String name;
    private int defenseValue;           // 방어력(데미지 감소량)

    public Armor(String name, int defenseValue) {
        this.name = name;
        this.defenseValue = defenseValue;
    }

    public String getName() { return name; }
    public int getDefenseValue() { return defenseValue; }

}
