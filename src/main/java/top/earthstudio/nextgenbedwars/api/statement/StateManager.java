package top.earthstudio.nextgenbedwars.api.statement;

import top.earthstudio.nextgenbedwars.api.game.GameState;
import top.earthstudio.nextgenbedwars.api.game.IGameSubSystem;

public interface StateManager extends IGameSubSystem {
    @Override
    default void update() {}

    void setState(GameState gameState);
    GameState getState();
}
