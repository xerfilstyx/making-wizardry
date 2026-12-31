package combat;

import character.Character;
import event.EventBus;
import event.LevelUpEvent;
import exception.ErrorCode;
import exception.GameRuleException;

public class ProgressionService {

    public static int getRequiredExp(int currentLevel) {
        // 각 레벨에 대응되는 요구 경험치를 계산하는 로직
        return 100 * currentLevel;
    }

    public static void awardExp(Character target, int gainedExp) {

        // 대상 캐릭터의 유효성 검사
        if (!target.isAlive()) {
            throw new GameRuleException(
                    ErrorCode.DEAD_ACTION, "사망한 캐릭터는 경험치를 얻을 수 없습니다."
            );
        }

        target.addExp(gainedExp);

        // 경험치 획득 후 레벨 산정
        while (target.getExp() >= getRequiredExp(target.getLevel())) {

            int requiredExp = getRequiredExp(target.getLevel());
            target.consumeExpForLevelUp(requiredExp);

            // 기본 성장치(hp=12, mp=10, stam=8, str=3, intel=3, spd=2)에 race, profession 배율을 곱한 값으로 증가량을 산출
            int hpGain = (int) Math.max(1,
                    Math.round(12 * target.getRace().getHpMultiplier() * target.getProfession().getHpMultiplier())
            );
            int mpGain = (int) Math.max(1,
                    Math.round(10 * target.getRace().getMpMultiplier() * target.getProfession().getMpMultiplier())
            );
            int stamGain = 8; // 스태미너는 현재 종족, 직업별 멀티플이 없음
            int strGain = (int) Math.max(1,
                    Math.round(3 * target.getRace().getStrengthMultiplier() * target.getProfession().getStrengthMultiplier())
            );
            int intGain = (int) Math.max(1,
                    Math.round(3 * target.getRace().getIntelligenceMultiplier() * target.getProfession().getIntelligenceMultiplier())
            );
            int spdGain = (int) Math.max(1,
                    Math.round(2 * target.getRace().getSpeedMultiplier() * target.getProfession().getSpeedMultiplier())
            );

            // applyLevelUp 메서드 실행으로 레벨업 능력치 보정
            target.applyLevelUp(hpGain, mpGain, stamGain, strGain, intGain, spdGain);
            Spell gainedSpell = target.applyLevelUpSpells();

            // 레벨업 내용을 이벤트 버스를 통해 알림
            EventBus.publish(new LevelUpEvent(
                    target.getName(), target.getLevel(),
                    hpGain, mpGain, stamGain, strGain, intGain, spdGain,
                    gainedSpell
            ));

        }

    }

}
