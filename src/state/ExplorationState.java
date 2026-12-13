package state;

import character.Character;
import character.Party;
import combat.EncounterService;
import world.*;

import java.util.List;

public class ExplorationState implements GameState {

    // 현재 방향 입력을 기다리는 중인지 기억하는 플래그
    // private boolean isAwaitingDirection = false;

    public void commandInformer() {
        System.out.println("실행 가능 명령어: [W] 전진, [S] 후진, [A] 좌회전, [D] 우회전, [M] 지도, [R] 휴식, [F] 전투");
    }

    @Override
    public void onEnter(GameContext context) {

        System.out.println("🧭 [탐험 모드] 어두컴컴한 던전 복도를 걷고 있습니다...");
        context.getPlayerParty().printPartyStatus();
        renderFirstPersonView(context);     // 진입 시 눈앞의 시야 출력
        commandInformer();

    }

    @Override
    public void handleInput(GameContext context, String command) {

        List<Character> partyMembers = context.getPlayerParty().getMembers();
        String input = command.toUpperCase().trim();

        /*
        // 방향/조작 입력 대기 중일 때의 처리
        if (isAwaitingDirection) {
            handleDirectionInput(context, input);
            isAwaitingDirection = false; // 방향 처리가 끝났으니 대기 해제!
            return;
        }

        switch (input) {

            case "MOVE" -> {
                System.out.println("\n👣 어떤 행동을 합니까?");
                System.out.println("입력 가능: [W] 전진 / [S] 후진 / [A] 좌회전 / [D] 우회전");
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
         */

            switch (input) {

                case "W" -> handleDirectionInput(context, "W");
                case "S" -> handleDirectionInput(context, "S");
                case "A" -> handleDirectionInput(context, "A");
                case "D" -> handleDirectionInput(context, "D");
                case "M" -> {
                    System.out.println("\n 현재 던전의 위치를 표시합니다.");
                    context.getDungeonMap().printDungeonMap(context.getPlayerX(), context.getPlayerY());
                    commandInformer();
                }
                case "R" -> {
                    System.out.println("\n🏕️ 모닥불을 피우고 잠시 휴식을 취합니다... (체력과 기력 소폭 회복)");
                    for (Character c : context.getPlayerParty().getMembers()) {
                        if (c.isAlive()) {
                            c.recoverStamina(15);
                            c.heal(15);
                        }
                    }
                }

                default -> System.out.println("❌ 알 수 없는 탐험 명령어입니다.");

            }

    }

    @Override
    public void onExit(GameContext context) {

        System.out.println("⚠️ 발소리가 멈추고 던전에 날카로운 살기가 감돕니다!");

    }

    // 이동(W/S)과 회전(A/D)을 명확히 분리한 헬퍼 메서드
    private void handleDirectionInput(GameContext context, String action) {

        Direction currentDir = context.getPlayerDirection();

        // 1. 회전 처리: A, D 입력시 제자리에서 시계(반대)방향 회전하고, 좌표 변경 없음(=인카운터 없음)
        if (action.equalsIgnoreCase("A")) {
            Direction newDir = currentDir.turnLeft();
            context.setPlayerDirection(newDir);
            System.out.println("\n🔄 고개를 왼쪽으로 돌렸습니다. (현재 시선: [" + newDir.getDisplayName() + "]쪽)");
            renderFirstPersonView(context);
            commandInformer();
            return;
        }

        if (action.equalsIgnoreCase("D")) {
            Direction newDir = currentDir.turnRight();
            context.setPlayerDirection(newDir);
            System.out.println("\n🔄 고개를 오른쪽으로 돌렸습니다. (현재 시선: [" + newDir.getDisplayName() + "]쪽)");
            renderFirstPersonView(context);
            commandInformer();
            return;
        }

        // 2. 이동 처리: W, S 입력시 시선 단위 벡터에 따른 위치 이동

        int targetX = context.getPlayerX();
        int targetY = context.getPlayerY();

        if (action.equalsIgnoreCase("W")) {
            targetX += currentDir.getDx();
            targetY += currentDir.getDy();
            System.out.print("\n👣 [" + currentDir.getDisplayName() + "]쪽을 향해 한 걸음 전진합니다.");
        } else if (action.equalsIgnoreCase("S")) {
            targetX -= currentDir.getDx();
            targetY -= currentDir.getDy();
            System.out.print("\n👣 조심스럽게 뒤로 한 걸음 물러섭니다.");
        } else {
            System.out.println("\n❌ 잘못된 조작입니다. (W, S, A, D 중 입력)");
            commandInformer();
            return;
        }

        // 벽 충돌 검사 및 이동 처리
        if (!context.getDungeonMap().isWalkable(targetX, targetY)) {
            System.out.println("\n💥 쿵! 단단한 돌벽에 부딪혔습니다! 앞으로 나아갈 수 없습니다.");
            commandInformer();
            return;
        }

        // 좌표 갱신
        context.setPlayerX(targetX);
        context.setPlayerY(targetY);
        System.out.println(" (현재 위치: " + targetX + ", " + targetY + ")");

        // 몬스터 파티 인카운터 서비스와 몬스터 팩토리로 랜덤한 몬스터 파티 생성(40%의 확률)
        if (Math.random() * 100 <= 40) {
            System.out.println("\n⚠️ 발소리를 듣고 어둠 속에서 광란에 찬 웃음소리가 울려 퍼집니다!");
            Party monsterParty = EncounterService.generateEncounter(3);
            context.changeState(new CombatState(monsterParty));
        } else {
            System.out.println("\n👣 발걸음을 옮긴 곳에는 알 수 없는 정적만이 가득합니다.");
            renderFirstPersonView(context);
            commandInformer();
        }

    }

    // [1인칭 시야 렌더러] 내 시선 방향 바로 앞 칸(Front 1)을 투시하여 풍경 묘사
    private void renderFirstPersonView(GameContext context) {

        AsciiViewportRenderer.render(context.getDungeonMap(), context.getPlayerX(), context.getPlayerY(), context.getPlayerDirection());

    }

}
