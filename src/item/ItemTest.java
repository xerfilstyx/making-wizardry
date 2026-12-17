package item;

import combat.ElementType;
import java.util.List;

// 아이템 패키지의 테스트용 임시 메인 메서드
public class ItemTest {

    public static void main(String[] args) {

        EquipmentItem ragTunic = new Armor("누더기 튜닉", ArmorMaterial.CLOTH, ArmorType.CHEST, 2, ElementType.EARTH);
        EquipmentItem fullPlate = new Armor("판금 풀 플레이트", ArmorMaterial.PLATE, ArmorType.CHEST, 18, ElementType.NORMAL).addItemModifier(StatType.MAX_HP, 30);    // 체인으로 부가 능력을 저장, 처리
        EquipmentItem twinAxe = new Weapon("양손 전투 도끼", WeaponCategory.AXE, WeaponGrip.TWO_HANDED, 24, 15, ElementType.FIRE);
        EquipmentItem giantRing = new Accessory("거인의 반지", AccessoryType.RING).addItemModifier(StatType.MAX_STAMINA, 20);

        List<Item> equipmentItems = List.of(
                ragTunic, fullPlate, twinAxe, giantRing
        );

        for (Item item : equipmentItems) {
            System.out.println(item.toString());
        }

    }

}
