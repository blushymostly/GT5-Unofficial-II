package gregtech.common;

import java.util.Random;

/** Shared deterministic lode for the small ores of one high-altitude deposit. */
public enum MountainDeposit {

    TIN(0x71A4B91L),
    COPPER(0xC099E42L);

    public static final int CHANCE_PERCENT = 1;
    private final long salt;

    MountainDeposit(long salt) {
        this.salt = salt;
    }

    @FunctionalInterface
    public interface Placer {

        void place(int x, int y, int z);
    }

    public record Component(MountainDeposit deposit, int from, int to) {

        public Component {
            if (from < 0 || from >= to || to > 100) throw new IllegalArgumentException("Invalid ore interval");
        }

        public int percent() {
            return to - from;
        }

        // Reconstruct nearby lodes without writing into unpopulated chunks. Every component
        // samples the same positions and rolls, independently of registration order.
        public void generate(long seed, int x, int z, int minY, int maxY, Placer placer) {
            Random random = new Random(0);
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    int cx = x + dx * 16;
                    int cz = z + dz * 16;
                    random.setSeed(seed ^ deposit.salt ^ (cx * 341873128712L + cz * 132897987541L));
                    if (random.nextInt(100) >= CHANCE_PERCENT) continue;
                    int ax = cx + random.nextInt(16);
                    int az = cz + random.nextInt(16);
                    int ay = minY + random.nextInt(maxY - minY);
                    int radius = 4 + random.nextInt(5);
                    double angle = random.nextDouble() * 2 * Math.PI;
                    int length = 40 + random.nextInt(21);
                    // Spherical motherlode and a tapering branch, with 30% ore density.
                    for (int px = x; px < x + 16; px++) {
                        for (int pz = z; pz < z + 16; pz++) {
                            int rx = px - ax;
                            int rz = pz - az;
                            double along = rx * Math.cos(angle) + rz * Math.sin(angle);
                            double r2 = rx * rx + rz * rz;
                            double depth = radius * radius - r2;
                            if (along > 0 && along < length) {
                                double width = 2.5 - along / length;
                                depth = Math.max(depth, width * width - (r2 - along * along));
                            }
                            if (depth < 0) continue;
                            int h = (int) Math.sqrt(depth);
                            // Position hash keeps the vein continuous across chunk borders.
                            Random cell = new Random(seed ^ deposit.salt ^ px * 73428767L ^ pz * 912931L);
                            for (int py = Math.max(minY, ay - h); py <= Math.min(maxY - 1, ay + h); py++) {
                                if (cell.nextInt(100) >= 30) continue;
                                int roll = cell.nextInt(100);
                                if (from <= roll && roll < to) placer.place(px, py, pz);
                            }
                        }
                    }
                }
            }
        }
    }
}
