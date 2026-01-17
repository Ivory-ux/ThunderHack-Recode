package thunder.hack.modules.misc;

import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.Entity;
import thunder.hack.events.impl.EventSync;
import thunder.hack.modules.Module;
import thunder.hack.setting.Setting;

public class FakePlayer extends Module {

    private final Setting<String> name = new Setting<>("Name", "FakePlayer");
    private final Setting<Boolean> copyInventory = new Setting<>("CopyInventory", true);
    private final Setting<Boolean> copyArmor = new Setting<>("CopyArmor", true);
    private final Setting<Boolean> copyPose = new Setting<>("CopyPose", true);
    private final Setting<Boolean> followPlayer = new Setting<>("FollowPlayer", false);
    private final Setting<Float> followDistance = new Setting<>("FollowDistance", 2.0f, 0.5f, 10.0f, v -> followPlayer.getValue());

    private OtherClientPlayerEntity fakePlayer;

    public FakePlayer() {
        super("FakePlayer", Category.MISC);
    }

    @Override
    public void onEnable() {
        if (mc.player == null || mc.world == null) return;

        fakePlayer = new OtherClientPlayerEntity(mc.world, mc.player.getGameProfile());
        fakePlayer.copyFrom(mc.player);
        fakePlayer.setPos(mc.player.getX(), mc.player.getY(), mc.player.getZ());
        fakePlayer.setYaw(mc.player.getYaw());
        fakePlayer.setPitch(mc.player.getPitch());
        fakePlayer.setHeadYaw(mc.player.getHeadYaw());

        if (copyInventory.getValue()) {
            for (int i = 0; i < mc.player.getInventory().size(); i++) {
                fakePlayer.getInventory().setStack(i, mc.player.getInventory().getStack(i).copy());
            }
        }

        if (copyArmor.getValue()) {
            for (int i = 0; i < 4; i++) {
                fakePlayer.getInventory().armor.set(i, mc.player.getInventory().armor.get(i).copy());
            }
        }

        mc.world.addEntity(fakePlayer);
    }

    @Override
    public void onDisable() {
        if (fakePlayer != null) {
            mc.world.removeEntity(fakePlayer.getId(), Entity.RemovalReason.DISCARDED);
            fakePlayer = null;
        }
    }

    @EventHandler
    public void onSync(EventSync e) {
        if (fakePlayer == null) return;

        if (followPlayer.getValue()) {
            // Simple follow logic
            double dx = mc.player.getX() - fakePlayer.getX();
            double dz = mc.player.getZ() - fakePlayer.getZ();
            double distance = Math.sqrt(dx * dx + dz * dz);

            if (distance > followDistance.getValue()) {
                double moveX = dx / distance * 0.1;
                double moveZ = dz / distance * 0.1;
                fakePlayer.setPos(fakePlayer.getX() + moveX, fakePlayer.getY(), fakePlayer.getZ() + moveZ);
            }
        }

        if (copyPose.getValue()) {
            fakePlayer.setYaw(mc.player.getYaw());
            fakePlayer.setPitch(mc.player.getPitch());
            fakePlayer.setHeadYaw(mc.player.getHeadYaw());
        }
    }
}