package bleh.nucleus.client.reading;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;
import java.util.List;

public final class ArmorStandFinder {
    private ArmorStandFinder() {}

    public static ArmorStand findClosestArmorStand(Entity target, String namePart, double radius) {
        Level level = target.level();
        if (level == null) {
            return null;
        }

        AABB searchBox = target.getBoundingBox().inflate(radius);

        List<ArmorStand> matches = level.getEntitiesOfClass(
                ArmorStand.class,
                searchBox,
                stand -> {
                    if (!stand.hasCustomName() || stand.getCustomName() == null) {
                        return false;
                    }
                    String cleanName = stand.getCustomName().getString().replaceAll("§.", "").trim();
                    return cleanName.contains(namePart);
                }
        );

        return matches.stream()
                .min(Comparator.comparingDouble(stand -> stand.distanceToSqr(target)))
                .orElse(null);
    }
}