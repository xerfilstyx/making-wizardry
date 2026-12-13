package combat;

import character.Character;
import event.*;
import exception.*;
import item.*;

public class CombatEngine {

    public static AttackResult executeAttack(character.Character attacker, Character target) {

        // 1. 생존 여부 검증
        if (!attacker.isAlive()) {
            throw new GameRuleException(
                    ErrorCode.DEAD_ACTION, attacker.getName() + "은(는) 사망한 상태에서 행동할 수 없습니다."
            );
        }

        if (!target.isAlive()) {
            throw new GameRuleException(
                    ErrorCode.INVALID_TARGET, target.getName() + "은(는) 유효한 대상이 아닙니다."
            );
        }

        int requiredStamina = getRequiredStamina(attacker);
        int totalAttackDamage = getTotalAttackPower(attacker);
        Weapon equippedWeapon = attacker.getEquipment().getMainWeapon();
        Armor equippedArmor = target.getEquipment().getBodyArmor();

        // 2. 기력 소모량 계산 및 검증
        if (attacker.getCurrentStamina() < requiredStamina) {
            throw new GameRuleException(ErrorCode.INSUFFICIENT_STAMINA,
                    attacker.getName() + "은(는) 기력이 부족합니다! (필요: " + requiredStamina + ", 현재: " + attacker.getCurrentStamina() + ")"
            );
        }

        // 3. 기력 차감 및 공격 출력
        attacker.consumeStamina(requiredStamina);
        String weaponName = (equippedWeapon != null)
                ? equippedWeapon.getName() : "맨손";
        System.out.println(attacker.getName() + "이(가) [" + weaponName + "]으로 공격합니다! (공격력: " + totalAttackDamage + ", 기력: " + attacker.getCurrentStamina() + "/" + attacker.getMaxStamina() + ")");

        // 4. 속성 상성 및 방어력 감쇄 계산
        ElementType attackElement = (equippedWeapon != null)
                ? equippedWeapon.getElementType() : ElementType.NORMAL;

        // 피해량 계산식에 속성 상성을 반영
        double elementMultiplier;

        // 대상이 방어구를 입고 있는 경우와 아닌 경우를 나누어 판단
        if (equippedArmor != null) elementMultiplier = attackElement.getDamageMultiplier(equippedArmor.getElementType());
        else elementMultiplier = attackElement.getDamageMultiplier(ElementType.NORMAL);

        // 대상이 방어구를 입고 있다면 피해량을 감소시킴
        int calculatedDamage = (int) (totalAttackDamage * elementMultiplier);
        if (equippedArmor != null) {
            calculatedDamage -= equippedArmor.getDefenseValue();
            // 최종 피해량이 0 이하라면 최소 피해량을 1로 처리
            if (calculatedDamage <= 0) calculatedDamage = 1;
        }

        // 5. [핵심] 캐릭터에게 순수 계산 결과만 적용
        target.applyDamage(calculatedDamage);

        // 6. 공격 결과 DTO를 생성
        AttackResult result = new AttackResult(attacker.getName(), target.getName(), calculatedDamage, elementMultiplier, !target.isAlive());

        // 7. EventBus를 통해 이벤트를 청취자들에게 전달
        EventBus.publish(new AttackEvent(
                result.attackerName(), result.targetName(), result.damage(), result.hasElementalAdvantage(), result.isTargetKilled()
        ));

        // 8. DTO 반환
        return result;

    }

    public static int getTotalAttackPower(Character attacker) {
        int bonusWeaponDamage = (attacker.getEquipment().getMainWeapon() != null)
                ? attacker.getEquipment().getMainWeapon().getBonusDamage() : 0;
        return attacker.getStrength() + bonusWeaponDamage;
    }

    public static int getRequiredStamina(Character attacker) {
        return (attacker.getEquipment().getMainWeapon() != null)
                ? attacker.getEquipment().getMainWeapon().getStaminaCost() : 5;     // 맨손 무기의 경우 스태미너 5 소모
    }

}
