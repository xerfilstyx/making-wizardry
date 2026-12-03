public class Character {

    private String name;
    private int maxHp;
    private int currentHp;
    private int strength;
    private boolean isAlive;
    private int maxStamina;
    private int currentStamina;
    private int staminaCost;

    private Weapon equippedWeapon;      // 무기 객체를 부품처럼 소유, null은 맨손에 대응
    private Armor equippedArmor;        // 방어구 객체 컴포지션

    public Character(String name, int maxHp, int strength, int maxStamina) {
        this.name = name;
        this.maxHp = maxHp;
        this.currentHp = maxHp;
        this.strength = strength;
        this.isAlive = true;
        this.maxStamina = maxStamina;
        this.currentStamina = maxStamina;
        this.staminaCost = 5;               // 맨손 공격은 기력 5 소모
        this.equippedWeapon = null;         // 캐릭터 생성시에는 맨손
        this.equippedArmor = null;          // 캐릭터 생성시에는 맨몸
    }

    // 캐릭터의 상태를 제어하는 메서드들

    /*
    #### ② 더블 디스패치 (Double Dispatch)와 콜백(Callback)의 씨앗
    질문자님께서 정확히 분석하신 구조:
            > `character.useItem(item)` ➔ `item.use(this)` ➔ `user.heal()`

            *   캐릭터가 아이템에게 일을 시키면서 **자기 자신(`this`, 즉 캐릭터의 리모컨 주소값)**을 쥐어 보냅니다.
            *   아이템은 건네받은 그 주소값을 열고 다시 캐릭터의 메서드를 호출(콜백)합니다.
            *   이것은 디자인 패턴의 최고봉 중 하나인 **방문자 패턴(Visitor Pattern)**의 근간이 되는 '더블 디스패치' 메커니즘입니다. *"행동을 취하는 놈(Item)과 행동을 당하는 놈(Character)이 서로의 주소를 교환하며 가장 적절한 메서드를 찾아가는 과정"*을 이미 코드로 완벽히 구현해 내신 것입니다.

     */

    // 아이템 사용 메서드 구현
    public void useItem(Usable item) {

        if (!this.isAlive) {
        System.out.println(this.name + "은(는) 사망한 상태여서 아이템을 쓸 수 없습니다.");
        return;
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
            System.out.println(this.name + "은(는) 이미 쓰러져 있어 무기를 장착할 수 없습니다!");
            return;
        }

        // 기존 무기 착용 여부에 따른 메시지 출력 처리
        if (this.equippedWeapon != null) {
            System.out.println(this.name + "은(는) 기존 무기 [" + this.equippedWeapon.getName() + "]을(를) 벗고 새로운 무기 [" + weapon.getName() + "]을(를) 장착했습니다.");

            // 기존 장착 무기를 해제하면 이로 인한 기력 소모량, 데미지를 원래 값으로 원복하는 로직이 필요
            this.staminaCost -= this.equippedWeapon.getStaminaCost();
            this.strength -= this.equippedWeapon.getBonusDamage();
        } else {
            System.out.println(this.name + "은(는) 새로운 무기 [" + weapon.getName() + "]을(를) 장착했습니다.");
        }

        // 대상의 새로운 무기 착용 및 기력 소모량, 피해량 계산
        this.equippedWeapon = weapon;

    }

    // 방어구 장착 메서드 구현
    public void equipArmor(Armor armor) {

        // 대상의 생존 여부 검사
        if (!this.isAlive) {
            System.out.println(this.name + "은(는) 이미 쓰러져 있어 방어구를 장착할 수 없습니다!");
            return;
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
    public void attack(Character target) {

        // 공격 전 검증 로직
        if (!this.isAlive) {
           System.out.println(this.name + "은(는) 사망하여 행동이 불가능합니다.");
           return;
        }

        if (target == null) {
            System.out.println("공격할 대상이 지정되지 않았습니다.");
            return;
        }

        // 1. 무기 착용 여부에 따라 기력 소모량과 데미지 계산
        int requiredStamina = (this.equippedWeapon != null)
                ? this.equippedWeapon.getStaminaCost() : 5;     // 맨손의 경우 기력 소모량 5
        int totalDamage = this.strength + ((this.equippedWeapon != null)
                ? this.equippedWeapon.getBonusDamage() : 0);

        // 2. 기력 소모량 검증 로직
        if (this.currentStamina < requiredStamina) {
            System.out.println(this.name + "은(는) 기력이 부족합니다! (필요: " + requiredStamina + ", 현재: " + this.currentStamina + ")");
            return;
        }

        // 3. 행동(공격)시 효과: 계산된 기력 소모량 차감, 텍스트 업데이트
        this.currentStamina -= requiredStamina;
        String weaponName = (this.equippedWeapon != null)
                ? this.equippedWeapon.getName() : "맨손";
        System.out.println(this.name + "이(가) [" + weaponName + "]으로 공격합니다! (공격력: " + totalDamage + ", 기력: " + this.currentStamina + "/" + this.maxStamina + ")");

        // 4. 성공적인 기력 소모 후 피해량만큼 대상에게 데미지를 입힘
        /*
        target.takeDamage(totalDamage, this.equippedWeapon.getElementType());

        **JVM이 코드를 실행하는 순서:**
    1.  자바는 어떤 메서드를 실행하기 전에, **괄호 안에 들어갈 인자(Parameter)들의 값을 먼저 계산**합니다.
    2.  `this.equippedWeapon.getElement()`를 계산하려고 리모컨 버튼을 누릅니다.
    3.  그런데 맨손일 때는 `this.equippedWeapon` 자체가 **`null`**입니다!
    4.  즉, **`null.getElement()`**를 시도하는 순간 그 자리에서 자바는 비명을 지르며 **`NullPointerException`(NPE)**을 던지고 프로그램을 강제 종료해 버립니다.
    5.  결과적으로 `takeDamage` 메서드는 **문턱도 밟아보지 못하고(호출조차 되지 못하고)** 프로그램이 뻗어버린 것입니다.
        -> 이에 대응하여 NPE를 원천 차단하도록 코드 수정
         */
        ElementType attackElement = (this.equippedWeapon != null)
                ? this.equippedWeapon.getElementType() : ElementType.NORMAL;

        target.takeDamage(totalDamage, attackElement);

    }

    public void takeDamage(int damage, ElementType attackElement) {

        if (!this.isAlive) {
            System.out.println(this.name + "은(는) 이미 쓰러져 있어 피해를 입지 않습니다.");
            return;
        }

        // 피해량 계산식에 속성 상성을 반영
        double elementMultiplier;

        /* 위의 attack() 메서드 수정에 따라 불필요한 부분 제거
        // 맨손 공격의 경우 attackElement 값이 null이므로, 이를 NORMAL로 보정
        if (attackElement == null) attackElement = ElementType.NORMAL;
         */

        // 대상이 방어구를 입고 있는 경우와 아닌 경우를 나누어 판단
        if (this.equippedArmor != null) elementMultiplier = attackElement.getDamageMultiplier(this.equippedArmor.getElementType());
        else elementMultiplier = attackElement.getDamageMultiplier(ElementType.NORMAL);

        // 대상이 방어구를 입고 있다면 피해량을 감소시킴
        int realDamage = (int) (damage * elementMultiplier);
        if (this.equippedArmor != null) {
            realDamage -= this.equippedArmor.getDefenseValue();
            // 최종 피해량이 0 이하라면 최소 피해량을 1로 처리
            if (realDamage <= 0) realDamage = 1;
        }

        this.currentHp -= realDamage;

        System.out.println(this.name + "이(가) " + realDamage + "의 피해를 입었습니다! (남은 HP: " + Math.max(0, this.currentHp) + "/" + this.maxHp + ")");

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

        if (this.currentHp > this.maxHp) {
            this.currentHp = this.maxHp;
        }

        System.out.println(this.name + "의 체력이 회복되었습니다. (현재 HP: " + this.currentHp + "/" + this.maxHp + ")");

    }

    public void recoverStamina(int amount) {
        if (!this.isAlive) {
            System.out.println(this.name + "은(는) 사망한 상태여서 기력을 회복할 수 없습니다.");
            return;
        }

        this.currentStamina += amount;

        if (this.currentStamina > this.maxStamina) {
            this.currentStamina = this.maxStamina;
        }

        System.out.println(this.name + "의 기력이 회복되었습니다. (현재 기력: " + this.currentStamina + "/" + this.maxStamina + ")");

    }

    public String getName() { return name; }
    public int getCurrentHp() { return currentHp; }
    public boolean isAlive() { return isAlive; }
    public int getStrength() { return strength; }
    public int getCurrentStamina() { return currentStamina; }

}
