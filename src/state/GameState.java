package state;

public interface GameState {

    void onEnter(GameContext context);
    void handleInput(GameContext context, String command);
    void onExit(GameContext context);

}
