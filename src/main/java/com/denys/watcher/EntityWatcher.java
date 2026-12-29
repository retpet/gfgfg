package com.denys.watcher;

import net.minecraft.block.Block;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockLever;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class EntityWatcher extends EntityMob {
    // ====== НАЛАШТУВАННЯ ======
    private static final int PEEKS_BEFORE_HUNT = 5;   // 999999 = ніколи не нападає
    private static final boolean USE_LEVERS = true;   // чи чіпає кнопки й важелі

    private static final float BIG_W = 1.8F, BIG_H = 3.5F;
    private static final float SMALL_W = 0.6F, SMALL_H = 1.9F;

    private static final DataParameter<Boolean> SQUEEZED =
            EntityDataManager.createKey(EntityWatcher.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> PEEKING =
            EntityDataManager.createKey(EntityWatcher.class, DataSerializers.BOOLEAN);

    private static final DataParameter<Integer> VICTIM =
            EntityDataManager.createKey(EntityWatcher.class, DataSerializers.VARINT);
    private static final int SCARE_TIME = 45;        // 2.25 секунди
    private int scareTicks = 0;

    private enum State { STALK, APPROACH, PEEK, HIDE, HUNT }

    private State state = State.STALK;
    private int timer = 200;        // скільки залишилось у поточному стані
    private int seenTicks = 0;
    private int peeks = 0;
    private int attackCooldown = 0;
    private int leverCooldown = 0;
    private Vec3d peekSpot, hideSpot;

    public EntityWatcher(World world) {
        super(world);
        setSize(BIG_W, BIG_H);
        stepHeight = 1.0F;
        PathNavigateGround nav = (PathNavigateGround) getNavigator();
        nav.setBreakDoors(true);   // вважає дерев'яні двері прохідними (не ламає їх)
        nav.setEnterDoors(true);
        enablePersistence();
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(SQUEEZED, false);
        dataManager.register(PEEKING, false);
        dataManager.register(VICTIM, -1);
    }

    @Override
    protected void initEntityAI() {
        tasks.addTask(0, new EntityAISwimming(this));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(100.0D);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.27D);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(64.0D);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(10.0D);
        getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(1.0D);
    }

    public boolean isSqueezed() { return dataManager.get(SQUEEZED); }
    public boolean isPeeking()  { return dataManager.get(PEEKING); }

    public int getVictim() { return dataManager.get(VICTIM); }

    @Override
    public float getEyeHeight() { return height * 0.85F; }

    // ====== РОЗМІР: великий на відкритому, стискається у дверях ======
    private void applySize(boolean small) {
        float w = small ? SMALL_W : BIG_W;
        float h = small ? SMALL_H : BIG_H;
        if (width != w || height != h) {
            width = w;
            height = h;
            setPosition(posX, posY, posZ);
        }
    }

    private boolean bigFits(double x, double y, double z) {
        double r = BIG_W / 2.0D;
        AxisAlignedBB box = new AxisAlignedBB(x - r, y + 0.05D, z - r, x + r, y + BIG_H, z + r);
        return world.getCollisionBoxes(this, box).isEmpty();
    }

    private void updateShape() {
        boolean fits = bigFits(posX, posY, posZ);
        Path path = getNavigator().getPath();
        if (fits && path != null) {
            int i = path.getCurrentPathIndex();
            for (int j = i; j < Math.min(i + 3, path.getCurrentPathLength()); j++) {
                PathPoint p = path.getPathPointFromIndex(j);
                if (!bigFits(p.x + 0.5D, p.y, p.z + 0.5D)) { fits = false; break; }
            }
        }
        dataManager.set(SQUEEZED, !fits);
    }

    @Override
    public void onLivingUpdate() {
        if (!world.isRemote) updateShape();
        applySize(isSqueezed());
        super.onLivingUpdate();
    }

    private boolean goTo(Vec3d v, double speed) {
        applySize(true);   // шлях рахуємо "маленьким", щоб проходити двері
        boolean ok = getNavigator().tryMoveToXYZ(v.x, v.y, v.z, speed);
        applySize(isSqueezed());
        return ok;
    }

    // ====== МОЗОК ======
    @Override
    protected void updateAITasks() {
        EntityPlayer p = world.getClosestPlayer(posX, posY, posZ, 64.0D, EntitySelectors.CAN_AI_TARGET);
        if (attackCooldown > 0) attackCooldown--;
        if (leverCooldown > 0) leverCooldown--;
        if (scareTicks > 0) {      // тримає жертву, іде скример
            getNavigator().clearPath();
            Entity v = world.getEntityByID(getVictim());
            if (v instanceof EntityPlayer && v.isEntityAlive()) {
                getLookHelper().setLookPositionWithEntity(v, 90.0F, 90.0F);
                if (--scareTicks == 0) {
                    attackEntityAsMob(v);
                    dataManager.set(VICTIM, -1);
                    peeks = 0;
                    attackCooldown = 100;
                    startHide((EntityPlayer) v);
                }
            } else {
                scareTicks = 0;
                dataManager.set(VICTIM, -1);
                state = State.STALK;
            }
            return;
        }
        useThings();
        if (p == null) {
            getNavigator().clearPath();
            dataManager.set(PEEKING, false);
            state = State.STALK;
            return;
        }

        boolean seen = isLookedAtBy(p);
        double dist = getDistance(p);
        timer--;
        dataManager.set(PEEKING, state == State.PEEK);

        switch (state) {
            case STALK:     // тримається позаду на відстані
                if (seen && ticksExisted % 10 == 0) { startHide(p); break; }
                if (ticksExisted % 20 == 0) {
                    if (dist > 20.0D) goTo(p.getPositionVector(), 1.0D);
                    else if (dist < 10.0D) startHide(p);
                    else getNavigator().clearPath();
                }
                if (timer <= 0) {
                    if (peeks >= PEEKS_BEFORE_HUNT) startHunt();
                    else if (findPeekSpot(p)) startApproach(p);
                    else timer = 60;
                }
                break;

            case APPROACH:  // їде за кут
                if (getDistanceSq(hideSpot.x, hideSpot.y, hideSpot.z) < 1.5D) {
                    startPeek();
                } else if (seen && dist < 24.0D) {
                    startHide(p);
                } else if (timer <= 0 || getNavigator().noPath()) {
                    // не доїхав: переміщується, тільки якщо цього ніхто не побачить
                    if (!seen && !canSee(p, hideSpot.x, hideSpot.y, hideSpot.z)) {
                        setPositionAndUpdate(hideSpot.x, hideSpot.y, hideSpot.z);
                        startPeek();
                    } else {
                        state = State.STALK;
                        timer = 60;
                    }
                }
                break;

            case PEEK:      // визирає з-за кута і дивиться
                getLookHelper().setLookPositionWithEntity(p, 60.0F, 60.0F);
                if (getDistanceSq(peekSpot.x, peekSpot.y, peekSpot.z) > 0.04D) {
                    getMoveHelper().setMoveTo(peekSpot.x, peekSpot.y, peekSpot.z, 0.8D);
                }
                seenTicks = seen ? seenTicks + 1 : seenTicks;
                if (seenTicks > 10 || dist < 6.0D || timer <= 0) {
                    peeks++;
                    state = State.HIDE;   // дуже швидко ховається
                    timer = 25;
                }
                break;

            case HIDE:
                if (hideSpot != null) {
                    getMoveHelper().setMoveTo(hideSpot.x, hideSpot.y, hideSpot.z, 2.4D);
                }
                if (timer <= 0) {
                    state = State.STALK;
                    timer = 200 + rand.nextInt(600);   // 10-40 секунд паузи
                }
                break;

            case HUNT:
                getLookHelper().setLookPositionWithEntity(p, 30.0F, 30.0F);
                if (ticksExisted % 10 == 0) goTo(p.getPositionVector(), 1.15D);
                if (dist < 3.0D) {
                    getMoveHelper().setMoveTo(p.posX, p.posY, p.posZ, 1.0D);
                }
                if (dist < 2.2D && attackCooldown == 0 && canEntityBeSeen(p)) {
                    catchVictim(p);
                }
                if (timer <= 0) {         // гравець вижив 30 секунд
                    peeks = 0;
                    startHide(p);
                }
                break;
        }

        if (!getNavigator().noPath() && ticksExisted % 14 == 0) {
            playSound(WatcherMod.WHEELS, 0.5F, 0.9F + rand.nextFloat() * 0.2F);
        }
    }

    private void catchVictim(EntityPlayer p) {
        scareTicks = SCARE_TIME;
        dataManager.set(VICTIM, p.getEntityId());
        swingArm(EnumHand.MAIN_HAND);
        p.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, SCARE_TIME, 6));
        p.addPotionEffect(new PotionEffect(MobEffects.BLINDNESS, 100, 0));
        p.addPotionEffect(new PotionEffect(MobEffects.NAUSEA, 140, 0));
        playSound(WatcherMod.JUMPSCARE, 3.0F, 1.0F);
    }

    private void startApproach(EntityPlayer p) {
        state = State.APPROACH;
        timer = 160;
        goTo(hideSpot, 1.1D);
    }

    private void startPeek() {
        getNavigator().clearPath();
        state = State.PEEK;
        timer = 100 + rand.nextInt(100);
        seenTicks = 0;
        if (rand.nextBoolean()) playSound(WatcherMod.BREATH, 1.2F, 1.0F);
    }

    private void startHunt() {
        state = State.HUNT;
        timer = 600;
        playSound(WatcherMod.SCREAM, 3.0F, 1.0F);
    }

    /** Тікає туди, де гравець його не бачить. */
    private void startHide(EntityPlayer p) {
        for (int i = 0; i < 30; i++) {
            Vec3d v = standable(posX + rand.nextInt(17) - 8, p.posY, posZ + rand.nextInt(17) - 8);
            if (v != null && !canSee(p, v.x, v.y, v.z)
                    && p.getDistanceSq(v.x, v.y, v.z) > 64.0D && goTo(v, 1.8D)) {
                state = State.STALK;
                timer = 100 + rand.nextInt(200);
                return;
            }
        }
        state = State.STALK;
        timer = 80;
    }

    /** Шукає кут: точку, яку видно гравцю, поруч із точкою, яку не видно. */
    private boolean findPeekSpot(EntityPlayer p) {
        for (int i = 0; i < 80; i++) {
            // збоку від погляду гравця, щоб помітив краєм ока
            float side = rand.nextBoolean() ? 1.0F : -1.0F;
            double angle = Math.toRadians(p.rotationYaw + side * (35 + rand.nextInt(100)));
            double d = 8 + rand.nextInt(11);
            Vec3d v = standable(p.posX - Math.sin(angle) * d, p.posY, p.posZ + Math.cos(angle) * d);
            if (v == null || !canSee(p, v.x, v.y, v.z)) continue;
            for (EnumFacing f : EnumFacing.HORIZONTALS) {
                for (int off = 1; off <= 2; off++) {
                    Vec3d h = standable(v.x + f.getFrontOffsetX() * off, v.y,
                                        v.z + f.getFrontOffsetZ() * off);
                    if (h != null && !canSee(p, h.x, h.y, h.z)) {
                        peekSpot = v;
                        hideSpot = h;
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private Vec3d standable(double x, double y, double z) {
        BlockPos base = new BlockPos(x, y, z);
        for (int dy = 2; dy >= -3; dy--) {
            BlockPos pos = base.up(dy);
            if (world.getBlockState(pos.down()).isSideSolid(world, pos.down(), EnumFacing.UP)
                    && free(pos) && free(pos.up())) {
                return new Vec3d(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
            }
        }
        return null;
    }

    private boolean free(BlockPos pos) {
        IBlockState s = world.getBlockState(pos);
        return !s.getMaterial().blocksMovement() && !s.getMaterial().isLiquid();
    }

    /** Чи є пряма лінія від очей гравця до голови монстра в точці (x,y,z). */
    private boolean canSee(EntityPlayer p, double x, double y, double z) {
        double head = bigFits(x, y, z) ? BIG_H * 0.85D : SMALL_H * 0.85D;
        return world.rayTraceBlocks(p.getPositionEyes(1.0F),
                new Vec3d(x, y + head, z), false, true, false) == null;
    }

    private boolean isLookedAtBy(EntityPlayer p) {
        Vec3d to = new Vec3d(posX - p.posX,
                posY + getEyeHeight() - (p.posY + p.getEyeHeight()), posZ - p.posZ).normalize();
        return p.getLook(1.0F).dotProduct(to) > 0.6D && p.canEntityBeSeen(this);
    }

    // ====== ДВЕРІ, КНОПКИ, ВАЖЕЛІ ======
    private void useThings() {
        if (ticksExisted % 5 != 0) return;
        BlockPos me = new BlockPos(this);
        for (BlockPos pos : BlockPos.getAllInBox(me.add(-1, 0, -1), me.add(1, 2, 1))) {
            IBlockState s = world.getBlockState(pos);
            Block b = s.getBlock();
            if (b instanceof BlockDoor && s.getMaterial() == Material.WOOD && !getNavigator().noPath()) {
                if (!s.getActualState(world, pos).getValue(BlockDoor.OPEN)) {
                    ((BlockDoor) b).toggleDoor(world, pos, true);
                }
            } else if (USE_LEVERS && leverCooldown == 0
                    && (b instanceof BlockButton || b instanceof BlockLever)
                    && rand.nextInt(8) == 0) {
                b.onBlockActivated(world, pos, s, null, EnumHand.MAIN_HAND, EnumFacing.UP, 0, 0, 0);
                swingArm(EnumHand.MAIN_HAND);
                leverCooldown = 600;
            }
        }
    }

    // ====== ЙОГО МОЖНА ВБИТИ ТІЛЬКИ СКАЛЬПЕЛЕМ ======
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source == DamageSource.OUT_OF_WORLD) return super.attackEntityFrom(source, amount);
        Entity attacker = source.getImmediateSource();
        if (attacker instanceof EntityPlayer
                && ((EntityLivingBase) attacker).getHeldItemMainhand().getItem() == WatcherMod.SCALPEL) {
            boolean hit = super.attackEntityFrom(source, 25.0F);   // 4 удари
            if (hit && !world.isRemote) {
                scareTicks = 0;          // удар скальпелем рятує жертву
                dataManager.set(VICTIM, -1);
                playSound(WatcherMod.SCREAM, 1.5F, 1.4F);
                state = State.HIDE;
                timer = 40;
            }
            return hit;
        }
        return false;
    }

    @Override
    protected boolean canDespawn() { return false; }

    @Override
    public void fall(float distance, float multiplier) { }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("Peeks", peeks);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        peeks = tag.getInteger("Peeks");
    }
}
