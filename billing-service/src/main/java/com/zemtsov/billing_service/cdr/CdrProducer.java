package com.zemtsov.billing_service.cdr;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.ThreadLocalRandom;

public class CdrProducer implements Callable<Map<String, Long>> {

    private final BlockingQueue<CdrEvent> queue;
    private final int eventCount;
    private final int workersCount;
    private final List<String> callerIds;

    public CdrProducer(BlockingQueue<CdrEvent> events,
                       int eventCount,
                       int workersCount,
                       List<String> callerIds) {
        this.queue = events;
        this.eventCount = eventCount;
        this.workersCount = workersCount;
        this.callerIds = List.copyOf(callerIds);
    }

    @Override
    public Map<String, Long> call() throws InterruptedException {
        Map<String, Long> expectedTotals = new HashMap<>();
        ThreadLocalRandom random = ThreadLocalRandom.current();

        for (int i = 0; i < eventCount; i++) {
            String callerId = callerIds.get(random.nextInt(callerIds.size()));
            long duration = random.nextLong(1, 600);

            expectedTotals.merge(callerId, duration, Long::sum);

            queue.put(new CdrEvent(callerId, duration));
        }

        for (int i = 0; i < workersCount; i++) {
            queue.put(CdrEvent.POISON_PILL);
        }

        return expectedTotals;
    }
}
