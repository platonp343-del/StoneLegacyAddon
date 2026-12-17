package dikiy.weever.stone_legacy.mixin;

import com.github.standobyte.jojo.init.ModStatusEffects;
import com.github.standobyte.jojo.power.impl.nonstand.TypeSpecificData;
import com.github.standobyte.jojo.power.impl.nonstand.type.NonStandPowerType;
import com.github.standobyte.jojo.power.impl.nonstand.type.pillarman.PillarmanData;
import dikiy.weever.stone_legacy.capability.PillarmanUtilCap;
import dikiy.weever.stone_legacy.capability.PillarmanUtilProvider;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PillarmanData.class, remap = false)
public abstract class PillarmanDataMixin extends TypeSpecificData {
    @Inject(method = "onPowerGiven", at = @At("HEAD"))
    public void onPowerGiven(NonStandPowerType<?> oldType, TypeSpecificData oldData, CallbackInfo ci) {
    }

    @Inject(method = "tick", at = @At("TAIL"))
    public void onPillarmanTick(CallbackInfo ci) {
        LivingEntity user = power.getUser();
        if (user != null) {
            boolean isUltimate = user.getPersistentData().getBoolean("StoneLegacyUltimate")
                    || user.getCapability(PillarmanUtilProvider.CAPABILITY).map(PillarmanUtilCap::isUltimateLifeform).orElse(false);
            if (isUltimate) {
                user.clearFire();
                user.setRemainingFireTicks(0);
                if (user.hasEffect(ModStatusEffects.SUN_BURN.get())) {
                    user.removeEffect(ModStatusEffects.SUN_BURN.get());
                }
            }
        }
    }
}
