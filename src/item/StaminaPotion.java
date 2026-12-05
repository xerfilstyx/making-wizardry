package item;

import character.Character;

public class StaminaPotion extends Item implements Usable {

    private int recoverAmount;

    public StaminaPotion(String name, int weight, int goldValue, int recoverAmount) {
        super(name, weight, goldValue);
        this.recoverAmount = recoverAmount;
    }

    @Override
    public void use(Character user) {
        System.out.println("[아이템 사용] " + user.getName() + "이(가) " + this.name + "을(를) 마십니다.");
        user.recoverStamina(recoverAmount);
    }
}
