package io.github.oz.damage2health;

import io.github.oz.damage2health.data.DamageAttachments;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;

public final class PlayerEvents {

    private PlayerEvents() {
    }

    public static void register() {

        // Preserve damage and maximum health when player data is copied.
        ServerPlayerEvents.COPY_FROM.register(
                (oldPlayer, newPlayer, alive) -> {

                    newPlayer.setAttached(
                            DamageAttachments.TOTAL_DAMAGE,
                            PlayerDamageTracker.get(oldPlayer)
                    );

                    HealthManager.updatePlayerHealth(newPlayer);
                }
        );

        // Fully heal the player after death and respawning.
        ServerPlayerEvents.AFTER_RESPAWN.register(
                (oldPlayer, newPlayer, alive) -> {

                    if (!alive) {
                        newPlayer.setHealth(newPlayer.getMaxHealth());

                        Damage2Health.LOGGER.info(
                                "Restored full health for {} after respawning.",
                                newPlayer.getName().getString()
                        );
                    }
                }
        );
    }
}
