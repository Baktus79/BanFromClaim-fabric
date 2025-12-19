package no.vestlandetmc.bfc.handler;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

import org.joml.Vector3f;

public final class ParticleHandler {

    private final ServerLevel level;
    private final Vec3 center;

    public ParticleHandler(ServerLevel level, Vec3 center) {
        this.level = level;
        this.center = center;
    }

    /**
     * Draws a vertical particle circle aligned on either X or Z axis.
     *
     * @param radius Radius of the circle
     * @param isX    true = X/Y plane, false = Z/Y plane
     */
    public void drawCircle(float radius, boolean isX) {

        // Red dust particle (same color intent as Bukkit version)
        final DustParticleOptions dust =
            new DustParticleOptions(
                new Vector3f(100f / 255f, 0f, 0f),
                0.5f
            );

        if (isX) {
            for (float r = 0; r <= radius; r += 0.2F) {
                for (double t = 0; t < 50; t += 0.2D) {

                    final double x = r * Math.sin(t);
                    final double y = r * Math.cos(t);

                    level.sendParticles(
                        dust,
                        center.x + x,
                        center.y + 1.0D + y,
                        center.z,
                        1,
                        0, 0, 0,
                        0
                    );
                }
            }
        } else {
            for (float r = 0; r <= radius; r += 0.2F) {
                for (double t = 0; t < 50; t += 0.2D) {

                    final double z = r * Math.sin(t);
                    final double y = r * Math.cos(t);

                    level.sendParticles(
                        dust,
                        center.x,
                        center.y + 1.0D + y,
                        center.z + z,
                        1,
                        0, 0, 0,
                        0
                    );
                }
            }
        }
    }
}
