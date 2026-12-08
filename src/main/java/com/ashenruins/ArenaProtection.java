package com.ashenruins;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.item.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.level.*;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
@EventBusSubscriber(modid=AshenRuins.ID,bus=EventBusSubscriber.Bus.GAME)
public final class ArenaProtection {
    static boolean protectedAt(net.minecraft.world.level.LevelAccessor world,BlockPos pos) {
        if(!(world instanceof ServerLevel level)) return false;
        BlockPos altar=ArenaEnvironment.generatedAltar(level,pos);
        if(altar!=null&&ArenaEnvironment.room(altar,pos)) return true;
        return !level.getEntitiesOfClass(Sovereign.class,new AABB(pos).inflate(35),b->b.protects(pos)).isEmpty();
    }
    @SubscribeEvent public static void spawn(net.neoforged.neoforge.event.entity.living.MobSpawnEvent.PositionCheck e) {
        if(!(e.getEntity() instanceof Sovereign)&&!(e.getEntity() instanceof EmpressAttendant)&&!ArenaTrial.isWaveMob(e.getEntity())&&protectedAt(e.getLevel(),e.getEntity().blockPosition())) 
            e.setResult(net.neoforged.neoforge.event.entity.living.MobSpawnEvent.PositionCheck.Result.FAIL);
    }
    @SubscribeEvent public static void join(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) {
        if(e.getLevel() instanceof ServerLevel level && e.getEntity() instanceof net.minecraft.world.entity.Mob mob
            && !(mob instanceof Sovereign) && !(mob instanceof EmpressAttendant) && !ArenaTrial.isWaveMob(mob) && !e.loadedFromDisk() && protectedAt(level,mob.blockPosition())) e.setCanceled(true);
    }
    // Only allow mining the natural approach rock and designated access plugs.
    // Keep the low-level lava shell, combat arena and the ladder supports intact.
    private static boolean mineableAccess(net.minecraft.world.level.LevelAccessor world,BlockPos pos) {
        if(!(world instanceof ServerLevel level)) return false;
        var structure=level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(ResourceLocation.fromNamespaceAndPath(AshenRuins.ID,"cinder_colosseum"));
        if(structure==null) return false;
        var start=level.structureManager().getStructureAt(pos,structure);
        if(!start.isValid()) return false;
        var bounds=start.getBoundingBox();
        int dx=Math.abs(pos.getX()-(bounds.minX()+bounds.maxX())/2);
        int dz=Math.abs(pos.getZ()-(bounds.minZ()+bounds.maxZ())/2);
        int y=pos.getY()-bounds.minY();
        var state=level.getBlockState(pos);
        var B=state.getBlock();
        boolean natural=B==net.minecraft.world.level.block.Blocks.NETHERRACK
            ||B==net.minecraft.world.level.block.Blocks.BASALT
            ||B==net.minecraft.world.level.block.Blocks.BLACKSTONE
            ||B==net.minecraft.world.level.block.Blocks.SOUL_SAND
            ||B==net.minecraft.world.level.block.Blocks.SOUL_SOIL
            ||B==net.minecraft.world.level.block.Blocks.NETHER_QUARTZ_ORE
            ||B==net.minecraft.world.level.block.Blocks.NETHER_GOLD_ORE
            ||B==net.minecraft.world.level.block.Blocks.GRAVEL;
        boolean aboveRoof=y>=28 && pos.getY()>32;
        boolean cardinal=Math.min(dx,dz)<=2 && Math.max(dx,dz)>=21;
        if(!cardinal) return false;
        if(aboveRoof&&y<=37 && B==net.minecraft.world.level.block.Blocks.CHISELED_NETHER_BRICKS && Math.max(dx,dz)>=27) {
            for(var direction:net.minecraft.core.Direction.values()) if(level.getFluidState(pos.relative(direction)).is(net.minecraft.tags.FluidTags.LAVA)) return false;
            return true;
        }
        // Don't expose lava through the shell or mine structural blackstone.
        if(!natural||B==net.minecraft.world.level.block.Blocks.BLACKSTONE) return false;
        if(!aboveRoof && !(bounds.maxY()-bounds.minY()<22 && y>=3&&y<=7&&Math.max(dx,dz)>=22)) return false;
        for(var direction:net.minecraft.core.Direction.values())
            if(level.getFluidState(pos.relative(direction)).is(net.minecraft.tags.FluidTags.LAVA)) return false;
        return true;
    }
    @SubscribeEvent public static void mining(BlockEvent.BreakEvent e) {
        if(!protectedAt(e.getLevel(),e.getPos())||mineableAccess(e.getLevel(),e.getPos())) return;
        // The empty reward chest must be removable to allow a rematch.
        if(e.getLevel().getBlockEntity(e.getPos()) instanceof ChestBlockEntity chest&&chest.isEmpty()) return;
        e.setCanceled(true);
    }
    @SubscribeEvent public static void placing(BlockEvent.EntityPlaceEvent e) {if(protectedAt(e.getLevel(),e.getPos())) e.setCanceled(true);}
    @SubscribeEvent public static void multi(BlockEvent.EntityMultiPlaceEvent e) {
        for(var snap:e.getReplacedBlockSnapshots()) if(protectedAt(e.getLevel(),snap.getPos())) {e.setCanceled(true);return;}
    }
    @SubscribeEvent public static void tool(BlockEvent.BlockToolModificationEvent e) {if(protectedAt(e.getLevel(),e.getPos())) e.setCanceled(true);}
    @SubscribeEvent public static void explosion(ExplosionEvent.Detonate e) {e.getAffectedBlocks().removeIf(p->protectedAt(e.getLevel(),p));}
    @SubscribeEvent public static void piston(PistonEvent.Pre e) {
        if(protectedAt(e.getLevel(),e.getPos())) {e.setCanceled(true);return;}
        var helper=e.getStructureHelper();
        if(helper!=null&&helper.resolve()) {
            for(BlockPos p:helper.getToPush()) if(protectedAt(e.getLevel(),p)||protectedAt(e.getLevel(),p.relative(e.getDirection()))||protectedAt(e.getLevel(),p.relative(e.getDirection().getOpposite()))) {e.setCanceled(true);return;}
            for(BlockPos p:helper.getToDestroy()) if(protectedAt(e.getLevel(),p)) {e.setCanceled(true);return;}
        }
    }
    @SubscribeEvent public static void liquid(BlockEvent.FluidPlaceBlockEvent e) {if(protectedAt(e.getLevel(),e.getPos())) e.setCanceled(true);}
    @SubscribeEvent public static void use(PlayerInteractEvent.RightClickBlock e) {
        ItemStack stack=e.getItemStack();
        if((stack.getItem() instanceof BucketItem||stack.is(Items.FLINT_AND_STEEL)||stack.is(Items.FIRE_CHARGE))&&(protectedAt(e.getLevel(),e.getPos())||protectedAt(e.getLevel(),e.getPos().relative(e.getFace())))) e.setCanceled(true);
    }
    // Preserve the last-stand threshold even if a single hit would otherwise defeat the boss.
    @SubscribeEvent public static void threshold(LivingDamageEvent.Pre e) {
        if(e.getEntity() instanceof Sovereign boss&&boss.lastStandPending()&&!e.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            float room=Math.max(0,boss.getHealth()-boss.lastStandThreshold());
            if(e.getNewDamage()>room) e.setNewDamage(room);
        }
    }
}
