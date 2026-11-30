package gregtech.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import org.junit.jupiter.api.Test;

import gregtech.api.util.GTOreDictUnificator;

class GTUnificationConcurrencyTest {

    @Test
    @SuppressWarnings("unchecked")
    void parallelColdLookupsReturnCompleteAlternatives() throws Exception {
        var field = GTOreDictUnificator.class.getDeclaredField("sUnificationTable");
        field.setAccessible(true);
        Map<ItemStack, List<ItemStack>> cache = (Map<ItemStack, List<ItemStack>>) field.get(null);
        GTOreDictUnificator.getNonUnifiedStacks(new ItemStack(Items.apple));
        List<ItemStack> queries = new ArrayList<>(cache.keySet());
        assertFalse(queries.isEmpty(), "The loaded registry must provide unification alternatives for this test");
        List<Integer> expected = queries.stream()
            .map(
                stack -> cache.get(stack)
                    .size() + 1)
            .toList();
        var executor = Executors.newFixedThreadPool(8);
        try {
            for (int round = 0; round < 10; round++) {
                cache.clear();
                CountDownLatch start = new CountDownLatch(1);
                List<Future<?>> workers = new ArrayList<>();
                for (int worker = 0; worker < 8; worker++) workers.add(executor.submit(() -> {
                    start.await();
                    for (int i = 0; i < queries.size(); i++) assertEquals(
                        expected.get(i)
                            .intValue(),
                        GTOreDictUnificator.getNonUnifiedStacks(queries.get(i))
                            .size(),
                        "Parallel NEI lookup observed an incomplete unification table");
                    return null;
                }));
                start.countDown();
                for (Future<?> worker : workers) worker.get(20, TimeUnit.SECONDS);
            }
        } finally {
            executor.shutdownNow();
            executor.awaitTermination(20, TimeUnit.SECONDS);
            cache.clear();
            GTOreDictUnificator.getNonUnifiedStacks(new ItemStack(Items.apple));
        }
    }
}
