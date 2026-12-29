package character;

public class MonsterFactory {

    public static Character create(MonsterType type) {

        // 기본 캐릭터 객체 생성
        Character monster = new Character(
                type.getName(),
                type.getRace(), type.getProfession(),
                type.getHp(), 10, type.getStrength(), 10, type.getStamina(), type.getSpeed()
        );

        // 전용 장비 장착
        if (type.getDefaultWeapon() != null) monster.equip(type.getDefaultWeapon());
        if (type.getDefaultArmor() != null) monster.equip(type.getDefaultArmor());

        // 생성된 몬스터 반환
        return monster;

    }

}
