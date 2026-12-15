package com.example.footballmod;

import java.util.EnumSet;
import java.util.List;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class FootballerEntity extends Monster {

    private static final EntityDataAccessor<Boolean> DATA_ARM_OUT =
            SynchedEntityData.defineId(FootballerEntity.class, EntityDataSerializers.BOOLEAN);

    /** Дальность воздушной волны, блоков. */
    private static final int RANGE = 15;

    /** Сколько тиков моб остаётся спокойным после бургера (5 минут). */
    public static final int CALM_TICKS = 20 * 60 * 5;

    private int calmTicks;

    // Анимация выезда руки из живота (0 = спрятана, 1 = полностью выдвинута)
    private float armProgress;
    private float armProgressO;

    public FootballerEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 500.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ARM_OUT, false);
    }

    public boolean isArmOut() {
        return this.entityData.get(DATA_ARM_OUT);
    }

    public void setArmOut(boolean out) {
        this.entityData.set(DATA_ARM_OUT, out);
    }

    public float getArmProgress(float partialTick) {
        return Mth.lerp(partialTick, this.armProgressO, this.armProgress);
    }

    public boolean isCalm() {
        return this.calmTicks > 0;
    }

    /** Бургер успокаивает: моб забывает цель и какое-то время никого не атакует. */
    public void calmDown(int ticks) {
        this.calmTicks = ticks;
        this.setTarget(null);
        this.setLastHurtByMob(null);
        this.setAggressive(false);
        this.setArmOut(false);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 3.0, this.getZ(),
                    7, 0.6, 0.4, 0.6, 0.02);
            serverLevel.playSound(null, this.getX(), this.getY() + 2.5, this.getZ(),
                    SoundEvents.PLAYER_BURP, SoundSource.HOSTILE, 1.0F, 0.6F);
        }
    }

    @Override
    public void setTarget(LivingEntity target) {
        // пока спокоен - никого не выбирает целью
        if (target != null && this.isCalm()) {
            return;
        }
        super.setTarget(target);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // ударили - успокоенность сразу пропадает
        if (this.calmTicks > 0 && source.getEntity() instanceof LivingEntity) {
            this.calmTicks = 0;
        }
        return super.hurt(source, amount);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("CalmTicks", this.calmTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.calmTicks = tag.getInt("CalmTicks");
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.calmTicks > 0) {
            this.calmTicks--;
        }
        this.armProgressO = this.armProgress;
        float target = isArmOut() ? 1.0F : 0.0F;
        this.armProgress += Mth.clamp(target - this.armProgress, -0.25F, 0.25F);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new AirBlastGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        // Нейтральный: нападает на игрока, только если тот посмотрел на его причёску
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
                this, Player.class, 10, false, false,
                (LivingEntity target) -> target instanceof Player player && isStaredAtBy(player)));
    }

    /** Игрок смотрит на голову (причёску) моба - как взгляд на эндермена. */
    private boolean isStaredAtBy(Player player) {
        if (player.isSpectator() || player.isCreative()) {
            return false;
        }
        double hairY = this.getY() + 2.85; // уровень волос
        Vec3 view = player.getViewVector(1.0F).normalize();
        Vec3 toHair = new Vec3(this.getX() - player.getX(), hairY - player.getEyeY(), this.getZ() - player.getZ());
        double dist = toHair.length();
        if (dist > 32.0) {
            return false;
        }
        toHair = toHair.normalize();
        double dot = view.dot(toHair);
        return dot > 1.0 - 0.05 / dist && player.hasLineOfSight(this);
    }

    /** Воздушная волна: из центра живота выезжает рука и бьёт струёй воздуха. */
    private void fireAirBlast(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Vec3 dir = new Vec3(target.getX() - this.getX(), 0.0, target.getZ() - this.getZ());
        if (dir.lengthSqr() < 1.0E-4) {
            return;
        }
        dir = dir.normalize();
        Vec3 origin = this.position().add(0.0, 1.5, 0.0).add(dir.scale(1.2));

        serverLevel.playSound(null, this.getX(), this.getY() + 1.5, this.getZ(),
                SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 1.5F, 0.8F);
        for (int i = 0; i < RANGE; i++) {
            Vec3 p = origin.add(dir.scale(i * 1.0));
            serverLevel.sendParticles(ParticleTypes.CLOUD, p.x, p.y, p.z, 4, 0.2, 0.2, 0.2, 0.03);
        }

        List<LivingEntity> victims = serverLevel.getEntitiesOfClass(LivingEntity.class,
                this.getBoundingBox().inflate(RANGE, 3.0, RANGE),
                e -> e != this && !(e instanceof FootballerEntity));
        for (LivingEntity e : victims) {
            Vec3 to = new Vec3(e.getX() - this.getX(), 0.0, e.getZ() - this.getZ());
            double len = to.length();
            if (len < 1.0E-4 || len > RANGE) {
                continue;
            }
            if (to.normalize().dot(dir) > 0.85) {
                e.hurt(this.damageSources().mobAttack(this), 3.0F);
                e.push(dir.x * 1.7, 0.45, dir.z * 1.7);
                e.hurtMarked = true;
            }
        }
    }

    private static class AirBlastGoal extends Goal {
        private final FootballerEntity mob;
        private LivingEntity target;
        private int age;
        private int nextUseTick = 40;

        AirBlastGoal(FootballerEntity mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = mob.getTarget();
            if (t == null || !t.isAlive() || mob.tickCount < nextUseTick) {
                return false;
            }
            double d = mob.distanceTo(t);
            return d > 2.5 && d < RANGE && mob.hasLineOfSight(t);
        }

        @Override
        public boolean canContinueToUse() {
            return !mob.isCalm() && age < 28 && target != null && target.isAlive();
        }

        @Override
        public void start() {
            target = mob.getTarget();
            age = 0;
            mob.getNavigation().stop();
            mob.setArmOut(true);
        }

        @Override
        public void tick() {
            age++;
            if (target != null) {
                mob.getLookControl().setLookAt(target, 40.0F, 40.0F);
            }
            if (age == 14 && target != null) {
                mob.fireAirBlast(target);
            }
        }

        @Override
        public void stop() {
            mob.setArmOut(false);
            nextUseTick = mob.tickCount + 400; // 20 секунд между выстрелами
            target = null;
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ZOMBIE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ZOMBIE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_DEATH;
    }
}
