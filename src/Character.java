public class Character {

    private String name;
    private int maxHp;
    private int currentHp;
    private int strength;
    private int speed;
    private boolean isAlive;
    private int maxStamina;
    private int currentStamina;
    // private int staminaCost;         // getRequiredStamina()로 처리함에 따라 삭제

    private Weapon equippedWeapon;      // 무기 객체를 부품처럼 소유, null은 맨손에 대응
    private Armor equippedArmor;        // 방어구 객체 컴포지션

    public Character(String name, int maxHp, int strength, int maxStamina, int speed) {
        this.name = name;
        this.maxHp = maxHp;
        this.currentHp = maxHp;
        this.strength = strength;
        this.speed = speed;
        this.isAlive = true;
        this.maxStamina = maxStamina;
        this.currentStamina = maxStamina;
        // this.staminaCost = 5;            // getRequiredStamina()로 처리함에 따라 삭제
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

    // 공격 로직 수정: 무기 유무에 따라 데미지와 기력 소모를 동적으로 처리
    public AttackResult attack(Character target) {

        // 공격 전 검증 로직
        if (!this.isAlive) {
            throw new GameRuleException(
                    ErrorCode.DEAD_ACTION, this.name + "은(는) 사망한 상태에서 행동할 수 없습니다."
            );
        }

        if (target == null) {
            System.out.println("공격할 대상이 지정되지 않았습니다.");
            return null;
        }

        // 1. 무기 착용 여부에 따라 기력 소모량과 데미지 계산 -> 전용 헬퍼 메서드로 처리
        int requiredStamina = getRequiredStamina();
        int totalAttackDamage = getTotalAttackPower();

        // 2. 기력 소모량 검증 로직 -> 예외 처리로 null 반환 삭제
        if (this.currentStamina < requiredStamina) {
            throw new GameRuleException(ErrorCode.INSUFFICIENT_STAMINA,
                    this.name + "은(는) 기력이 부족합니다! (필요: " + requiredStamina + ", 현재: " + this.currentStamina + ")"
            );
        }

        // 3. 행동(공격)시 효과: 계산된 기력 소모량 차감, 텍스트 업데이트
        this.currentStamina -= requiredStamina;
        String weaponName = (this.equippedWeapon != null)
                ? this.equippedWeapon.getName() : "맨손";
        System.out.println(this.name + "이(가) [" + weaponName + "]으로 공격합니다! (공격력: " + totalAttackDamage + ", 기력: " + this.currentStamina + "/" + this.maxStamina + ")");

        ElementType attackElement = (this.equippedWeapon != null)
                ? this.equippedWeapon.getElementType() : ElementType.NORMAL;

        // 4. 성공적인 기력 소모 후 피해량만큼 대상에게 데미지를 입힘
        // takeDamage() 메서드 변경에 맞추어 attack() 또한 AttackResult DTO 반환
        return target.takeDamage(this.getName(), totalAttackDamage, attackElement);

    }

    public AttackResult takeDamage(String attackerName, int rawDamage, ElementType attackElement) {

        if (!this.isAlive) {
            return new AttackResult(attackerName, this.getName(), 0, 1.0, true);
        }

        // 피해량 계산식에 속성 상성을 반영
        double elementMultiplier;

        // 대상이 방어구를 입고 있는 경우와 아닌 경우를 나누어 판단
        if (this.equippedArmor != null) elementMultiplier = attackElement.getDamageMultiplier(this.equippedArmor.getElementType());
        else elementMultiplier = attackElement.getDamageMultiplier(ElementType.NORMAL);

        // 대상이 방어구를 입고 있다면 피해량을 감소시킴
        int calculatedDamage = (int) (rawDamage * elementMultiplier);
        if (this.equippedArmor != null) {
            calculatedDamage -= this.equippedArmor.getDefenseValue();
            // 최종 피해량이 0 이하라면 최소 피해량을 1로 처리
            if (calculatedDamage <= 0) calculatedDamage = 1;
        }

        this.currentHp -= calculatedDamage;

        if (this.currentHp <= 0) {
            this.currentHp = 0;
            this.isAlive = false;
        }

        // 기존 콘솔 출력을 제거하고 DTO를 반환
        return new AttackResult(attackerName, this.getName(), calculatedDamage, elementMultiplier, !this.isAlive());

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

    public int getTotalAttackPower() {
        int bonusWeaponDamage = (this.equippedWeapon != null)
                ? this.equippedWeapon.getBonusDamage() : 0;
        return this.strength + bonusWeaponDamage;
    }

    public int getRequiredStamina() {
        return (this.equippedWeapon != null)
                ? this.equippedWeapon.getStaminaCost() : 5;     // 맨손 무기의 경우 스태미너 5 소모
    }

    public String getName() { return name; }
    public int getCurrentHp() { return currentHp; }
    public int getMaxHp() { return maxHp; }
    public int getCurrentStamina() { return currentStamina; }
    public int getMaxStamina() { return maxStamina; }
    public boolean isAlive() { return isAlive; }
    public int getStrength() { return strength; }
    public int getSpeed() { return speed; }

}
