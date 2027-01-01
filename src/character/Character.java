package character;

import combat.*;
import item.*;
import exception.*;

import java.util.*;

public class Character {

    private final String name;
    private final Race race;
    private final Profession profession;
    private final Inventory inventory = new Inventory(10);
    private final Equipment equipment = new Equipment();
    private final Set<Spell> spellbook = EnumSet.noneOf(Spell.class);
    private final Map<StatusEffect, Integer> activeEffects = new EnumMap<>(StatusEffect.class);

    private int level = 1;
    private int exp = 0;

    private int maxHp;
    private int maxMp;
    private int currentHp;
    private int currentMp;
    private int strength;
    private int intelligence;
    private int speed;
    private boolean isAlive;
    private int maxStamina;
    private int currentStamina;

    public Character(String name, Race race, Profession profession,
                     int maxHp, int maxMp,
                     int strength, int intelligence, int maxStamina, int speed) {
        this.name = name;
        this.profession = profession;
        this.race = race;
        this.maxHp = (int) (maxHp * profession.getHpMultiplier() * race.getHpMultiplier());
        this.currentHp = this.maxHp;
        this.maxMp = (int) (maxMp * profession.getMpMultiplier() * race.getMpMultiplier());
        this.currentMp = this.maxMp;
        this.strength = (int) (strength * profession.getStrengthMultiplier() * race.getStrengthMultiplier());
        this.intelligence = (int) (intelligence * profession.getIntelligenceMultiplier() * race.getIntelligenceMultiplier());
        this.speed = (int) (speed * profession.getSpeedMultiplier() * race.getSpeedMultiplier());
        this.isAlive = true;
        this.maxStamina = maxStamina;
        this.currentStamina = this.maxStamina;
    }

    // 캐릭터의 상태를 제어하는 메서드들

    // 상태이상 및 턴 제어 관련 메서드
    public void applyStatus(StatusEffect effect, int duration) {

        if (!this.isAlive) {
            throw new GameRuleException(
                    ErrorCode.DEAD_ACTION, this.name + "은(는) 사망한 상태여서 더 이상 상태가 변경될 수 없습니다."
            );
        }

        activeEffects.merge(effect, duration, Math::max);

    }

    public boolean hasStatus(StatusEffect effect) {
        return activeEffects.containsKey(effect);
    }

    public void tickStatusEffects() {
        // hasStatus(effect)에 따라 틱당 각종 효과 부여
        if (this.hasStatus(StatusEffect.POISON)) {
            this.applyDamage(
                    Math.max(1, getEffectiveMaxHp() / 10)   // 최소 1, 최대 체력의 10%
            );
            // 독 데미지로 사망한 경우 상태이상 초기화
            if (!this.isAlive) { activeEffects.clear(); }
        }

        // 각각의 상태(이상) 효과 처리가 끝난 후 남은 턴을 줄이기 위한 로직
        Iterator<Map.Entry<StatusEffect, Integer>> it = activeEffects.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<StatusEffect, Integer> entry = it.next();
            int remaining = entry.getValue() - 1;
            if (remaining <= 0) {
                it.remove(); // map.remove() 대신 반드시 Iterator의 remove() 사용!
            } else {
                entry.setValue(remaining);
            }
        }

    }

    // 경험치와 레벨업 관련 메서드
    public void addExp(int amount) { this.exp += amount; }

    public void consumeExpForLevelUp(int requiredExp) {
        this.exp -= requiredExp;
        this.level++;
    }

    public void applyLevelUp(int hpGain, int mpGain, int stamGain, int strGain, int intGrain, int spdGain) {
        this.maxHp += hpGain;
        this.maxMp += mpGain;
        this.maxStamina += stamGain;
        this.strength += strGain;
        this.intelligence += intGrain;
        this.speed += spdGain;
        // 레벨업 시 현재 체력, 마나, 기력도 최대로 회복하도록 설정
        this.currentHp = this.getEffectiveMaxHp();
        this.currentMp = this.getEffectiveMaxMp();
        this.currentStamina = this.getEffectiveMaxStamina();
    }

    // 마법 사용 메서드 구현
    public Spell applyLevelUpSpells() {
        // 해당 로직은 일단 캐릭터에 넣어놨지만, 이들은 궁극적으로는 각 개별 직업에서 일단 관리해야 하는 것 아닌지 의문?
        Spell spell = null;
        if (this.profession == Profession.MAGE) {
            if (this.level == 2) {
                spell = Spell.ICE_LANCE;
                learnSpell(spell);
            }
            if (this.level == 4) {
                spell = Spell.FIREBALL;
                learnSpell(spell);
            }
        }
        if (this.profession == Profession.PRIEST) {
            if (this.level == 2) {
                spell = Spell.HEAL_WOUNDS;
                learnSpell(spell);
            }
            if (this.level == 4) {
                spell = Spell.GROUP_HEAL;
                learnSpell(spell);
            }
        }
        return spell;
    }

    public boolean knowSpell(Spell spell) {
        return spellbook.contains(spell);
    }

    public void learnSpell(Spell spell) {

        if (!this.isAlive) {
            throw new GameRuleException(
                    ErrorCode.DEAD_ACTION, this.name + "은(는) 사망한 상태여서 마법을 배울 수 없습니다."
            );
        }

        spellbook.add(spell);

    }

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
    public void equip(Equippable item) {

        // 대상의 생존 여부 검사
        if (!this.isAlive) {
            throw new GameRuleException(
                    ErrorCode.DEAD_ACTION, this.name + "은(는) 이미 쓰러져 있어 해당 아이템을 장착할 수 없습니다!"
            );
        }

        // 대상의 새로운 아이템 착용
        this.equipment.equipAuto(item);

    }

    // 가방(인벤토리)에서 아이템을 꺼내서 장착하고, 기존 장비는 가방으로 되돌리는 메서드
    public void equipFromInventory(Equippable item) {

        // 대상의 생존 여부 검사
        if (!this.isAlive) {
            throw new GameRuleException(
                    ErrorCode.DEAD_ACTION, this.name + "은(는) 이미 쓰러져 있어 해당 아이템을 장착할 수 없습니다!"
            );
        }

        Item targetItem = (Item) item;

        // 인벤토리에 없는 아이템을 꺼내려 한다면 예외 처리
        if (!this.inventory.getItems().contains(targetItem)) {
            throw new GameRuleException(
                    ErrorCode.ITEM_NOT_IN_INVENTORY
            );
        }

        // 인벤토리를 건드리기 전 공간 계산
        int freeSlotsAfterRemoval = (inventory.getCapacity() - inventory.getItems().size()) + 1;
        int itemsReturningToBag = equipment.countItemsToUnequip(item);

        if (itemsReturningToBag > freeSlotsAfterRemoval) {
            throw new GameRuleException(ErrorCode.INVENTORY_FULL,
                    "가방 공간이 부족하여 기존 장비(" + itemsReturningToBag + "개)를 수납할 수 없습니다!");
        }

        // 공간 계산 로직 통과 후 인벤토리 아이템 제거
        this.inventory.removeItem(targetItem);

        // 장비창에 해당 아이템을 장착하고, 벗겨낸 아이템 리스트를 받아서 저장
        List<Equippable> unequippedItems = this.equipment.equipAuto(item);

        // 벗겨낸 아이템을 인벤토리로 회수
        for (Equippable unequipped : unequippedItems) {
            inventory.addItem((Item) unequipped);
        }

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

        int effectiveMaxHp = getEffectiveMaxHp();

        this.currentHp = Math.min(this.currentHp + amount, effectiveMaxHp);

        System.out.println(this.name + "의 체력이 회복되었습니다. (현재 HP: " + this.currentHp + "/" + effectiveMaxHp + ")");

    }

    public void recoverStamina(int amount) {

        if (!this.isAlive) {
            throw new GameRuleException(
                    ErrorCode.DEAD_ACTION, this.name + "은(는) 이미 쓰러져 있어 기력을 회복할 수 없습니다."
            );
        }

        int effectiveMaxStamina = getEffectiveMaxStamina();

        this.currentStamina = Math.min(this.currentStamina + amount, effectiveMaxStamina);

        System.out.println(this.name + "의 기력이 회복되었습니다. (현재 기력: " + this.currentStamina + "/" + effectiveMaxStamina + ")");

    }

    public void recoverMp(int amount) {

        if (!this.isAlive) {
            throw new GameRuleException(
                    ErrorCode.DEAD_ACTION, this.name + "은(는) 이미 쓰러져 있어 마나를 회복할 수 없습니다."
            );
        }

        int effectiveMaxMp = getEffectiveMaxMp();

        this.currentMp = Math.min(this.currentMp + amount, effectiveMaxMp);

        System.out.println(this.name + "의 마나가 회복되었습니다. (현재 마나: " + this.currentMp + "/" + effectiveMaxMp + ")");

    }

    public void consumeStamina(int amount) {

        int effectiveMaxStamina = getEffectiveMaxStamina();

        this.currentStamina -= amount;

        System.out.println(this.name + "의 기력이 소모됩니다. (현재 기력: " + this.currentStamina + "/" + effectiveMaxStamina + ")");

    }

    public void consumeMp(int amount) {

        int effectiveMaxMp = getEffectiveMaxMp();

        this.currentMp -= amount;

        System.out.println(this.name + "의 마나가 소모됩니다. (현재 마나: " + this.currentMp + "/" + effectiveMaxMp + ")");

    }

    public String getName() { return name; }
    public Race getRace() { return race; }
    public Profession getProfession() { return profession; }
    public Inventory getInventory() { return inventory; }
    public Equipment getEquipment() { return equipment; }
    public Set<Spell> getSpellbook() { return Collections.unmodifiableSet(spellbook); }
    public Map<StatusEffect, Integer> getActiveEffects() { return Collections.unmodifiableMap(activeEffects); }

    public int getLevel() { return level; }
    public int getExp() { return exp; }

    public int getCurrentHp() { return currentHp; }
    public int getMaxHp() { return maxHp; }
    public int getCurrentMp() { return currentMp; }
    public int getMaxMp() { return maxMp; }
    public int getCurrentStamina() { return currentStamina; }
    public int getMaxStamina() { return maxStamina; }
    public boolean isAlive() { return isAlive; }
    public int getStrength() { return strength; }
    public int getIntelligence() { return intelligence; }
    public int getSpeed() { return speed; }

    // 유효 스탯 메서드
    public int getEffectiveMaxHp() { return getMaxHp() + this.equipment.getTotalStatBonus(StatType.MAX_HP); }
    public int getEffectiveMaxMp() { return getMaxMp() + this.equipment.getTotalStatBonus(StatType.MAX_MP); }
    public int getEffectiveMaxStamina() { return getMaxStamina() + this.equipment.getTotalStatBonus(StatType.MAX_STAMINA); }
    public int getEffectiveStrength() {
        return getStrength() + this.equipment.getTotalStatBonus(StatType.STRENGTH);
    }
    public int getEffectiveIntelligence() { return getIntelligence() + this.equipment.getTotalStatBonus(StatType.INTELLIGENCE); }
    public int getEffectiveSpeed() { return getSpeed() + this.equipment.getTotalStatBonus(StatType.SPEED); }

}
