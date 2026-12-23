package combat;

import character.Character;
import event.*;
import exception.*;
import item.*;

import java.util.*;

// 위저드리 8의 전투 메커니즘을 담당하는 클래스로, 공격, 스태미너 소모, 속성 상성, 방어력 감쇄 등 전투 수치와 관련된 모든 로직을 계산하는 역할

public class CombatEngine {

    public static List<AttackResult> executeAttack(character.Character attacker, Character target) {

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

        List<AttackResult> results = new ArrayList<>();

        // 1타(주 무기 공격)는 100% 위력
        Weapon mainWeapon = attacker.getEquipment().getMainWeapon();
        results.add(performSingleStrike(attacker, target, mainWeapon, 1.0));

        // 2타(보조 무기 공격)는 쌍수 무기가 장착된 경우에만 시행하며, 80% 위력
        Weapon offWeapon = attacker.getEquipment().getOffHandWeapon();

        // 2타 공격은 다음과 같은 예외 처리가 반드시 필요
        // 1) 1타를 맞고 대상이 이미 사망한 경우라면 해당 대상을 타격해서는 안 됨
        // 2) 2타 공격시 기력이 부족한 경우 턴 전체를 에러 처리하지 않고 해당 2타 공격만 넘기기
        if (offWeapon != null && target.isAlive() && attacker.getCurrentStamina() >= offWeapon.getStaminaCost()) {
            results.add(performSingleStrike(attacker, target, offWeapon, 0.8));
        }

        return results;

    }

    // executeAttack()을 보조하는 헬퍼 메서드

    // 한 번의 칼질을 수행하고 이벤트를 쏘는 전담 메서드
    private static AttackResult performSingleStrike(Character attacker, Character target, Weapon weapon, double damageScale) {

        // 공격 전 기력 소모
        calculateConsumedStamina(attacker, weapon);
        // 공격력 계산
        int totalAttackPower = (int) (calculateTotalAttackPower(attacker, weapon) * damageScale);
        // 공격력 속성 계산
        double elementMultiplier = calculateElementMultiplier(target, weapon);
        // 최종 공격력 계산
        int finalDamage = calculateFinalDamage(target, totalAttackPower, elementMultiplier);

        // 대상에 최종 공격력 피해
        target.applyDamage(finalDamage);

        // 공격 DTO 및 이벤트 발송
        AttackResult result = new AttackResult(attacker.getName(), target.getName(), finalDamage, elementMultiplier, !target.isAlive());

        // 타격할 때마다 이벤트 버스에 방송! (1타면 1번, 2타면 2번 로그가 알아서 찍힘!)
        EventBus.publish(new AttackEvent(
                result.attackerName(), result.targetName(), result.damage(),
                result.hasElementalAdvantage(), result.isTargetKilled()
        ));

        return result;

    }

    // 공격자의 공격력 및 속성 배율, 방어자 방어력에 따른 최종 피해량 계산
    private static int calculateFinalDamage(Character target, int totalAttackPower, double elementMultiplier) {
        int calculatedDamage = (int) (totalAttackPower * elementMultiplier);
        int defense = Math.max(
                (int) (target.getEquipment().getTotalDefense()), 0);
        // 고정 데미지 대신 0.85 ~ 1.15 사이의 배율을 곱해 ±15%의 주사위 손맛을 설정
        return Math.max(1,
                (int) ((0.85 + (Math.random() * 0.30)) * (calculatedDamage - defense)));
    }

    // 공격자가 착용한 무기, 방어자가 착용한 방어구의 속성 우위에 따른 속성 배율 계산
    private static double calculateElementMultiplier(Character target, Weapon weapon) {
        // 맨손 공격인 경우 NORMAL 속성 부여
        ElementType attackElement = (weapon != null)
                ? weapon.getElementType() : ElementType.NORMAL;
        ElementType defenseElement = (target.getEquipment().getDefenseElement() != null)
                ? target.getEquipment().getDefenseElement() : ElementType.NORMAL;
        return attackElement.getDamageMultiplier(defenseElement);
    }

    // 착용한 무기를 반영한 공격력 계산 로직
    private static int calculateTotalAttackPower(Character attacker, Weapon weapon) {
        int weaponBonus = (weapon != null)
                ? weapon.getBonusDamage() : 0;
        return attacker.getEffectiveStrength()
                + attacker.getEquipment().getTotalStatBonus(StatType.BONUS_DAMAGE)
                + weaponBonus;
    }

    // 기력 소모량 계산 및 검증 로직
    private static void calculateConsumedStamina(Character attacker, Weapon weapon) {
        // 공격 주체는 맨손 공격일 때 5의 스태미나를, 장착 무기가 있으면 그 무기의 스태미나 소모도 수치만큼의 스태미나를 소모하여 공격함. 스태미너 부족시 처리 로직 및 공격 후 소모된 스태미너 차감
        int requiredWeaponStamina = (weapon != null)
                ? weapon.getStaminaCost() : 5;

        if (attacker.getCurrentStamina() < requiredWeaponStamina) {
            throw new GameRuleException(ErrorCode.INSUFFICIENT_STAMINA,
                    attacker.getName() + "은(는) 기력이 부족합니다! (필요: " + requiredWeaponStamina + ", 현재: " + attacker.getCurrentStamina() + ")"
            );
        }

        attacker.consumeStamina(requiredWeaponStamina);
    }

}
