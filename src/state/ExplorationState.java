package state;

import character.Character;
import character.Party;
import combat.EncounterService;
import world.DungeonMap;

public class ExplorationState implements GameState {

    // 현재 방향 입력을 기다리는 중인지 기억하는 플래그
    private boolean isAwaitingDirection = false;

    public void commandInformer() {
        System.out.println("실행 가능 명령어: [MOVE] 이동, [MAP] 지도 보기, [REST] 휴식, [QUIT] 종료");
    }

    @Override
    public void onEnter(GameContext context) {

        System.out.println("\n==================================================");
        System.out.println("🧭 [탐험 모드] 어두컴컴한 던전 복도를 걷고 있습니다...");
        context.getPlayerParty().printPartyStatus();
        commandInformer();
        System.out.println("==================================================");

    }

    @Override
    public void handleInput(GameContext context, String command) {

        String input = command.toUpperCase().trim();

        if (isAwaitingDirection) {
            handleDirectionInput(context, input);
            isAwaitingDirection = false; // 방향 처리가 끝났으니 대기 해제!
            return;
        }

        switch (input) {

            case "MOVE" -> {
                System.out.println("\n👣 어느 방향으로 이동합니까?");
                System.out.println("실행 가능 방향: [EAST] 동쪽 / [WEST] 서쪽 / [SOUTH] 남쪽 / [NORTH] 북쪽");
                this.isAwaitingDirection = true; // [플래그 ON!] "다음 입력은 방향으로 해석해라!"
            }

            case "MAP" -> {
                System.out.println("\n 현재 던전의 위치를 표시합니다.");
                context.getDungeonMap().printDungeonMap(context.getPlayerX(), context.getPlayerY());
                commandInformer();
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

    // 방향 입력을 전담 처리하는 헬퍼 메서드
    private void handleDirectionInput(GameContext context, String direction) {

        int targetX = context.getPlayerX();
        int targetY = context.getPlayerY();

        switch (direction) {

            case "NORTH", "N" -> targetY -= 1;
            case "SOUTH", "S" -> targetY += 1;
            case "WEST", "W"  -> targetX -= 1;
            case "EAST", "E"  -> targetX += 1;
            default -> {
                System.out.println("❌ 잘못된 방향입니다. 이동을 취소합니다.");
                return;
            }

        }

        // 벽 충돌 검사 및 이동 처리
        if (!context.getDungeonMap().isWalkable(targetX, targetY)) {
            System.out.println("💥 쿵! 단단한 돌벽에 부딪혔습니다! 앞으로 나아갈 수 없습니다.");
            return;
        }

        // 좌표 갱신
        context.setPlayerX(targetX);
        context.setPlayerY(targetY);
        System.out.println("👣 " + direction + " 방향으로 발걸음을 옮깁니다. (현재 좌표: " + targetX + ", " + targetY + ")");

        // 몬스터 파티 인카운터 서비스와 몬스터 팩토리로 랜덤한 몬스터 파티 생성(40%의 확률)
        if (Math.random() * 100 <= 40) {
            System.out.println("\n⚠️ 발소리를 듣고 어둠 속에서 광란에 찬 웃음소리가 울려 퍼집니다!");
            Party monsterParty = EncounterService.generateEncounter(3);
            context.changeState(new CombatState(monsterParty));
        } else {
            System.out.println("\n👣 발걸음을 옮긴 곳에는 알 수 없는 정적만이 가득합니다.");
            commandInformer();
        }

    }

}
