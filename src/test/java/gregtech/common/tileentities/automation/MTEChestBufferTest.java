package gregtech.common.tileentities.automation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import gregtech.api.enums.VoltageIndex;

class MTEChestBufferTest {

    @Test
    void maxUsesTheCappedUhvTransferSettings() {
        assertEquals(8, MTEChestBuffer.getTransferLimit(VoltageIndex.MAX));
        assertEquals(1, MTEChestBuffer.getTickRate(VoltageIndex.MAX));
        assertEquals(MTEChestBuffer.getTransferLimit(VoltageIndex.UHV), MTEChestBuffer.getTransferLimit(VoltageIndex.MAX));
    }

    @Test
    void preserveLowerTierParameters() {
        int[] ticks = { 400, 200, 100, 20, 4, 1, 1, 1, 1 };
        int[] stacks = { 1, 1, 1, 1, 1, 1, 2, 4, 8 };
        for (int tier = 0; tier <= VoltageIndex.UV; tier++) {
            assertEquals(ticks[tier], MTEChestBuffer.getTickRate(tier));
            assertEquals(stacks[tier], MTEChestBuffer.getTransferLimit(tier));
        }
    }
}
