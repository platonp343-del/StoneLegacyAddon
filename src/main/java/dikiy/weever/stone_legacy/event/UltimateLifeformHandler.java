package dikiy.weever.stone_legacy.event;

import com.github.standobyte.jojo.init.ModStatusEffects;
import com.github.standobyte.jojo.init.power.non_stand.ModPowers;
import com.github.standobyte.jojo.power.impl.nonstand.INonStandPower;
import com.github.standobyte.jojo.util.mc.damage.DamageUtil;
import dikiy.weever.stone_legacy.capability.PillarmanUtilCap;
import dikiy.weever.stone_legacy.capability.PillarmanUtilProvider;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.PotionEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = "stone_legacy")
public class UltimateLifeformHandler {

    private static final UUID ULTIMATE_HEALTH_UUID = UUID.fromString("a1b2c3d4-e5f6-7890-abcd-ef1234567890");
    private static final UUID ULTIMATE_DAMAGE_UUID = UUID.fromString("b2c3d4e5-f6a7-8901-bcde-f12345678901");
    private static final UUID ULTIMATE_ARMOR_UUID = UUID.fromString("c3d4e5f6-a7b8-9012-cdef-123456789012");

    public static boolean isUltimatePillarman(LivingEntity entity) {
        if (!(entity instanceof PlayerEntity)) {
            return false;
        }
        PlayerEntity player = (PlayerEntity) entity;
        boolean isPillarman = INonStandPower.getNonStandPowerOptional(player)
                .map(power -> power.getType() == ModPowers.PILLAR_MAN.get())
                .orElse(false);

        if (!isPillarman) {
            return false;
        }

        if (player.getPersistentData().getBoolean("StoneLegacyUltimate")) {
            return true;
        }

        return player.getCapability(PillarmanUtilProvider.CAPABILITY)
                .map(PillarmanUtilCap::isUltimateLifeform)
                .orElse(false);
    }

    public static void applyUltimateAttributes(PlayerEntity player) {
        if (player == null) {
            return;
        }
        player.getPersistentData().putBoolean("StoneLegacyUltimate", true);

        ModifiableAttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null && maxHealth.getModifier(ULTIMATE_HEALTH_UUID) == null) {
            maxHealth.addPermanentModifier(new AttributeModifier(
                    ULTIMATE_HEALTH_UUID, "Ultimate Lifeform Health", 20.0D, AttributeModifier.Operation.ADDITION));
        }

        ModifiableAttributeInstance attackDamage = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackDamage != null && attackDamage.getModifier(ULTIMATE_DAMAGE_UUID) == null) {
            attackDamage.addPermanentModifier(new AttributeModifier(
                    ULTIMATE_DAMAGE_UUID, "Ultimate Lifeform Damage", 8.0D, AttributeModifier.Operation.ADDITION));
        }

        ModifiableAttributeInstance armor = player.getAttribute(Attributes.ARMOR);
        if (armor != null && armor.getModifier(ULTIMATE_ARMOR_UUID) == null) {
            armor.addPermanentModifier(new AttributeModifier(
                    ULTIMATE_ARMOR_UUID, "Ultimate Lifeform Armor", 10.0D, AttributeModifier.Operation.ADDITION));
        }
    }

    private static boolean isSunNegativeEffect(Effect effect) {
        if (effect == null || effect == ModStatusEffects.SUN_RESISTANCE.get()) {
            return false;
        }
        if (effect.getRegistryName() != null) {
            String path = effect.getRegistryName().getPath().toLowerCase();
            return path.contains("sun") || path.contains("ultraviolet") || path.contains("uv");
        }
        return false;
    }

    private static boolean isImmuneDamage(DamageSource source) {
        if (source == null) {
            return false;
        }
        String msgId = source.getMsgId() != null ? source.getMsgId().toLowerCase() : "";
        return source == DamageUtil.ULTRAVIOLET
                || msgId.contains("ultraviolet")
                || msgId.contains("sun")
                || source == DamageSource.LAVA
                || source.isFire()
                || source == DamageSource.DROWN
                || source == DamageSource.IN_FIRE
                || source == DamageSource.ON_FIRE
                || source == DamageSource.HOT_FLOOR;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onPotionApplicable(PotionEvent.PotionApplicableEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (entity != null && isUltimatePillarman(entity) && event.getPotionEffect() != null) {
            if (isSunNegativeEffect(event.getPotionEffect().getEffect())) {
                event.setResult(Event.Result.DENY);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingUpdateEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (entity != null && isUltimatePillarman(entity)) {
            if (entity.isOnFire() || entity.getRemainingFireTicks() > 0) {
                entity.clearFire();
                entity.setRemainingFireTicks(0);
            }

            List<Effect> toRemove = new ArrayList<>();
            for (EffectInstance inst : entity.getActiveEffects()) {
                if (isSunNegativeEffect(inst.getEffect())) {
                    toRemove.add(inst.getEffect());
                }
            }
            for (Effect eff : toRemove) {
                entity.removeEffect(eff);
            }

            if (!entity.level.isClientSide()) {
                if (entity instanceof PlayerEntity) {
                    applyUltimateAttributes((PlayerEntity) entity);
                }

                entity.addEffect(new EffectInstance(ModStatusEffects.SUN_RESISTANCE.get(), 100, 9, false, false));
                entity.setAirSupply(entity.getMaxAirSupply());

                if (entity.tickCount % 20 == 0) {
                    entity.addEffect(new EffectInstance(Effects.REGENERATION, 40, 2, false, false));
                    entity.addEffect(new EffectInstance(Effects.MOVEMENT_SPEED, 40, 1, false, false));
                    entity.addEffect(new EffectInstance(Effects.JUMP, 40, 1, false, false));
                    entity.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE, 40, 1, false, false));
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingAttack(LivingAttackEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (entity != null && isUltimatePillarman(entity) && isImmuneDamage(event.getSource())) {
            entity.clearFire();
            entity.setRemainingFireTicks(0);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingHurt(LivingHurtEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (entity != null && isUltimatePillarman(entity) && isImmuneDamage(event.getSource())) {
            entity.clearFire();
            entity.setRemainingFireTicks(0);
            event.setAmount(0.0F);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        PlayerEntity oldPlayer = event.getOriginal();
        PlayerEntity newPlayer = event.getPlayer();
        if (oldPlayer.getPersistentData().getBoolean("StoneLegacyUltimate")) {
            newPlayer.getPersistentData().putBoolean("StoneLegacyUltimate", true);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        PlayerEntity player = event.getPlayer();
        if (player != null && isUltimatePillarman(player)) {
            applyUltimateAttributes(player);
            player.setHealth(player.getMaxHealth());
        }
    }
}
