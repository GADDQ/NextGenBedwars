package top.earthstudio.nextgenbedwars.core.statement;

import org.bukkit.Bukkit;

import top.earthstudio.nextgenbedwars.api.game.GameInstance;
import top.earthstudio.nextgenbedwars.api.game.GameState;
import top.earthstudio.nextgenbedwars.api.game.event.BedwarsGameStateChangedEvent;
import top.earthstudio.nextgenbedwars.api.statement.StateManager;

public class StateManagerImpl implements StateManager {
    private GameInstance gameInstance;
    private GameState gameState;

    public StateManagerImpl(GameInstance gameInstance) {
        this.gameInstance = gameInstance;
        if (gameInstance.isEditMode())
            this.gameState = GameState.EDITING;
        else
            this.gameState = GameState.WAITING;
    }

    @Override
    public void setState(GameState gameState) {
        if (this.gameState == gameState)
            return;
        if (gameState == GameState.EDITING || this.gameState == GameState.EDITING)
            return;

        this.gameState = gameState;
        Bukkit.getPluginManager().callEvent(new BedwarsGameStateChangedEvent(gameInstance, gameState));
    }

    @Override
    public GameState getState() {
        return this.gameState;
    }

    @Override
    public void shutdown() {
        gameInstance = null;

        gameState = null;
    }
}
