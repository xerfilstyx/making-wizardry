package state;

import character.Character;
import character.Party;
import combat.*;

import java.util.List;
import java.util.PriorityQueue;

public class CombatState implements GameState {

    private final Party monsterParty;
    private final int totalExpReward;

    public CombatState(Encounter encounter) {
        this.monsterParty = encounter.monsterParty();
        this.totalExpReward = encounter.totalExpReward();
    }

    @Override
    public void onEnter(GameContext context) {

        System.out.println("\n⚔️⚔️⚔️ [전투 모드 돌입] ⚔️⚔️⚔️");
        System.out.println("몬스터 무리가 나타났습니다!");
        monsterParty.printPartyStatus();
        System.out.println("명령어를 입력하세요: [FIGHT] 1라운드 교전 / [RETREAT] 도주");

    }

    @Override
    public void handleInput(GameContext context, String command) {

        switch (command.toUpperCase()) {

            case "FIGHT" -> {

                System.out.println("\n--- [전투 라운드 시작] ---");
                Party playerParty = context.getPlayerParty();

                // 1. 턴 우선순위 큐 생성
                PriorityQueue<TurnEntry> turnQueue = new PriorityQueue<>();

                for (Character p : playerParty.getMembers()) {
                    if (p.isAlive()) turnQueue.add(new TurnEntry(p, p.getEffectiveSpeed() + (int)(Math.random() * 6 + 1)));
                }

                for (Character m : monsterParty.getMembers()) {
                    if (m.isAlive()) turnQueue.add(new TurnEntry(m, m.getEffectiveSpeed() + (int)(Math.random() * 6 + 1)));
                }

                // 2. 턴 실행 루프
                int turn = 1;

                while (!turnQueue.isEmpty()) {

                    TurnEntry entry = turnQueue.poll();
                    Character attacker = entry.actor();

                    // [방어 1] 턴이 돌아왔는데 앞선 공격에 이미 사망했다면 행동 불가!
                    if (!attacker.isAlive()) continue;

                    boolean isMonster = monsterParty.getMembers().contains(attacker);
                    Character target = isMonster ? playerParty.getFrontTarget() : monsterParty.getFrontTarget();

                    // [방어 2] 때릴 타겟이 없다면 (전멸 상태라면) 루프 탈출
                    if (target == null) break;

                    try {
                        System.out.println("\n--- [제 [" + turn +"] 라운드] ---");
                        List<AttackResult> results = CombatEngine.executeAttack(attacker, target);
                        turn++;
                    } catch (Exception e) {
                        System.out.println("⚠️ " + e.getMessage());
                    }

                }

                // 3. 전투 종료 판정
                if (monsterParty.isAllWipedOut()) {
                    System.out.println("\n🎉 [전투 승리!] 모든 적을 물리쳤습니다! 총 " + totalExpReward + " EXP를 획득하였습니다.");

                    // 전투 승리 판정시 살아남은 아군 파티에게 경험치 분배
                    int alivePlayersCount = (int) playerParty.getMembers().stream()
                            .filter(Character::isAlive).count();
                    int expAwardPerPlayer = Math.max(1, totalExpReward / Math.max(1, alivePlayersCount));

                    for (Character p : playerParty.getMembers()) {
                        if (p.isAlive()) ProgressionService.awardExp(p, expAwardPerPlayer);
                    }

                    context.changeState(new ExplorationState()); // 탐험 상태로 복귀!
                } else if (playerParty.isAllWipedOut()) {
                    System.out.println("\n💀 [전멸...] 아군 파티가 모두 쓰러졌습니다. Game Over.");
                    context.processInput("QUIT");
                } else {
                    System.out.println("\n치열한 공방이 이어집니다! 다음 행동을 선택하세요. [FIGHT / RETREAT]");
                }
            }

            case "RETREAT" -> {
                System.out.println("\n💨 파티원들이 비명을 지르며 뒤쪽 복도로 도망칩니다!");
                context.changeState(new ExplorationState()); // 탐험 상태로 복귀!
            }

            default -> System.out.println("❌ 전투 중에는 [FIGHT] 또는 [RETREAT]만 가능합니다!");

        }

    }

    @Override
    public void onExit(GameContext context) {

        System.out.println("🛡️ 칼날의 부딪힘이 멎고 주변이 다시 고요해집니다.");

    }
}
