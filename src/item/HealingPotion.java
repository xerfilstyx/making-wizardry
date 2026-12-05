package item;

import character.Character;

public class HealingPotion extends Item implements Usable {

    private int healAmount;

    public HealingPotion(String name, int weight, int goldValue, int healAmount) {
        super(name, weight, goldValue);
        this.healAmount = healAmount;
    }

    @Override
    public void use(Character user) {
        System.out.println("[아이템 사용] " + user.getName() + "이(가) " + this.name + "을(를) 마십니다.");
        user.heal(healAmount);
    }

}