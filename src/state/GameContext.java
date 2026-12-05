package state;

import character.Party;

public class GameContext {

    private final Party playerParty;
    private GameState currentState;
    private boolean isRunning;

    public GameContext(Party playerParty, GameState initialState) {
        this.playerParty = playerParty;
        this.isRunning = true;
        changeState(initialState);
    }

    public void changeState(GameState nextState) {

        // 기존 게임 상태를 정리
        if (this.currentState != null) { this.currentState.onExit(this); }

        this.currentState = nextState;
        System.out.println("🔄 [시스템 상태 전환] -> " + nextState.getClass().getSimpleName());

        // 새로운 게임 상태를 시작
        this.currentState.onEnter(this);

    }

    public void processInput(String command) {

        if (command.equalsIgnoreCase("QUIT")) {
            this.isRunning = false;
            System.out.println("게임을 종료합니다.");
            return;
        }

        // 현재의 상태 객체에게 사용자 입력 명령어 처리를 위임
        this.currentState.handleInput(this, command);

    }

    public Party getPlayerParty() { return playerParty; }
    public boolean isRunning() { return isRunning; }

}
