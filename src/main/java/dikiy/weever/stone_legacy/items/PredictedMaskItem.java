package dikiy.weever.stone_legacy.event;

import com.github.standobyte.jojo.init.power.non_stand.ModPowers;
import com.github.standobyte.jojo.power.impl.nonstand.INonStandPower;
import dikiy.weever.stone_legacy.StoneLegacyAddon;
import dikiy.weever.stone_legacy.capability.PillarmanUtilCap;
import dikiy.weever.stone_legacy.capability.PillarmanUtilProvider;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = StoneLegacyAddon.MOD_ID)
public class UltimateLifeformHandler {

    private static final UUID ULTIMATE_HEALTH_UUID = UUID.fromString("e7b4c2d1-8a3f-4b9e-9c1d-5f6a7b8c9d0e");

    public static void applyUltimateHealth(LivingEntity entity) {
        ModifiableAttributeInstance maxHealth = entity.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null && maxHealth.getModifier(ULTIMATE_HEALTH_UUID) == null) {
            maxHealth.addPermanentModifier(new AttributeModifier(
                    ULTIMATE_HEALTH_UUID,
                    "Ultimate Lifeform Health Bonus",
                    20.0D,
                    AttributeModifier.Operation.ADDITION
            ));
        }
    }

    public static void removeUltimateHealth(LivingEntity entity) {
        ModifiableAttributeInstance maxHealth = entity.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null && maxHealth.getModifier(ULTIMATE_HEALTH_UUID) != null) {
            maxHealth.removeModifier(ULTIMATE_HEALTH_UUID);
        }
    }

    private static boolean isUltimatePillarman(LivingEntity entity) {
        boolean isPillarman = INonStandPower.getNonStandPowerOptional(entity)
                .map(power -> power.getType() == ModPowers.PILLAR_MAN.get())
                .orElse(false);
        if (!isPillarman) {
            return false;
        }
        return entity.getCapability(PillarmanUtilProvider.CAPABILITY)
                .map(PillarmanUtilCap::isUltimateLifeform)
                .orElse(false);
    }

    private static boolean isBlockedDamage(DamageSource source) {
        if (source == null) {
            return false;
        }
        if (source == DamageSource.LAVA  source.isFire()  source == DamageSource.DROWN) {
            return true;
        }
        String msgId = source.getMsgId();
        return msgId != null && (msgId.contains("sun") || msgId.contains("ultraviolet"));
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingAttack(LivingAttackEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (entity != null && isBlockedDamage(event.getSource()) && isUltimatePillarman(entity)) {
            event.setCanceled(true);
            if (entity.isOnFire()) {
                entity.clearFire();
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingHurt(LivingHurtEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (entity != null && isBlockedDamage(event.getSource()) && isUltimatePillarman(entity)) {
            event.setCanceled(true);
            event.setAmount(0.0F);
        }
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingUpdateEvent event) {
