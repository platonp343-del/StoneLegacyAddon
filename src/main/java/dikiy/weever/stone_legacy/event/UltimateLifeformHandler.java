LivingEntity entity = event.getEntityLiving();
        if (entity != null && !entity.level.isClientSide()) {
            if (isUltimatePillarman(entity)) {
                applyUltimateHealth(entity);
                if (entity.isOnFire()) {
                    entity.clearFire();
                }
                if (entity.getAirSupply() < entity.getMaxAirSupply()) {
                    entity.setAirSupply(entity.getMaxAirSupply());
                }
            } else {
                removeUltimateHealth(entity);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        LivingEntity entity = event.getEntityLiving();
        if (entity != null && isUltimatePillarman(entity)) {
            applyUltimateHealth(entity);
            entity.setHealth(entity.getMaxHealth());
        }
    }
}
