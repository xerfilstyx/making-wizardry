package event;

import combat.Spell;

public class ConsoleLogListener implements GameEventListener {

    @Override
    public void onEvent(GameEvent event) {

        // 이벤트 패턴 매칭을 통해 종류별로 다른 대응
        if (event instanceof AttackEvent attack) {

            if (attack.hasAdvantage()) {
                System.out.println("★ [상성 우위] 효과적인 속성 공격이 작렬했습니다!");
            }

            if (attack.isHit()) {
                if (attack.isCritical()) {
                    System.out.println("📢 [전투 로그] " + attack.attackerName() + "이(가) " +
                            attack.targetName() + "에게 " + attack.damage() + "의 [치명타] 피해를 입혔습니다!");
                } else {
                    System.out.println("📢 [전투 로그] " + attack.attackerName() + "이(가) " +
                            attack.targetName() + "에게 " + attack.damage() + "의 피해를 입혔습니다.");
                }
            } else {
                System.out.println("📢 [전투 로그] " + attack.attackerName() + "의 " +
                        attack.targetName() + "(으)로의 공격이 빗나갔습니다!");
            }


            if (attack.isTargetKilled()) {
                System.out.println("☠️ [사망] " + attack.targetName() + "이(가) 전사했습니다!");
            }

        }

        if (event instanceof LevelUpEvent lvl) {

            System.out.println("🎉 [레벨 업!] " + lvl.characterName() + "이(가) [Lv. " + lvl.newLevel() + "]에 도달했습니다!");

            if (lvl.unlockedSpell() instanceof Spell spell) {
                System.out.println("다음의 마법을 습득하였습니다: " + spell.getDisplayName());
            }

        }

        if (event instanceof StatusEvent status) {



        }

    }

}
