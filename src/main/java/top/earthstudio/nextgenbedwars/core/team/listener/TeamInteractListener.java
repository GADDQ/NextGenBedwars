package top.earthstudio.nextgenbedwars.core.team.listener;

import net.kyori.adventure.text.Component;

import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

import top.earthstudio.nextgenbedwars.api.game.GameInstance;
import top.earthstudio.nextgenbedwars.api.game.GameState;
import top.earthstudio.nextgenbedwars.api.statement.StateManager;
import top.earthstudio.nextgenbedwars.api.team.Team;
import top.earthstudio.nextgenbedwars.api.team.TeamManager;
import top.earthstudio.nextgenbedwars.api.team.event.BedwarsBedBrokenEvent;
import top.earthstudio.nextgenbedwars.api.util.BlockUtil;

import java.util.List;

public final class TeamInteractListener implements Listener {
    private final GameInstance gameInstance;
    private final TeamManager teamManager;

    public TeamInteractListener(TeamManager teamManager, GameInstance gameInstance) {
        this.gameInstance = gameInstance;
        this.teamManager = teamManager;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerFight(EntityDamageByEntityEvent event) { // TODO: config to enable / disable
        if (event.getEntity().getWorld() != gameInstance.getWorld()) return;

        if (gameInstance.get(StateManager.class).getState() != GameState.PLAYING) {
            event.setCancelled(true);
            return;
        }

        Player attacker;

        if (event.getDamager() instanceof Player p) {
            attacker = p;
        } else if (event.getDamager() instanceof Projectile proj) { // TODO: config to enable / disable
            // 如果是药水实体，不拦截
            if (proj instanceof ThrownPotion) {
                return;
            }

            if (proj.getShooter() instanceof Player p) {
                attacker = p;
            } else {
                return;
            }
        } else {
            return;
        }

        if (!(event.getEntity() instanceof Player victim)) {
            return;
        }

        Team teamA = teamManager.get(attacker);
        Team teamB = teamManager.get(victim);

        if (teamA == null || teamB == null)
            return;

        if (teamA == teamB)
            event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.getBlock().getWorld() != gameInstance.getWorld()) return;

        if (gameInstance.get(StateManager.class).getState() != GameState.PLAYING) { // TODO: FIXME!!! THIS NEED MOVE TO ANOTHER LISTENER AND PREVENT BLOCK PLACE!
            event.setCancelled(true);
            return;
        }

        Player player = event.getPlayer();
        Team team = teamManager.get(player);
        if (team == null)
            return;

        Block block = event.getBlock();
        if (!Tag.BEDS.isTagged(block.getType()))
            return;

        long blockLong = BlockUtil.asLong(block);
        if (team.bedBlockLongs.firstLong() == blockLong || team.bedBlockLongs.secondLong() == blockLong) {
            player.sendMessage(Component.translatable("nextgenbedwars.team.cannot_break_self_team_bed"));
            event.setCancelled(true);
            return;
        }

        List<Team> teamList = teamManager.getAll();
        for (Team targetTeam : teamList) {
            if (targetTeam == team)
                continue;

            if (targetTeam.bedBlockLongs.firstLong() == blockLong || targetTeam.bedBlockLongs.secondLong() == blockLong) {
                BedwarsBedBrokenEvent sendEvent = new BedwarsBedBrokenEvent(gameInstance, targetTeam, player);

                Bukkit.getPluginManager().callEvent(sendEvent);

                if (sendEvent.isCancelled()) {
                    event.setCancelled(true);
                    return;
                }

                event.setDropItems(false);

                if (!targetTeam.isBedAlive) // TODO: this is a temp fix, need destroy empty team bed at beginning
                    return;

                targetTeam.isBedAlive = false;

                player.getWorld().sendMessage(Component.translatable("nextgenbedwars.team.bed_destroy_by_player", targetTeam.displayName, player.displayName().color(TextColor.color(team.teamColor.asRGB()))));
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBedUse(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND)
            return;

        if (event.getPlayer().getWorld() != gameInstance.getWorld())
            return;

        if (event.getAction() != Action.RIGHT_CLICK_BLOCK)
            return;

        if (event.getClickedBlock() == null)
            return;

        if (Tag.BEDS.isTagged(event.getClickedBlock().getType()))
            event.setCancelled(true);
    }
}
