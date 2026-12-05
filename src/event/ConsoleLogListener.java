package event;

public class ConsoleLogListener implements GameEventListener {

    @Override
    public void onEvent(GameEvent event) {

        // 이벤트 패턴 매칭을 통해 종류별로 다른 대응
        if (event instanceof AttackEvent attack) {

            if (attack.hasAdvantage()) {
                System.out.println("★ [상성 우위] 효과적인 속성 공격이 작렬했습니다!");
            }

            System.out.println("📢 [전투 로그] " + attack.attackerName() + "이(가) " +
                    attack.targetName() + "에게 " + attack.damage() + "의 피해를 입혔습니다.");

            if (attack.isTargetKilled()) {
                System.out.println("☠️ [사망] " + attack.targetName() + "이(가) 전사했습니다!");
            }

        }

    }

}
