package fi.rotclient.rebuild.illegal;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gizmos.GizmoProperties;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Ionic bow/pearl behavior rendered through the previous Plus client's vanilla gizmo hook. */
final class Trajectories {
    private static final float[] SINGLE = {0};
    private static final float[] TERMINATOR = {-5, 0, 5};

    private Trajectories() {}

    static void render(TrajectorySettings settings) {
        if (!settings.enabled || !(settings.lines || settings.boxes || settings.entities)) return;
        Minecraft client = Minecraft.getInstance();
        var player = client.player;
        if (player == null || client.level == null || player.isSpectator()) return;
        ItemStack held = player.getMainHandItem();
        boolean pearl = settings.pearls && held.is(Items.ENDER_PEARL);
        boolean bow = settings.bows && held.getItem() instanceof BowItem;
        if (!(pearl || bow)) return;

        String id = itemId(held);
        if (pearl && "SPIRIT_LEAP".equals(id)) return;
        boolean terminator = bow && "TERMINATOR".equals(id);
        float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        float yaw = player.getViewYRot(partial), pitch = player.getViewXRot(partial);
        float pull = bow && !terminator && player.isUsingItem() && player.getUsedItemHand() == InteractionHand.MAIN_HAND
                ? BowItem.getPowerForTime(player.getTicksUsingItem()) : 1f;
        if (bow && pull < 0.1f) return;
        double radians = Math.toRadians(yaw);
        Vec3 start = player.getEyePosition(partial).add(-Math.cos(radians) * 0.16, -0.15, -Math.sin(radians) * 0.16);
        for (float offset : terminator ? TERMINATOR : SINGLE) {
            Vec3 motion = Vec3.directionFromRotation(pitch, yaw + offset).scale(pearl ? 1.5 : pull * 3);
            drawPath(settings, player, start, motion, pearl, partial);
        }
    }

    private static void drawPath(TrajectorySettings settings, Entity player, Vec3 position, Vec3 velocity,
                                 boolean pearl, float partial) {
        var level = player.level();
        int color = 0xFF000000 | settings.color;
        double gravity = pearl ? 0.03 : 0.05;
        double waterDrag = pearl ? 0.8 : 0.6;
        for (int tick = 0; tick < settings.range; tick++) {
            Vec3 next = position.add(velocity);
            var block = level.clip(new ClipContext(position, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            boolean hitBlock = block.getType() == HitResult.Type.BLOCK;
            Vec3 endpoint = hitBlock ? block.getLocation() : next;
            var entity = ProjectileUtil.getEntityHitResult(level, player, position, endpoint,
                    new AABB(position, endpoint).inflate(1), candidate ->
                            candidate != player && !(candidate instanceof AbstractArrow) && candidate.canBeHitByProjectile(), 0.3f);
            if (entity != null) endpoint = entity.getLocation();
            if (settings.lines) depth(Gizmos.line(position, endpoint, color, settings.width), settings.depth);
            if (hitBlock || entity != null) {
                var style = GizmoStyle.strokeAndFill(color, settings.width, 0x4D000000 | settings.color);
                if (settings.boxes) {
                    double x = endpoint.x, y = endpoint.y, z = endpoint.z;
                    depth(Gizmos.cuboid(new AABB(x - .2, y - .2, z - .2, x + .2, y + .2, z + .2), style),
                            settings.depth);
                }
                if (entity != null && settings.entities) {
                    Entity hit = entity.getEntity();
                    Vec3 offset = hit.getPosition(partial).subtract(hit.position());
                    depth(Gizmos.cuboid(hit.getBoundingBox().move(offset), style), settings.depth);
                }
                return;
            }
            position = next;
            boolean water = level.getFluidState(BlockPos.containing(position)).is(FluidTags.WATER);
            velocity = velocity.scale(water ? waterDrag : 0.99).add(0, -gravity, 0);
        }
    }

    private static void depth(GizmoProperties gizmo, boolean checkDepth) {
        if (!checkDepth) gizmo.setAlwaysOnTop();
    }

    private static String itemId(ItemStack stack) {
        var data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return "";
        var tag = data.copyTag();
        return tag.getString("id").filter(id -> !id.isBlank())
                .or(() -> tag.getCompound("ExtraAttributes").flatMap(extra -> extra.getString("id"))).orElse("");
    }
}
