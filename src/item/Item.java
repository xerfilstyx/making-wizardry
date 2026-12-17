package item;

public abstract class Item {

    // 아이템의 공통 속성(뼈대)을 정의하는 추상 클래스

    protected String name;          // 아이템 이름
    protected int weight;           // 아이템 무게
    protected int goldValue;        // 아이템 가치

    public Item(String name, int weight, int goldValue) {
        this.name = name;
        this.weight = weight;
        this.goldValue = goldValue;
    }

    public String getName() { return name; }
    public int getWeight() { return weight; }
    public int getGoldValue() { return goldValue; }

    @Override
    public String toString() {
        return "[" + this.getName() + "] 무게: " + this.getWeight() + ", 가치: " + this.getGoldValue();
    }

}