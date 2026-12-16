package dikiy.weever.stone_legacy.event;

import com.github.standobyte.jojo.init.power.non_stand.ModPowers;
import com.github.standobyte.jojo.power.impl.nonstand.INonStandPower;
import com.github.standobyte.jojo.util.mc.damage.ModDamageSources;
import dikiy.weever.stone_legacy.StoneLegacyAddon;
import dikiy.weever.stone_legacy.capability.PillarmanUtilCap;
import dikiy.weever.stone_legacy.capability.PillarmanUtilProvider;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = StoneLegacyAddon.MOD_ID)
public class UltimateLifeformHandler {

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
        if (source == DamageSource.LAVA || source.isFire() || source == DamageSource.DROWN) {
            return true;
        }
        if (source == ModDamageSources.SUNLIGHT) {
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
        LivingEntity entity = event.getEntityLiving();
        if (entity != null && !entity.level.isClientSide() && isUltimatePillarman(entity)) {
            if (entity.isOnFire()) {
                entity.clearFire();
            }
            if (entity.getAirSupply() < entity.getMaxAirSupply()) {
                entity.setAirSupply(entity.getMaxAirSupply());
            }
        }
    }
}
