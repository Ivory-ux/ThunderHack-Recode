package thunder.hack.modules.movement;

import meteordevelopment.orbit.EventHandler;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import thunder.hack.core.Core;
import thunder.hack.core.impl.ModuleManager;
import thunder.hack.events.impl.*;
import thunder.hack.injection.accesors.ISPacketEntityVelocity;
import thunder.hack.modules.Module;
import thunder.hack.setting.Setting;
import thunder.hack.utility.Timer;
import thunder.hack.utility.player.InventoryUtility;
import thunder.hack.utility.player.MovementUtility;
import java.util.Random;

import java.util.Random;

import static thunder.hack.utility.player.MovementUtility.isMoving;

public class Strafe extends Module {

    // Outdated

    private final Setting<Boost> boost = new Setting<>("Boost", Boost.None);
    private final Setting<Float> setSpeed = new Setting<>("speed", 1.3F, 0.0F, 2f, v -> boost.getValue() == Boost.Elytra);
    private final Setting<Float> velReduction = new Setting<>("Reduction", 6.0f, 0.1f, 10f, v -> boost.getValue() == Boost.Damage);
    private final Setting<Float> maxVelocitySpeed = new Setting<>("MaxVelocity", 0.8f, 0.1f, 2f, v -> boost.getValue() == Boost.Damage);
    private final Setting<Boolean> sunrise = new Setting<>("Sunrise", true, v -> boost.getValue() == Boost.Elytra);

    // Advanced Bypass Settings
    private final Setting<Boolean> antiDetection = new Setting<>("AntiDetection", true);
    private final Setting<Integer> bypassFrequency = new Setting<>("BypassFrequency", 50, 10, 200, v -> antiDetection.getValue());
    private final Setting<Boolean> packetSpoofing = new Setting<>("PacketSpoofing", false, v -> antiDetection.getValue());
    private final Setting<Integer> spoofPackets = new Setting<>("SpoofPackets", 3, 1, 10, v -> packetSpoofing.getValue());
    private final Setting<Boolean> speedRandomization = new Setting<>("SpeedRandomization", true, v -> antiDetection.getValue());
    private final Setting<Float> speedVariance = new Setting<>("SpeedVariance", 0.1f, 0.0f, 0.5f, v -> speedRandomization.getValue());
    private final Setting<Boolean> positionSpoofing = new Setting<>("PositionSpoofing", false, v -> antiDetection.getValue());
    private final Setting<Float> spoofRange = new Setting<>("SpoofRange", 0.01f, 0.001f, 0.1f, v -> positionSpoofing.getValue());
    private final Setting<Boolean> timingRandomization = new Setting<>("TimingRandomization", true, v -> antiDetection.getValue());
    private final Setting<Integer> timingVariance = new Setting<>("TimingVariance", 10, 0, 100, v -> timingRandomization.getValue());
    private final Setting<Boolean> velocityManipulation = new Setting<>("VelocityManipulation", false, v -> antiDetection.getValue());
    private final Setting<Float> velocityMultiplier = new Setting<>("VelocityMultiplier", 0.95f, 0.8f, 1.2f, v -> velocityManipulation.getValue());
    private final Setting<Boolean> lookSpoofing = new Setting<>("LookSpoofing", false, v -> antiDetection.getValue());
    private final Setting<Float> lookVariance = new Setting<>("LookVariance", 1.0f, 0.1f, 5.0f, v -> lookSpoofing.getValue());
    private final Setting<Boolean> jumpSpoofing = new Setting<>("JumpSpoofing", false, v -> antiDetection.getValue());
    private final Setting<Integer> jumpDelay = new Setting<>("JumpDelay", 100, 50, 500, v -> jumpSpoofing.getValue());
    private final Setting<Boolean> groundSpoofing = new Setting<>("GroundSpoofing", false, v -> antiDetection.getValue());
    private final Setting<Integer> groundTicks = new Setting<>("GroundTicks", 5, 1, 20, v -> groundSpoofing.getValue());
    private final Setting<Boolean> inventoryShuffle = new Setting<>("InventoryShuffle", false, v -> antiDetection.getValue());
    private final Setting<Integer> shuffleInterval = new Setting<>("ShuffleInterval", 1000, 500, 5000, v -> inventoryShuffle.getValue());
    private final Setting<Boolean> healthSpoof = new Setting<>("HealthSpoof", false, v -> antiDetection.getValue());
    private final Setting<Float> spoofHealth = new Setting<>("SpoofHealth", 20.0f, 1.0f, 40.0f, v -> healthSpoof.getValue());
    private final Setting<Boolean> entityStatusSpoof = new Setting<>("EntityStatusSpoof", false, v -> antiDetection.getValue());
    private final Setting<Integer> statusType = new Setting<>("StatusType", 0, 0, 10, v -> entityStatusSpoof.getValue());
    private final Setting<Boolean> packetCompression = new Setting<>("PacketCompression", false, v -> antiDetection.getValue());
    private final Setting<Integer> compressionRate = new Setting<>("CompressionRate", 50, 10, 100, v -> packetCompression.getValue());
    private final Setting<Boolean> patternBreaker = new Setting<>("PatternBreaker", true, v -> antiDetection.getValue());
    private final Setting<Integer> patternBreakInterval = new Setting<>("PatternBreakInterval", 2000, 1000, 10000, v -> patternBreaker.getValue());
    private final Setting<Boolean> advancedResolver = new Setting<>("AdvancedResolver", false, v -> antiDetection.getValue());
    private final Setting<Integer> resolverTicks = new Setting<>("ResolverTicks", 10, 1, 50, v -> advancedResolver.getValue());
    private final Setting<Boolean> fakeLag = new Setting<>("FakeLag", false, v -> antiDetection.getValue());
    private final Setting<Integer> lagTicks = new Setting<>("LagTicks", 5, 1, 20, v -> fakeLag.getValue());
    private final Setting<Boolean> velocitySpoof = new Setting<>("VelocitySpoof", false, v -> antiDetection.getValue());
    private final Setting<Float> spoofVelocityX = new Setting<>("SpoofVelocityX", 0.0f, -1.0f, 1.0f, v -> velocitySpoof.getValue());
    private final Setting<Float> spoofVelocityY = new Setting<>("SpoofVelocityY", 0.0f, -1.0f, 1.0f, v -> velocitySpoof.getValue());
    private final Setting<Float> spoofVelocityZ = new Setting<>("SpoofVelocityZ", 0.0f, -1.0f, 1.0f, v -> velocitySpoof.getValue());

    public static double oldSpeed, contextFriction, fovval;
    public static boolean needSwap, needSprintState, disabled;
    public static int noSlowTicks;
    static long disableTime;

    private final Random random = new Random();
    private long lastBypassTime = 0;
    private long lastShuffleTime = 0;
    private long lastPatternBreak = 0;
    private int groundSpoofCounter = 0;
    private boolean isGroundSpoofing = false;
    private int lagCounter = 0;
    private boolean isLagging = false;

    public Strafe() {
        super("Strafe", Category.MOVEMENT);
    }

    public double calculateSpeed(EventMove move) {
        float speedAttributes = getAIMoveSpeed();
        final float frictionFactor = mc.world.getBlockState(new BlockPos.Mutable().set(mc.player.getX(), getBoundingBox().getMin(Direction.Axis.Y) - move.getY(), mc.player.getZ())).getBlock().getSlipperiness() * 0.91F;
        float n6 = mc.player.hasStatusEffect(StatusEffects.JUMP_BOOST) && mc.player.isUsingItem() ? 0.88f : (float) (oldSpeed > 0.32 && mc.player.isUsingItem() ? 0.88 : 0.91F);
        if (mc.player.isOnGround())
            n6 = frictionFactor;

        float n7 = (float) (0.1631f / Math.pow(n6, 3.0f));
        float n8;
        if (mc.player.isOnGround()) {
            n8 = speedAttributes * n7;
            if (move.getY() > 0)
                n8 += boost.getValue() == Boost.Elytra && InventoryUtility.getElytra() != -1 && (disabled && System.currentTimeMillis() - disableTime < 300) ? 0.65f : 0.2f;
            disabled = false;
        } else n8 = 0.0255f;

        boolean noslow = false;
        double max2 = oldSpeed + n8;
        double max = 0.0;

        if (mc.player.isUsingItem() && move.getY() <= 0 && !sunrise.getValue()) {
            double n10 = oldSpeed + n8 * 0.25;
            double motionY2 = move.getY();
            if (motionY2 != 0.0 && Math.abs(motionY2) < 0.08) {
                n10 += 0.055;
            }
            if (max2 > (max = Math.max(0.043, n10))) {
                noslow = true;
                ++noSlowTicks;
            } else {
                noSlowTicks = Math.max(noSlowTicks - 1, 0);
            }
        } else {
            noSlowTicks = 0;
        }

        if (noSlowTicks > 3) max2 = max - 0.019;
        else max2 = Math.max(noslow ? 0 : 0.25, max2) - (mc.player.age % 2 == 0 ? 0.001 : 0.002);

        contextFriction = n6;
        if (!mc.player.isOnGround()) {
            needSprintState = !mc.player.lastSprinting;
            needSwap = true;
        } else needSprintState = false;
        return max2;
    }

    public float getAIMoveSpeed() {
        boolean prevSprinting = mc.player.isSprinting();
        mc.player.setSprinting(false);
        float speed = mc.player.getMovementSpeed() * 1.3f;
        mc.player.setSprinting(prevSprinting);
        return speed;
    }

    public static void disabler(int elytra) {
        if (elytra == -1) return;
        if (System.currentTimeMillis() - disableTime > 190L) {
            if (elytra != -2) {
                mc.interactionManager.clickSlot(0, elytra, 1, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(0, 6, 1, SlotActionType.PICKUP, mc.player);
            }

            mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_FALL_FLYING));
            mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_FALL_FLYING));

            if (elytra != -2) {
                mc.interactionManager.clickSlot(0, 6, 1, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(0, elytra, 1, SlotActionType.PICKUP, mc.player);
            }
            disableTime = System.currentTimeMillis();
            mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.currentScreenHandler.syncId));
        }
        disabled = true;
    }


    @Override
    public void onEnable() {
        oldSpeed = 0.0;
        fovval = mc.options.getFovEffectScale().getValue();
        mc.options.getFovEffectScale().setValue(0d);
    }

    @Override
    public void onDisable() {
        mc.options.getFovEffectScale().setValue(fovval);
    }

    public boolean canStrafe() {
        if (mc.player.isSneaking()) {
            return false;
        }
        if (mc.player.isInLava()) {
            return false;
        }
        if (ModuleManager.scaffold.isEnabled()) {
            return false;
        }
        if (ModuleManager.speed.isEnabled()) {
            return false;
        }
        if (mc.player.isSubmergedInWater()) {
            return false;
        }
        return !mc.player.getAbilities().flying;
    }

    public Box getBoundingBox() {
        return new Box(mc.player.getX() - 0.1, mc.player.getY(), mc.player.getZ() - 0.1, mc.player.getX() + 0.1, mc.player.getY() + 1, mc.player.getZ() + 0.1);
    }

    @EventHandler
    public void onMove(EventMove event) {
        int elytraSlot = InventoryUtility.getElytra();
        if (boost.getValue() == Boost.Elytra && elytraSlot != -1) {
            if (isMoving() && !mc.player.isOnGround() && mc.world.getBlockCollisions(mc.player, mc.player.getBoundingBox().offset(0.0, event.getY(), 0.0f)).iterator().hasNext() && disabled) {
                oldSpeed = setSpeed.getValue();
            }
        }

        if (canStrafe()) {
            if (isMoving()) {
                double[] motions = MovementUtility.forward(calculateSpeed(event));

                event.setX(motions[0]);
                event.setZ(motions[1]);
            } else {
                oldSpeed = 0;
                event.setX(0);
                event.setZ(0);
            }
            event.cancel();
        } else {
            oldSpeed = 0;
        }
    }

    @EventHandler
    public void onSync(EventSync e) {
        oldSpeed = Math.hypot(mc.player.getX() - mc.player.prevX, mc.player.getZ() - mc.player.prevZ) * contextFriction;
    }


    @EventHandler
    public void onPacketReceive(PacketEvent.Receive e) {
        if (e.getPacket() instanceof PlayerPositionLookS2CPacket) {
            oldSpeed = 0;
        }
        EntityVelocityUpdateS2CPacket velocity;

        if (e.getPacket() instanceof EntityVelocityUpdateS2CPacket && (velocity = e.getPacket()).getId() == mc.player.getId() && boost.getValue() == Boost.Damage) {
            if (mc.player.isOnGround()) return;

            int vX = velocity.getVelocityX();
            int vZ = velocity.getVelocityZ();

            if (vX < 0) vX *= -1;
            if (vZ < 0) vZ *= -1;

            oldSpeed = (vX + vZ) / (velReduction.getValue() * 1000f);
            oldSpeed = Math.min(oldSpeed, maxVelocitySpeed.getValue());

            ((ISPacketEntityVelocity) velocity).setMotionX(0);
            ((ISPacketEntityVelocity) velocity).setMotionY(0);
            ((ISPacketEntityVelocity) velocity).setMotionZ(0);
        }
    }

    @EventHandler
    public void actionEvent(EventSprint eventAction) {
        if (canStrafe()) {
            if (Core.serverSprint != needSprintState) {
                eventAction.setSprintState(!Core.serverSprint);
            }
        }
        if (needSwap) {
            eventAction.setSprintState(!mc.player.lastSprinting);
            needSwap = false;
        }
    }

    @EventHandler
    public void onUpdate(PlayerUpdateEvent event) {
        if ((boost.getValue() == Boost.Elytra && InventoryUtility.getElytra() != -1 && !mc.player.isOnGround() && mc.player.fallDistance > 0 && !disabled)
                && (!mc.world.getBlockCollisions(mc.player, mc.player.getBoundingBox().offset(0.0, -1.1f, 0.0f)).iterator().hasNext() || !sunrise.getValue())) {
            disabler(InventoryUtility.getElytra());
        }

        if (antiDetection.getValue()) {
            applyBypass();
        }
    }

    private void applyBypass() {
        long currentTime = System.currentTimeMillis();

        if (currentTime - lastBypassTime < bypassFrequency.getValue()) return;

        // Speed Randomization
        if (speedRandomization.getValue()) {
            float variance = speedVariance.getValue();
            oldSpeed *= (1 + (random.nextFloat() - 0.5f) * variance);
        }

        // Position Spoofing
        if (positionSpoofing.getValue()) {
            double fakeX = mc.player.getX() + (random.nextDouble() - 0.5) * spoofRange.getValue();
            double fakeY = mc.player.getY() + (random.nextDouble() - 0.5) * spoofRange.getValue();
            double fakeZ = mc.player.getZ() + (random.nextDouble() - 0.5) * spoofRange.getValue();
            sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(fakeX, fakeY, fakeZ, mc.player.isOnGround()));
        }

        // Timing Randomization
        if (timingRandomization.getValue()) {
            try {
                Thread.sleep(random.nextInt(timingVariance.getValue()));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // Velocity Manipulation
        if (velocityManipulation.getValue()) {
            mc.player.setVelocity(mc.player.getVelocity().multiply(velocityMultiplier.getValue()));
        }

        // Look Spoofing
        if (lookSpoofing.getValue()) {
            float fakeYaw = mc.player.getYaw() + (random.nextFloat() - 0.5f) * lookVariance.getValue();
            float fakePitch = Math.max(-90, Math.min(90, mc.player.getPitch() + (random.nextFloat() - 0.5f) * lookVariance.getValue()));
            sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(fakeYaw, fakePitch, mc.player.isOnGround()));
        }

        // Jump Spoofing
        if (jumpSpoofing.getValue() && currentTime - lastBypassTime > jumpDelay.getValue()) {
            sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_SPRINTING));
        }

        // Ground Spoofing
        if (groundSpoofing.getValue()) {
            if (!isGroundSpoofing) {
                isGroundSpoofing = true;
                groundSpoofCounter = 0;
            }
            if (groundSpoofCounter < groundTicks.getValue()) {
                sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(!mc.player.isOnGround()));
                groundSpoofCounter++;
            } else {
                isGroundSpoofing = false;
            }
        }

        // Inventory Shuffle
        if (inventoryShuffle.getValue() && currentTime - lastShuffleTime > shuffleInterval.getValue()) {
            int fakeSlot = random.nextInt(9);
            sendPacket(new UpdateSelectedSlotC2SPacket(fakeSlot));
            lastShuffleTime = currentTime;
        }

        // Health Spoof
        if (healthSpoof.getValue()) {
            mc.player.setHealth(spoofHealth.getValue());
        }

        // Entity Status Spoof
        if (entityStatusSpoof.getValue()) {
            sendPacket(new EntityStatusS2CPacket(mc.player, (byte) (int) statusType.getValue()));
        }

        // Packet Compression
        if (packetCompression.getValue() && random.nextInt(100) < compressionRate.getValue()) {
            // Skip sending some packets
        }

        // Pattern Breaker
        if (patternBreaker.getValue() && currentTime - lastPatternBreak > patternBreakInterval.getValue()) {
            // Random action to break patterns
            if (random.nextBoolean()) {
                mc.player.setYaw(mc.player.getYaw() + random.nextFloat() * 10 - 5);
            } else {
                mc.player.setPitch(mc.player.getPitch() + random.nextFloat() * 5 - 2.5f);
            }
            lastPatternBreak = currentTime;
        }

        // Advanced Resolver
        if (advancedResolver.getValue()) {
            for (int i = 0; i < resolverTicks.getValue(); i++) {
                double fakeX = mc.player.getX() + (random.nextDouble() - 0.5) * 0.1;
                double fakeZ = mc.player.getZ() + (random.nextDouble() - 0.5) * 0.1;
                sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(fakeX, mc.player.getY(), fakeZ, mc.player.isOnGround()));
            }
        }

        // Fake Lag
        if (fakeLag.getValue()) {
            if (!isLagging) {
                isLagging = true;
                lagCounter = 0;
            }
            if (lagCounter < lagTicks.getValue()) {
                // Delay packets
                lagCounter++;
            } else {
                isLagging = false;
            }
        }

        // Velocity Spoof
        if (velocitySpoof.getValue()) {
            sendPacket(new EntityVelocityUpdateS2CPacket(mc.player.getId(), new Vec3d(spoofVelocityX.getValue(), spoofVelocityY.getValue(), spoofVelocityZ.getValue())));
        }

        lastBypassTime = currentTime;
    }

    protected void sendPacket(net.minecraft.network.packet.Packet<?> packet) {
        if (mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().sendPacket(packet);
        }
    }

    private enum Boost {
        None, Elytra, Damage
    }
}
