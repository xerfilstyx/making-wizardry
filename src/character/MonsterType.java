package character;

// 각 몬스터의 기본 능력치와 전용 장비 정보를 품은 Enum

import combat.ElementType;
import item.*;

public enum MonsterType {

    GOBLIN_SCOUT("고블린 정찰병", Race.GOBLIN, Profession.ROGUE, 35,
            35, 10, 40, 14,
            new Weapon("녹슨 단검", 5, 5, ElementType.NORMAL), null),

    GOBLIN_WARRIOR("고블린 전사", Race.GOBLIN, Profession.FIGHTER, 55,
            55, 14, 50, 7,
            new Weapon("나무 곤봉", 8, 8, ElementType.NORMAL),
            new Armor("가죽 조끼", ArmorMaterial.LEATHER, ArmorType.CHEST, 3, ElementType.NORMAL)),

    SKELETON_SOLDIER("해골 병사", Race.UNDEAD, Profession.FIGHTER, 20,
            45, 16, 30, 9,
            new Weapon("고대의 검", 10, 10, ElementType.EARTH),
            new Armor("낡은 뼈 갑옷", ArmorMaterial.RAGGED, ArmorType.CHEST, 5, ElementType.EARTH)),

    SKELETON_MAGE("해골 마법사", Race.UNDEAD, Profession.MAGE, 75,
            15, 10, 30, 15,
            new Weapon("냉기 가지", 15, 10, ElementType.ICE),
            new Armor("냉기 로브", ArmorMaterial.CLOTH, ArmorType.CHEST, 1, ElementType.ICE)),

    EARTH_GOLEM("대지 골렘", Race.DWARF, Profession.FIGHTER, 150,
            200, 5, 120, 3,
            null,
            new Armor("대지 장벽", ArmorMaterial.PLATE, ArmorType.CHEST, 8, ElementType.EARTH)),

    FIRE_IMP("화염 임프", Race.DEMON, Profession.MAGE, 90,
            25, 8, 50, 16,
            new Weapon("화염 가지", 12, 10, ElementType.FIRE), null);

    private final String name;
    private final Race race;
    private final Profession profession;
    private final int expReward;

    private final int hp;
    private final int strength;
    private final int stamina;
    private final int speed;

    private final Weapon defaultWeapon;
    private final Armor defaultArmor;

    MonsterType(
            String name, Race race, Profession profession, int expReward,
            int hp, int strength, int stamina, int speed,
            Weapon weapon, Armor armor
    ) {
        this.name = name;
        this.race = race;
        this.profession = profession;
        this.expReward = expReward;
        this.hp = hp;
        this.strength = strength;
        this.stamina = stamina;
        this.speed = speed;

        this.defaultWeapon = weapon;
        this.defaultArmor = armor;
    }

    public String getName() { return name; }
    public Race getRace() { return race; }
    public Profession getProfession() { return profession; }
    public int getExpReward() { return expReward; }
    public int getHp() { return hp; }
    public int getStrength() { return strength; }
    public int getStamina() { return stamina; }
    public int getSpeed() { return speed; }

    public Weapon getDefaultWeapon() { return defaultWeapon; }
    public Armor getDefaultArmor() { return defaultArmor; }

}
