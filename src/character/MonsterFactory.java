package character;

public class MonsterFactory {

    public static Character create(MonsterType type) {

        // 기본 캐릭터 객체 생성
        Character monster = new Character(
                type.getName(), type.getProfession(),
                type.getHp(), type.getStrength(), type.getStamina(), type.getSpeed()
        );

        // 전용 장비 장착
        if (type.getDefaultWeapon() != null) monster.equipWeapon(type.getDefaultWeapon());
        if (type.getDefaultArmor() != null) monster.equipArmor(type.getDefaultArmor());

        // 생성된 몬스터 반환
        return monster;

    }

}
