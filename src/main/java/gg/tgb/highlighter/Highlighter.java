package gg.tgb.highlighter;

import io.papermc.paper.raytracing.PositionedRayTraceConfigurationBuilder;
import net.kyori.adventure.text.Component;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

public final class Highlighter extends JavaPlugin implements Listener {


    BlockDisplay highlightBlock;

    @Override
    public void onEnable() {
        // Plugin startup logic
        this.getServer().getPluginManager().registerEvents(this, this);

        getServer().getScheduler().runTaskTimer(this, () -> {
            for(Player player : getServer().getOnlinePlayers()) {
                updateHighlight(player);
            }
        }, 0L, 1L);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        highlightBlock = player.getWorld().spawn(new Location(player.getWorld(), 0, 0, 0), BlockDisplay.class, entity -> {
            entity.setBlock(Material.ORANGE_STAINED_GLASS.createBlockData());
            entity.setTransformation(
                    new Transformation(
                            new Vector3f(-0.1f, -0.1f, -0.1f),
                            new AxisAngle4f(),
                            new Vector3f(1.2f, 1.2f, 1.2f),
                            new AxisAngle4f())
            );
            entity.setBrightness(new Display.Brightness(15, 15));
            entity.setTeleportDuration(1);
        });
    }

    @EventHandler
    public void onPlayerLeave(PlayerQuitEvent event) {
        highlightBlock.remove();
        highlightBlock = null;
    }

    private void updateHighlight(Player player) {
        var eyeLocation = player.getEyeLocation();
        var direction = eyeLocation.getDirection();

        RayTraceResult result = player.getWorld().rayTraceBlocks(
                eyeLocation,
                direction,
                32.0,
                FluidCollisionMode.NEVER,
                false
        );

        if (result == null || result.getHitBlock() == null) {
            return;
        }

        Block hitBlock = result.getHitBlock();

        player.sendActionBar(Component.text("Looking at " + hitBlock.getType()));

        if (highlightBlock != null) {
            highlightBlock.teleport(hitBlock.getLocation());
        }
    }
}
