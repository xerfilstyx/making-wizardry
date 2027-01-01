package combat;

import character.Character;
import character.*;
import event.*;
import exception.*;
import item.*;

import java.util.*;

// 위저드리 8의 전투 메커니즘을 담당하는 클래스로, 공격, 스태미너 소모, 속성 상성, 방어력 감쇄 등 전투 수치와 관련된 모든 로직을 계산하는 역할

public class CombatEngine {

    public static List<AttackResult> castHealingSpell(Character caster, Character singleTarget, Spell spell, Party allyParty) {

        // 1. 시전자의 생존 및 마법 습득 여부 검증
        if (!caster.isAlive()) {
            throw new GameRuleException(
                    ErrorCode.DEAD_ACTION, caster.getName() + " 은(는) 사망한 상태입니다."
            );
        }

        if (!caster.knowSpell(spell)) {
            throw new GameRuleException(ErrorCode.SPELL_NOT_LEARNED);
        }

        // 2. 마법의 대상 검증: 마법 대상이 모든 적 / 단일 적인 경우 예외 처리
        if (spell.getTargetType() == SpellTargetType.ALL_ENEMIES || spell.getTargetType() == SpellTargetType.SINGLE_ENEMY) {
            throw new GameRuleException(ErrorCode.INVALID_SPELL_TARGET);
        }

        // 3. 단일 대상 마법일 때만 singleTarget 검사 (null과 사망 메시지 분리!)
        if (spell.getTargetType() == SpellTargetType.SINGLE_ALLY) {
            if (singleTarget == null) {
                throw new GameRuleException(ErrorCode.INVALID_SPELL_TARGET, "단일 치유 마법의 대상이 지정되지 않았습니다.");
            }
            if (!singleTarget.isAlive()) {
                throw new GameRuleException(ErrorCode.DEAD_ACTION, "이미 쓰러진 대상을 치유할 수 없습니다.");
            }
        }

        // 4. 광역 마법일 때만 allyParty 검사
        if (spell.getTargetType() == SpellTargetType.ALL_ALLIES) {
            if (allyParty == null || allyParty.isAllWipedOut()) {
                throw new GameRuleException(ErrorCode.PARTY_WIPED_OUT, "치유할 아군 파티가 없거나 전멸한 상태입니다.");
            }
        }

        // 5. 마나 부족 검사
        if (caster.getCurrentMp() < spell.getMpCost()) {
            throw new GameRuleException(ErrorCode.INSUFFICIENT_MANA);
        }

        // 6. 모든 검증을 통과했으므로 마나 딱 1회 차감!
        caster.consumeMp(spell.getMpCost());

        // 7. 마법 실행 (castSingleSpell 내부의 consumeMp는 제거된 상태여야 함!)
        List<AttackResult> results = new ArrayList<>();
        if (spell.getTargetType() == SpellTargetType.SINGLE_ALLY) {
            results.add(castSingleHealingSpell(caster, singleTarget, spell));
        } else if (spell.getTargetType() == SpellTargetType.ALL_ALLIES) {
            for (Character ally : allyParty.getMembers()) {
                if (!ally.isAlive()) continue;
                results.add(castSingleHealingSpell(caster, ally, spell));
            }
        }

        return results;

    }

    // 치유 마법 시전 로직을 보조할 전담 헬퍼 메서드
    private static AttackResult castSingleHealingSpell(Character caster, Character target, Spell spell) {

        // 마법 위력 계산: 치유 마법은 지능 수치의 1.75배 가산
        int healingSpellPower = spell.getBasePower() + (int) (caster.getEffectiveIntelligence() * 1.75);

        // 캐릭터 객체에 최종 회복량을 전달하여 치유
        target.heal(healingSpellPower);

        return new AttackResult(caster.getName(), target.getName(), healingSpellPower, 1.0, !target.isAlive());

    }

    public static List<AttackResult> castOffensiveSpell(Character caster, Character singleTarget, Spell spell, Party enemyParty) {

        // 1. 시전자의 생존 및 마법 습득 여부 검증
        if (!caster.isAlive()) {
            throw new GameRuleException(
                    ErrorCode.DEAD_ACTION, caster.getName() + " 은(는) 사망한 상태입니다."
            );
        }

        if (!caster.knowSpell(spell)) {
            throw new GameRuleException(ErrorCode.SPELL_NOT_LEARNED);
        }

        // 2. 마법의 대상 검증: 마법 대상이 모든 동료 / 단일 동료인 경우 예외 처리
        if (spell.getTargetType() == SpellTargetType.ALL_ALLIES || spell.getTargetType() == SpellTargetType.SINGLE_ALLY) {
            throw new GameRuleException(ErrorCode.INVALID_SPELL_TARGET);
        }

        // 3. 단일 대상 마법일 때만 singleTarget 검사 (null과 사망 메시지 분리!)
        if (spell.getTargetType() == SpellTargetType.SINGLE_ENEMY) {
            if (singleTarget == null) {
                throw new GameRuleException(ErrorCode.INVALID_SPELL_TARGET, "단일 공격 마법의 대상이 지정되지 않았습니다.");
            }
            if (!singleTarget.isAlive()) {
                throw new GameRuleException(ErrorCode.DEAD_ACTION, "이미 쓰러진 대상을 공격할 수 없습니다.");
            }
        }

        // 4. 광역 마법일 때만 enemyParty 검사
        if (spell.getTargetType() == SpellTargetType.ALL_ENEMIES) {
            if (enemyParty == null || enemyParty.isAllWipedOut()) {
                throw new GameRuleException(ErrorCode.PARTY_WIPED_OUT, "공격할 적 파티가 없거나 전멸한 상태입니다.");
            }
        }

        // 5. 마나 부족 검사
        if (caster.getCurrentMp() < spell.getMpCost()) {
            throw new GameRuleException(ErrorCode.INSUFFICIENT_MANA);
        }

        // 6. 모든 검증을 통과했으므로 마나 딱 1회 차감!
        caster.consumeMp(spell.getMpCost());

        // 7. 마법 실행 (castSingleSpell 내부의 consumeMp는 제거된 상태여야 함!)
        List<AttackResult> results = new ArrayList<>();
        if (spell.getTargetType() == SpellTargetType.SINGLE_ENEMY) {
            results.add(castSingleSpell(caster, singleTarget, spell));
        } else if (spell.getTargetType() == SpellTargetType.ALL_ENEMIES) {
            for (Character enemy : enemyParty.getMembers()) {
                if (!enemy.isAlive()) continue;
                results.add(castSingleSpell(caster, enemy, spell));
            }
        }

        return results;

    }

    // castOffensiveSpell()을 보조하는 헬퍼 메서드
    private static AttackResult castSingleSpell(Character caster, Character target, Spell spell) {

        // 마법 위력 계산: 지능 수치의 1.5배 가산
        int spellPower = spell.getBasePower() + (int) (caster.getEffectiveIntelligence() * 1.5);

        // 속성 배율 및 최종 피해량 계산
        double elementMultiplier = calculateSpellElementMultiplier(target, spell);
        int finalSpellDamage = calculateFinalSpellDamage(target, spellPower, elementMultiplier);

        // 캐릭터 객체에 최종 피해량을 전달하여 적용
        target.applyDamage(finalSpellDamage);

        return new AttackResult(caster.getName(), target.getName(), finalSpellDamage, elementMultiplier, !target.isAlive());

    }

    // 시전자의 주문, 방어자가 착용한 방어구의 속성 우위에 따른 속성 배율 계산
    private static double calculateSpellElementMultiplier(Character target, Spell spell) {
        // 맨손 공격인 경우 NORMAL 속성 부여
        ElementType attackElement = (spell != null)
                ? spell.getElement() : ElementType.NORMAL;
        ElementType defenseElement = (target.getEquipment().getDefenseElement() != null)
                ? target.getEquipment().getDefenseElement() : ElementType.NORMAL;
        return attackElement.getDamageMultiplier(defenseElement);
    }

    // 주문의 공격력 및 속성 배율, 방어자 방어력에 따른 최종 피해량 계산
    private static int calculateFinalSpellDamage(Character target, int spellPower, double elementMultiplier) {
        int calculatedSpellDamage = (int) (spellPower * elementMultiplier);
        int defense = Math.max(target.getEquipment().getTotalDefense(), 0);
        // 물리 방어력의 1/3만 차감하여 최종 피해량 계산
        return Math.max(1, calculatedSpellDamage - defense / 3);
    }

    public static List<AttackResult> executeAttack(Character attacker, Character target) {

        // 생존 여부 검증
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

        // 공격자의 상태이상(마비)시 공격 불가
        if (attacker.hasStatus(StatusEffect.PARALYSIS)) {
            throw new GameRuleException(
                    ErrorCode.PARALYZED, target.getName() + "은(는) 마비 상태에서 행동할 수 없습니다."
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

        boolean isHit = calculateAttackHitChance(attacker, target);
        double elementMultiplier = 1.0;
        int finalDamage = 0;
        boolean isCritical = false;

        // 공격 적중 여부 판단
        if (isHit) {
            // 공격력 계산
            int totalAttackPower = (int) (calculateTotalAttackPower(attacker, weapon) * damageScale);
            // 공격력 속성 계산
            elementMultiplier = calculateElementMultiplier(target, weapon);
            // 최종 공격력 계산
            finalDamage = calculateFinalDamage(target, totalAttackPower, elementMultiplier);
            // 산정된 데미지는 일정 확률로 크리티컬 데미지 처리
            isCritical = calculateAttackCriticalChance(attacker);
            if (isCritical) {
                finalDamage = (int) (finalDamage * 1.5);
            }
        }

        // 대상에 최종 공격력 피해. 적중하지 않으면(!isHit) 0 데미지 계산
        target.applyDamage(finalDamage);

        // 공격 DTO 및 이벤트 발송
        AttackResult result = new AttackResult(attacker.getName(), target.getName(),
                isHit, isCritical, finalDamage, elementMultiplier, !target.isAlive());

        // 타격할 때마다 이벤트 버스에 방송! (1타면 1번, 2타면 2번 로그가 알아서 찍힘!)
        EventBus.publish(new AttackEvent(
                result.attackerName(), result.targetName(),
                result.isHit(), result.isCritical(), result.damage(),
                result.hasElementalAdvantage(), result.isTargetKilled()
        ));

        return result;

    }

    // 공격자와 방어자의 속도를 고려하여 기본 85%, 최소 30%, 최대 98%로 랜덤한 적중 계산
    private static boolean calculateAttackHitChance(Character attacker, Character target) {
        double rawChance = 85.0 + (attacker.getEffectiveSpeed() - target.getEffectiveSpeed()) * 1.5;    // 기본 85% 확률
        double hitChance = Math.clamp(rawChance, 30.0, 98.0);   // 최소 30%, 최대 98%의 확률 내에서 적중 확률 계산
        return (Math.random() * 100) < hitChance;
    }

    // 공격자의 공격이 크리티컬인지를 계산. 도둑 직업은 25%, 나머지는 10%
    private static boolean calculateAttackCriticalChance(Character attacker) {
        double criticalChance = (attacker.getProfession().equals(Profession.ROGUE))
                ? 25.0 : 10.0;
        return Math.random() * 100 < criticalChance;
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
