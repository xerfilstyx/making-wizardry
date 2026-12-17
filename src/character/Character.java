package character;

import item.*;
import exception.*;

import java.util.List;

public class Character {

    private final String name;
    private final Profession profession;
    private final Inventory inventory = new Inventory(10);
    private final Equipment equipment = new Equipment();

    private int maxHp;
    private int currentHp;
    private int strength;
    private int speed;
    private boolean isAlive;
    private int maxStamina;
    private int currentStamina;

    public Character(String name, Profession profession,
                     int maxHp, int strength, int maxStamina, int speed) {
        this.name = name;
        this.profession = profession;
        this.maxHp = (int) (maxHp * profession.getHpMultiplier());
        this.currentHp = this.maxHp;
        this.strength = (int) (strength * profession.getStrengthMultiplier());
        this.speed = (int) (speed * profession.getSpeedMultiplier());
        this.isAlive = true;
        this.maxStamina = maxStamina;
        this.currentStamina = this.maxStamina;
    }

    // 캐릭터의 상태를 제어하는 메서드들

    // 아이템 사용 메서드 구현
    public void useItem(Usable item) {

        if (!this.isAlive) {
            throw new GameRuleException(
                    ErrorCode.DEAD_ACTION, this.name + "은(는) 사망한 상태여서 아이템 사용을 할 수 없습니다."
            );
        }
        
        if (item == null) {
            System.out.println("사용할 아이템이 없습니다.");
            return;
        }

        // 런타임에 item의 진짜 정체(체력 물약, 마나 물약 등)를 JVM이 알아서 찾아 
        // 그 객체에 맞는 use()를 실행합니다!
        item.use(this);

    }

    // 기존 무기, 방어구 장착 메서드를 Equipment 컴포지션 도입으로 삭제 및 일원화
    public Equippable equip(Equippable item) {

        Item newItem = (Item) item;
        Item oldItem = (Item) this.equipment.getEquipped(item.getAllowedSlots().iterator().next());

        // 대상의 생존 여부 검사
        if (!this.isAlive) {
            throw new GameRuleException(
                    ErrorCode.DEAD_ACTION, this.name + "은(는) 이미 쓰러져 있어 [" + newItem.getName() + "] 아이템을 장착할 수 없습니다!"
            );
        }

        // 기존 아이템 착용 여부에 따라 메시지 출력 처리
        if (oldItem != null) {
            System.out.println(this.name + "은(는) 기존 아이템 [" + oldItem.getName() + "]을(를) 벗고 새로운 아이템 [" + newItem.getName() + "]을(를) 장착했습니다.");
        } else {
            System.out.println(this.name + "은(는) 새로운 아이템 [" + newItem.getName() + "]을(를) 장착했습니다.");
        }

        // 대상의 새로운 아이템 착용
        return this.equipment.equip(item);

    }

    // 가방(인벤토리)에서 아이템을 꺼내서 장착하고, 기존 장비는 가방으로 되돌리는 메서드
    public void equipFromInventory(Equippable item) {

        Item targetItem = (Item) item;

        // 인벤토리에 없는 아이템을 꺼내려 한다면 예외 처리
        if (!this.inventory.getItems().contains(targetItem)) {
            throw new GameRuleException(
                    ErrorCode.ITEM_NOT_IN_INVENTORY
            );
        }

        // 인벤토리 아이템 제거
        this.inventory.removeItem(targetItem);

        // 장비창에 해당 아이템을 장착하고, 벗겨낸 아이템을 받아서 인벤토리에 삽입(회수)
        this.inventory.addItem((Item) this.equip(item));

    }

    // 공격 로직 수정: 무기 유무에 따라 데미지와 기력 소모를 동적으로 처리 -> GameEngine으로 위임, 단순한 applyDamage()로 전달받은 값만큼 체력 수치만 보정
    public void applyDamage(int damage) {

        this.currentHp -= damage;

        if (this.currentHp <= 0) {
            this.currentHp = 0;
            this.isAlive = false;
        }

    }

    public void heal(int amount) {
        if (!this.isAlive) {
            throw new GameRuleException(
                    ErrorCode.DEAD_ACTION, this.name + "은(는) 이미 쓰러져 있어 일반 치료로는 회복할 수 없습니다."
            );
        }

        this.currentHp += amount;

        if (this.currentHp > this.maxHp) {
            this.currentHp = this.maxHp;
        }

        System.out.println(this.name + "의 체력이 회복되었습니다. (현재 HP: " + this.currentHp + "/" + this.maxHp + ")");

    }

    public void recoverStamina(int amount) {
        if (!this.isAlive) {
            throw new GameRuleException(
                    ErrorCode.DEAD_ACTION, this.name + "은(는) 이미 쓰러져 있어 기력을 회복할 수 없습니다."
            );
        }

        this.currentStamina += amount;

        if (this.currentStamina > this.maxStamina) {
            this.currentStamina = this.maxStamina;
        }

        System.out.println(this.name + "의 기력이 회복되었습니다. (현재 기력: " + this.currentStamina + "/" + this.maxStamina + ")");

    }

    public void consumeStamina(int amount) {

        this.currentStamina -= amount;

        System.out.println(this.name + "의 기력이 소모됩니다. (현재 기력: " + this.currentStamina + "/" + this.maxStamina + ")");

    }

    public String getName() { return name; }
    public int getCurrentHp() { return currentHp; }
    public int getMaxHp() { return maxHp; }
    public int getCurrentStamina() { return currentStamina; }
    public int getMaxStamina() { return maxStamina; }
    public boolean isAlive() { return isAlive; }
    public int getStrength() { return strength; }
    public int getSpeed() { return speed; }

    public Profession getProfession() { return profession; }
    public Inventory getInventory() { return inventory; }
    public Equipment getEquipment() { return equipment; }

}
