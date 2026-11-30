package fi.rotclient.rebuild.illegal;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.*;
import net.minecraft.gizmos.*;
final class SlayerModules {
 private static final List<String> BOSSES=List.of("Revenant Horror","Tarantula Broodfather","Conjoined Brood","Sven Packmaster","Voidgloom Seraph","Inferno Demonlord","Riftstalker Bloodfiend");
 private static final Set<String> SPECIAL=Set.of("Deformed Revenant","Atoned Revenant","Mutant Tarantula","Primordial Viscount","Sven Alpha","Voidcrazed Maniac","Burningsoul Demon");
 private static final List<String> MINI=List.of("Revenant Sycophant","Revenant Champion","Deformed Revenant","Atoned Champion","Atoned Revenant","Tarantula Vermin","Tarantula Beast","Mutant Tarantula","Primordial Jockey","Primordial Viscount","Pack Enforcer","Sven Follower","Sven Alpha","Voidling Devotee","Voidling Radical","Voidcrazed Maniac","Flare Demon","Kindleheart Demon","Burningsoul Demon");
 private final SlayerModuleSettings s;
 private final Map<Entity,Target> targets=new HashMap<>();
 private Object level;
 private int delay=-1,scan;
 record Target(Entity entity,String name,boolean mini,boolean special,boolean owned) {}
 SlayerModules(SlayerModuleSettings s){this.s=s;}
 void reset(){targets.clear();delay=-1;scan=0;level=null;}
 private static String plain(Entity e){return e.getCustomName()==null?"":e.getCustomName().getString().replaceAll("\u00a7.","");}
 void tick(Minecraft c){
  if(!s.soulcry && !s.boss.enabled && !s.mini.enabled){reset();return;}
  if(c.player==null || c.level==null){reset();return;}
  if(level!=c.level){reset();level=c.level;}
  targets.entrySet().removeIf(e->!e.getKey().isAlive() || e.getKey().isRemoved());
  if(scan++%4==0)scan(c);
  if(!s.soulcry || !s.tickBased){delay=-1;return;}
  Target boss=targets.values().stream().filter(t->!t.mini && t.owned && t.name.equals("Voidgloom Seraph")).findFirst().orElse(null);
  if(boss==null || !ready(c)){delay=-1;return;}
  if(s.hitbox && (!(c.hitResult instanceof EntityHitResult hit) || hit.getEntity()!=boss.entity))return;
  if(c.player.getCooldowns().isOnCooldown(c.player.getMainHandItem()))return;
  if(delay<0){delay=ThreadLocalRandom.current().nextInt(s.minDelay,Math.max(s.minDelay,s.maxDelay)+1);return;}
  if(delay-- >0)return;
  c.gameMode.useItem(c.player,InteractionHand.MAIN_HAND);delay=-1;
 }
 private void scan(Minecraft c){
  targets.clear();
  for(Entity stand:c.level.entitiesForRendering()){
   if(!(stand instanceof ArmorStand) || !stand.hasCustomName() || stand.distanceToSqr(c.player)>4096)continue;
   String text=plain(stand);
   if(!(text.endsWith("\u2764".replace("\u2764","❤")) || text.endsWith(" Hits") || text.endsWith("❤ ")))continue;
   String name=null;
   for(String n:BOSSES)if(text.contains(n)){name=n;break;}
   boolean mini=false;
   if(name==null)for(String n:MINI)if(text.contains(n)){name=n;mini=true;break;}
   if(name==null)continue;
   Entity parent=null;
   // Check Ionic's entity-ID relationship before the nearest-entity fallback.
   for (int offset=1; offset<=4; offset++) {
    Entity candidate=c.level.getEntity(stand.getId()-offset);
    if (candidate instanceof LivingEntity && !(candidate instanceof ArmorStand)
        && candidate.getBoundingBox().inflate(.3,2,.3).intersects(stand.getBoundingBox())) {
     parent=candidate;
     break;
    }
   }
   double best=parent==null?Double.MAX_VALUE:parent.distanceToSqr(stand);
   for(Entity e:c.level.getEntities(stand,stand.getBoundingBox().inflate(.3,2,.3))){
    if(e instanceof LivingEntity && !(e instanceof ArmorStand) && e.distanceToSqr(stand)<best){best=e.distanceToSqr(stand);parent=e;}
   }
   if(parent==null || !parent.isAlive())continue;
   boolean owned=false;
   for(Entity owner:c.level.getEntities(parent,parent.getBoundingBox().inflate(0,2,0))){
    String label=plain(owner);
    if(owner instanceof ArmorStand && label.matches(".*'s?\s+SLAYER BOSS.*")){
     owned=label.substring(0,label.indexOf("'")).trim().equals(c.player.getGameProfile().name());break;
    }
   }
   targets.put(parent,new Target(parent,name,mini,SPECIAL.contains(name),owned));
  }
 }
 private boolean ready(Minecraft c){
  if(c.player==null || c.gameMode==null || c.gui.screen()!=null || c.player.isSpectator() || IllegalEdition.healingSequenceActive())return false;
  var item=c.player.getMainHandItem();var data=item.get(DataComponents.CUSTOM_DATA);if(data==null)return false;
  var tag=data.copyTag();
  String id=tag.getString("id").or(()->tag.getCompound("ExtraAttributes").flatMap(t->t.getString("id"))).orElse("");
  return Set.of("VOIDEDGE_KATANA","VORPAL_KATANA","ATOMSPLIT_KATANA").contains(id);
 }
 void attack(Minecraft c,Entity entity){
  if(!s.soulcry || !s.attackBased || !ready(c))return;
  Target t=targets.get(entity);
  if(t==null || t.mini || !t.owned && !s.otherBosses || c.player.getCooldowns().isOnCooldown(c.player.getMainHandItem()))return;
  c.gameMode.useItem(c.player,InteractionHand.MAIN_HAND);
 }
 void render(Minecraft c){
  if(c.player==null || c.level!=level || !s.boss.enabled && !s.mini.enabled)return;
  float partial=c.getDeltaTracker().getGameTimeDeltaPartialTick(true);
  for(Target t:targets.values()){
   var option=t.mini?s.mini:s.boss;
   if(!option.enabled || !t.entity.isAlive() || !t.mini && !t.owned)continue;
   Vec3 pos=t.entity.getPosition(partial);
   var box=t.entity.getBoundingBox().move(pos.subtract(t.entity.position()));
   int color=0xff000000 | (t.special?option.specialColor:option.color);
   var frame=Gizmos.cuboid(box,GizmoStyle.stroke(color,option.width));
   if(!option.depth)frame.setAlwaysOnTop();
   if(option.tracer){var line=Gizmos.line(c.player.getEyePosition(partial).add(c.player.getViewVector(partial)),pos,color,option.width);if(!option.depth)line.setAlwaysOnTop();}
  }
 }
}
