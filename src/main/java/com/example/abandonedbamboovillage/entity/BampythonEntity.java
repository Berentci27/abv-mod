package com.example.abandonedbamboovillage.entity;

import com.example.abandonedbamboovillage.init.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;

import java.util.EnumSet;

public class BampythonEntity extends PathfinderMob {

    // ── Animasyon durumları ─────────────────────────────────────────────────
    private static final EntityDataAccessor<Integer> ANIM_STATE =
            SynchedEntityData.defineId(BampythonEntity.class, EntityDataSerializers.INT);

    public static final int ANIM_IDLE    = 0;
    public static final int ANIM_SLITHER = 1;
    public static final int ANIM_STRIKE  = 2;
    public static final int ANIM_COIL    = 3;
    public static final int ANIM_RAGE    = 4;

    private boolean isEnraged  = false;
    private int     enrageTimer = 0;
    private int     constrictCD = 0;

    public BampythonEntity(EntityType<? extends BampythonEntity> type, Level level) {
        super(type, level);
        this.maxUpStep = 1.0f;
    }

    // ── Attribute'lar (Warden benzeri güç) ──────────────────────────────────
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH,           120.0)
                .add(Attributes.ATTACK_DAMAGE,          8.0)
                .add(Attributes.MOVEMENT_SPEED,        0.20)
                .add(Attributes.FOLLOW_RANGE,          24.0)
                .add(Attributes.KNOCKBACK_RESISTANCE,   1.0)  // geri itilmez
                .add(Attributes.ARMOR,                  6.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ANIM_STATE, ANIM_IDLE);
    }

    public int  getAnimState()       { return entityData.get(ANIM_STATE); }
    public void setAnimState(int s)  { entityData.set(ANIM_STATE, s); }

    // ── AI Hedefleri ────────────────────────────────────────────────────────
    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new BampythonStrikeGoal(this));
        goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 12f));
        goalSelector.addGoal(4, new RandomLookAroundGoal(this));

        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(
                this, Player.class, 10, true, false,
                e -> distanceTo(e) < 12.0 || isEnraged));
    }

    // ── Her tick ────────────────────────────────────────────────────────────
    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;

        tickEnrage();
        tickAnimationState();
        if (constrictCD > 0) constrictCD--;
    }

    private void tickEnrage() {
        if (!isEnraged && getHealth() < getMaxHealth() * 0.5f) {
            isEnraged = true;
            enrageTimer = 0;
            setAnimState(ANIM_RAGE);
            getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.27);
            getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(10.0);
            playSound(SoundEvents.RAVAGER_ROAR, 2f, 0.6f);
        }

        if (isEnraged) {
            enrageTimer++;
            if (enrageTimer == 40) setAnimState(ANIM_SLITHER);

            // Yeşil partiküller
            if (level() instanceof ServerLevel sl && tickCount % 8 == 0) {
                sl.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR,
                        getX(), getY() + 1.5, getZ(), 6, 0.5, 0.5, 0.5, 0.01);
                sl.sendParticles(ParticleTypes.EFFECT,
                        getX(), getY() + 1.0, getZ(), 3, 0.3, 0.3, 0.3, 0.01);
            }
        }
    }

    private void tickAnimationState() {
        int cur = getAnimState();
        // Strike / Coil / Rage animasyonlarına müdahale etme
        if (cur == ANIM_STRIKE || cur == ANIM_COIL || cur == ANIM_RAGE) return;
        Vec3 v = getDeltaMovement();
        setAnimState(v.x * v.x + v.z * v.z > 0.001 ? ANIM_SLITHER : ANIM_IDLE);
    }

    // ── Saldırı ─────────────────────────────────────────────────────────────
    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            // Her ısırıkta: Zehir II (3s) + Yavaşlatma II (5s)
            living.addEffect(new MobEffectInstance(MobEffects.POISON,            60, 1));
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));

            // Constrict: %30 HP altında, 10 saniye cooldown
            if (getHealth() < getMaxHealth() * 0.30f && constrictCD == 0) {
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 10));
                constrictCD = 200;
                setAnimState(ANIM_COIL);
                playSound(SoundEvents.RAVAGER_ATTACK, 1.5f, 0.5f);
            }
        }
        return hit;
    }

    // Büyü hasarına (zehir) bağışık
    @Override
    public boolean isInvulnerableTo(DamageSource src) {
        if (src.is(DamageTypes.MAGIC)) return true;
        return super.isInvulnerableTo(src);
    }

    // ── Sesler ──────────────────────────────────────────────────────────────
    @Override protected SoundEvent getAmbientSound()                         { return SoundEvents.GUARDIAN_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s)              { return SoundEvents.RAVAGER_HURT; }
    @Override protected SoundEvent getDeathSound()                           { return SoundEvents.RAVAGER_DEATH; }
    @Override protected void       playStepSound(BlockPos p, BlockState b)   { /* yılan sessiz yürür */ }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dim) {
        return 2.4f;
    }

    // ── NBT Kayıt ───────────────────────────────────────────────────────────
    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        isEnraged = tag.getBoolean("IsEnraged");
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("IsEnraged", isEnraged);
    }

    // ════════════════════════════════════════════════════════════════════════
    // Strike Goal — 12 tick rüzgar + darbe penceresi
    // ════════════════════════════════════════════════════════════════════════
    static class BampythonStrikeGoal extends Goal {
        private final BampythonEntity snake;
        private LivingEntity target;
        private int tick;
        private static final int WINDUP = 12, WINDOW = 8;

        BampythonStrikeGoal(BampythonEntity snake) {
            this.snake = snake;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override public boolean canUse() {
            target = snake.getTarget();
            return target != null && target.isAlive() && snake.distanceTo(target) < 4.5;
        }
        @Override public boolean canContinueToUse() {
            return tick < WINDUP + WINDOW && target != null && target.isAlive();
        }
        @Override public void start() {
            tick = 0;
            snake.setAnimState(ANIM_STRIKE);
        }
        @Override public void tick() {
            if (target == null) return;
            snake.getLookControl().setLookAt(target, 30f, 30f);
            tick++;
            if (tick == WINDUP) {
                snake.doHurtTarget(target);
                snake.playSound(SoundEvents.SPIDER_HURT, 1.2f, 0.7f);
            }
        }
        @Override public void stop() {
            tick = 0;
            snake.setAnimState(ANIM_IDLE);
        }
    }
}
