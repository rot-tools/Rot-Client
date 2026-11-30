package fi.rotclient.rebuild.illegal;



import net.minecraft.client.Minecraft;

import net.minecraft.world.entity.*;

import net.minecraft.world.entity.item.*;

import net.minecraft.world.entity.decoration.ArmorStand;

import net.minecraft.world.entity.animal.sheep.Sheep;

import net.minecraft.world.item.Items;

import net.minecraft.core.component.DataComponents;

import net.minecraft.core.particles.*;

import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;

import net.minecraft.world.scores.*;





/** Visual filters evaluated only at the affected vanilla render entry points. */

public final class RenderOptimizer {

    private static Object level;

    private static long tick = Long.MIN_VALUE;

    private static String sidebar = "";

    private RenderOptimizer() {}

    public static boolean on() { return IllegalEdition.renderOptions().enabled; }

    private static RenderOptimizerSettings s() { return IllegalEdition.renderOptions(); }





    public static boolean shouldHideNausea() { return on() && s().nausea; }

    public static boolean shouldHideBreakParticles() { return on() && s().breakParticles; }

    public static boolean shouldHideStuckArrows() { return on() && s().stuckArrows; }

    public static boolean shouldHideVignette(boolean danger) {

        return on() && (s().vignetteMode == RenderOptimizerSettings.VignetteMode.BOTH

            || s().vignetteMode == (danger ? RenderOptimizerSettings.VignetteMode.DANGER : RenderOptimizerSettings.VignetteMode.AMBIENT));

    }

    private static String area() {

        var world = Minecraft.getInstance().level;

        if (world == null) return "";

        long now = world.getGameTime();

        if (level == world && tick == now) return sidebar;

        level = world; tick = now;

        var board = world.getScoreboard();

        var objective = board.getDisplayObjective(DisplaySlot.SIDEBAR);

        StringBuilder text = new StringBuilder();

        if (objective != null) {

            text.append(objective.getDisplayName().getString());

            for (var entry : board.listPlayerScores(objective)) {

                if (!entry.isHidden()) text.append('\n').append(PlayerTeam.formatNameForTeam(board.getPlayersTeam(entry.owner()), entry.ownerName()).getString());

            }

        }

        sidebar = text.toString().replaceAll("\u00a7.", "");

        return sidebar;

    }

    private static boolean dungeon() { String a=area(); return a.contains("The Catacombs") || a.contains("Cleared:"); }

    private static boolean head(net.minecraft.world.item.ItemStack stack, int hash) {

        if (!stack.is(Items.PLAYER_HEAD)) return false;

        var profile=stack.get(DataComponents.PROFILE);

        if (profile == null) return false;

        for (var property : profile.partialProfile().properties().get("textures")) if (property.value().hashCode()==hash) return true;

        return false;

    }

    public static boolean hideEntity(Entity e) {

        if (!on()) return false;

        var s=s();

        if (s.deadEntities && e instanceof LivingEntity && !e.isAlive()) return true;

        if (s.lightning && e instanceof LightningBolt || s.expOrbs && e instanceof ExperienceOrb) return true;

        if (s.fallingBlocks && e instanceof FallingBlockEntity && !area().contains("The Rift")) return true;

        if (s.guidedSheep && e instanceof Sheep sheep && sheep.getHealth()==8 && dungeon()) return true;

        if (s.bonePlating && e instanceof ItemEntity item && item.getItem().is(Items.BONE_MEAL)

                && item.getItem().getHoverName().getString().equals("Bone Meal") && dungeon()) return true;

        if (s.treeBits && e instanceof net.minecraft.world.entity.Display.BlockDisplay display) {
            var block=((fi.rotclient.rebuild.illegal.mixin.OptimizerBlockDisplayAccessor)display).rot$getBlockState();
            if (block.is(net.minecraft.tags.BlockTags.LOGS) || block.is(net.minecraft.tags.BlockTags.LEAVES)) {
                String a=area();
                if(a.contains("Galatea") || a.contains("Hub") || a.contains("The Park")) return true;
            }
        }
        if (e instanceof ArmorStand stand) {

            if (s.soulweaverSkulls && head(stand.getItemBySlot(EquipmentSlot.HEAD), -1020507406) && dungeon()) return true;

            if (s.healerFairy && stand.isMarker() && head(stand.getItemBySlot(EquipmentSlot.MAINHAND),758129854) && dungeon()) return true;

            if (s.cocoonAnimation && stand.isMarker() && head(stand.getItemBySlot(EquipmentSlot.HEAD),1843970301)

                    && !area().contains("Slay the boss")) return true;

        }

        return false;

    }

    public static boolean hideParticle(ClientboundLevelParticlesPacket p) {

        if (!on()) return false;

        var t=p.particle().getType();

        if (s().explosions && (t==ParticleTypes.EXPLOSION || t==ParticleTypes.EXPLOSION_EMITTER || t==ParticleTypes.GUST || t==ParticleTypes.GUST_EMITTER_LARGE)) return true;

        if (s().mageBeam && t==ParticleTypes.FIREWORK && dungeon()) return true;

        if (s().iceSpray && t==ParticleTypes.POOF && p.count()==3 && (p.xMaxSpeed()==0 && p.yMaxSpeed()==0 && p.zMaxSpeed()==0) && p.xDist()==0 && p.yDist()==0 && p.zDist()==0) return true;

        if (s().deadPoof && t==ParticleTypes.POOF && p.count()==1 && (p.xMaxSpeed()==0 && p.yMaxSpeed()==0 && p.zMaxSpeed()==0)

                && small(p.xDist()) && small(p.yDist()) && small(p.zDist())) return true;

        if (s().powderCoating && p.particle() instanceof DustParticleOptions dust && p.count()==0 && (p.xMaxSpeed()==1 && p.yMaxSpeed()==1 && p.zMaxSpeed()==1)) {

            var c=dust.getColor();

            return c.x==1 && (c.y==1 && c.z==1 || c.y==.6f && c.z==0)

                && p.xDist()==1 && (p.yDist()==1 && p.zDist()==1 || p.yDist()==.6f && p.zDist()==0);

        }

        return false;

    }

    private static boolean small(float f) { return f!=0 && f>-.1f && f<.1f; }

}
