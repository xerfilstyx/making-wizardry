package state;

import character.Character;
import character.Party;
import character.Profession;

public class ExplorationState implements GameState {

    @Override
    public void onEnter(GameContext context) {

        System.out.println("\n==================================================");
        System.out.println("🧭 [탐험 모드] 어두컴컴한 던전 복도를 걷고 있습니다...");
        context.getPlayerParty().printPartyStatus();
        System.out.println("명령어를 입력하세요: [MOVE] 앞으로 전진 / [REST] 휴식 / [QUIT] 종료");
        System.out.println("==================================================");

    }

    @Override
    public void handleInput(GameContext context, String command) {

        switch (command.toUpperCase()) {

            case "MOVE" -> {
                System.out.println("\n👣 발걸음을 앞으로 옮깁니다... 바닥에서 덜컥하는 소리가 납니다!");

                // 몬스터 파티 조우! (실제 고블린 몬스터 2마리 스폰)
                Party monsterParty = new Party();
                Character goblin1 = new Character("고블린 정찰병", Profession.ROGUE,40, 10, 40, 12);
                Character goblin2 = new Character("고블린 투사", Profession.FIGHTER, 60, 14, 50, 7);
                monsterParty.addMember(goblin1);
                monsterParty.addMember(goblin2);

                // [상태 전환] 전투 상태로 진입!
                context.changeState(new CombatState(monsterParty));
            }

            case "REST" -> {
                System.out.println("\n🏕️ 모닥불을 피우고 잠시 휴식을 취합니다... (체력과 기력 소폭 회복)");
                for (Character c : context.getPlayerParty().getMembers()) {
                    if (c.isAlive()) {
                        c.recoverStamina(15);
                        c.heal(15);
                    }
                }
            }

            default -> System.out.println("❌ 알 수 없는 탐험 명령어입니다. (MOVE, REST 중 입력)");

        }

    }

    @Override
    public void onExit(GameContext context) {

        System.out.println("⚠️ 발소리가 멈추고 던전에 날카로운 살기가 감돕니다!");

    }

}
