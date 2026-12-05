package character;

import item.*;
import exception.*;

public class Character {

    private final String name;
    private final Profession profession;
    private final Inventory inventory = new Inventory(10);

    private int maxHp;
    private int currentHp;
    private int strength;
    private int speed;
    private boolean isAlive;
    private int maxStamina;
    private int currentStamina;

    private Weapon equippedWeapon;
    private Armor equippedArmor;

    public Character(String name, Profession profession,
                     int maxHp, int strength, int maxStamina, int speed) {
        this.name = name;
        this.profession = profession;
        this.maxHp = (int) (maxHp * profession.getHpMultiplier());
        this.currentHp = maxHp;
        this.strength = (int) (strength * profession.getStrengthMultiplier());
        this.speed = (int) (speed * profession.getSpeedMultiplier());
        this.isAlive = true;
        this.maxStamina = maxStamina;
        this.currentStamina = maxStamina;
        this.equippedWeapon = null;         // 캐릭터 생성시에는 맨손
        this.equippedArmor = null;          // 캐릭터 생성시에는 맨몸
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

    // 무기 장착 메서드 구현
    public void equipWeapon(Weapon weapon) {

        // 대상의 생존 여부 검사
        if (!this.isAlive) {
            throw new GameRuleException(
                    ErrorCode.DEAD_ACTION, this.name + "은(는) 이미 쓰러져 있어 무기 [" + weapon.getName() + "] 장착을 할 수 없습니다!"
            );
        }

        // 기존 무기 착용 여부에 따른 메시지 출력 처리
        if (this.equippedWeapon != null) {
            System.out.println(this.name + "은(는) 기존 무기 [" + this.equippedWeapon.getName() + "]을(를) 벗고 새로운 무기 [" + weapon.getName() + "]을(를) 장착했습니다.");

            // 기존 장착 무기를 해제하면 이로 인한 기력 소모량, 데미지를 원래 값으로 원복하는 로직이 필요 -> 필드 값을 수정하지 않는 독립 변수로 처리
            // this.staminaCost -= this.equippedWeapon.getStaminaCost();
            // this.strength -= this.equippedWeapon.getBonusDamage();
        } else {
            System.out.println(this.name + "은(는) 새로운 무기 [" + weapon.getName() + "]을(를) 장착했습니다.");
        }

        // 대상의 새로운 무기 착용 및 기력 소모량, 피해량 계산 -> 피해량, 기력 소모량은 헬퍼 메서드로 처리
        this.equippedWeapon = weapon;

    }

    // 방어구 장착 메서드 구현
    public void equipArmor(Armor armor) {

        // 대상의 생존 여부 검사
        if (!this.isAlive) {
            throw new GameRuleException(
                    ErrorCode.DEAD_ACTION, this.name + "은(는) 이미 쓰러져 있어 방어구 [" + armor.getName() + "] 장착을 할 수 없습니다!"
            );
        }

        // 기존 방어구 착용 여부에 따른 메시지 출력 처리
        if (this.equippedArmor != null) {
            System.out.println(this.name + "은(는) 기존 방어구 [" + this.equippedArmor.getName() + "]을(를) 벗고 새로운 방어구 [" + armor.getName() + "]을(를) 장착했습니다.");
        } else {
            System.out.println(this.name + "은(는) 새로운 방어구 [" + armor.getName() + "]을(를) 장착했습니다.");
        }

        // 대상의 새로운 방어구 착용
        this.equippedArmor = armor;

    }

    // 공격 로직 수정: 무기 유무에 따라 데미지와 기력 소모를 동적으로 처리 -> GameEngine으로 위임, 단순한 applyDamage()로 전달받은 값만큼 체력 수치만 보정
    public void applyDamage(int damage) {

        this.currentHp -= damage;

        if (this.currentHp <= 0) {
            this.currentHp = 0;
            this.isAlive = false;
            System.out.println(this.name + "이 쓰러졌습니다! (현재 HP: " + this.currentHp + "/" + this.maxHp + ")");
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
    public Weapon getEquippedWeapon() { return equippedWeapon; }
    public Armor getEquippedArmor() { return equippedArmor; }

}
