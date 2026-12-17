package dikiy.weever.stone_legacy.event;

import com.github.standobyte.jojo.init.ModStatusEffects;
import com.github.standobyte.jojo.power.impl.nonstand.type.pillarman.PillarmanUtil;
import dikiy.weever.stone_legacy.capability.PillarmanUtilCap;
import dikiy.weever.stone_legacy.capability.PillarmanUtilCapProvider;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = "stone_legacy")
public class UltimateLifeformHandler {

    private static final String ULTIMATE_TAG = "StoneLegacyUltimateLifeform";
    private static final UUID ULTIMATE_HEALTH_UUID = UUID.fromString("a1b2c3d4-e5f6-7890-abcd-ef1234567890");
    private static final UUID ULTIMATE_DAMAGE_UUID = UUID.fromString("b2c3d4e5-f6a7-8901-bcde-f12345678901");
    private static final UUID ULTIMATE_ARMOR_UUID = UUID.fromString("c3d4e5f6-a7b8-9012-cdef-123456789012");

    public static void setUltimatePillarman(PlayerEntity player, boolean value) {
        if (player == null) {
            return;
        }
        player.getPersistentData().putBoolean(ULTIMATE_TAG, value);
        player.getCapability(PillarmanUtilCapProvider.PILLARMAN_UTIL_CAP).ifPresent(cap -> {
            cap.setUltimateLifeform(value);
        });
    }

    public static boolean isUltimatePillarman(LivingEntity entity) {
        if (!(entity instanceof PlayerEntity)) {
            return false;
        }
        PlayerEntity player = (PlayerEntity) entity;
        if (!PillarmanUtil.isPillarman(player)) {
            return false;
        }
        if (player.getPersistentData().getBoolean(ULTIMATE_TAG)) {
            return true;
        }
        return player.getCapability(PillarmanUtilCapProvider.PILLARMAN_UTIL_CAP)
                .map(PillarmanUtilCap::isUltimateLifeform)
                .orElse(false);
    }

    public static void applyUltimateAttributes(PlayerEntity player) {
        if (player == null) {
            return;
        }
        player.getPersistentData().putBoolean(ULTIMATE_TAG, true);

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

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingUpdateEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (entity != null && !entity.level.isClientSide() && isUltimatePillarman(entity)) {
            if (entity instanceof PlayerEntity) {
                applyUltimateAttributes((PlayerEntity) entity);
            }

            if (entity.isOnFire()) {
                entity.clearFire();
            }

            if (!entity.hasEffect(ModStatusEffects.SUN_RESISTANCE.get())) {
                entity.addEffect(new EffectInstance(ModStatusEffects.SUN_RESISTANCE.get(), 40, 4, false, false));
            }

            entity.setAirSupply(entity.getMaxAirSupply());

            if (entity.tickCount % 20 == 0) {
                entity.addEffect(new EffectInstance(Effects.REGENERATION, 40, 2, false, false));
                entity.addEffect(new EffectInstance(Effects.MOVEMENT_SPEED, 40, 1, false, false));
                entity.addEffect(new EffectInstance(Effects.JUMP, 40, 1, false, false));
                entity.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE, 40, 1, false, false));
            }
        }
    }

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (entity != null && isUltimatePillarman(entity)) {
            DamageSource source = event.getSource();
            if (source == DamageSource.LAVA
                    || source.isFire()
                    || source == DamageSource.DROWN
                    || source == DamageSource.IN_FIRE
                    || source == DamageSource.ON_FIRE
                    || source == DamageSource.HOT_FLOOR) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        PlayerEntity oldPlayer = event.getOriginal();
        PlayerEntity newPlayer = event.getPlayer();
        CompoundNBT oldData = oldPlayer.getPersistentData();
        if (oldData.getBoolean(ULTIMATE_TAG)) {
            setUltimatePillarman(newPlayer, true);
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
