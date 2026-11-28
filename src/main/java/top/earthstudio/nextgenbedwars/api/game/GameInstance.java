package top.earthstudio.nextgenbedwars.api.game;

import net.kyori.adventure.text.Component;

import org.bukkit.World;

import java.util.UUID;

@SuppressWarnings("unused")
public interface GameInstance {
    UUID getWorldUUID();
    Component getDisplayName();
    Game getGame();
    World getWorld();
    boolean isEditMode();
    boolean isReady();
    void saveGame();
    UUID getUUID();

    <T extends IGameSubSystem> T get(Class<T> type);
    <T extends IGameSubSystem> void inject(Class<T> type, SubSystemConstructor<T> constructor);
    <T extends IGameSubSystem> void eject(Class<T> type);
}
