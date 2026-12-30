package com.zemtsov.billing_service.cdr;

import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.stream.IntStream;

public class CdrDemo {
    private static final int QUEUE_CAPACITY = 1000;
    private static final int WORKERS_COUNT = 4;
    private static final int EVENT_COUNT = 100_000;

    static void main() {
        Map<String, Long> expectedTotal = null;
        List<String> callerIds = IntStream.rangeClosed(1, 15)
                .mapToObj(i -> String.format("+7900%07d", i))
                .toList();

        BlockingQueue<CdrEvent> queue = new ArrayBlockingQueue<>(QUEUE_CAPACITY);
        ConcurrentHashMap<String, Long> total = new ConcurrentHashMap<>();

        ExecutorService consumerPool = Executors.newFixedThreadPool(WORKERS_COUNT);
        for (int i = 0; i < WORKERS_COUNT; i++) {
            consumerPool.submit(new CdrConsumer(queue, total));
        }

        ExecutorService producerPool = Executors.newSingleThreadExecutor();
        Future<Map<String, Long>> future = producerPool.submit(new CdrProducer(queue, EVENT_COUNT, WORKERS_COUNT, callerIds));

        try {
            expectedTotal = future.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
        producerPool.shutdown();

        consumerPool.shutdown();

        boolean isFinished = false;
        try {
            isFinished = consumerPool.awaitTermination(1, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        if (!isFinished) {
            consumerPool.shutdownNow();
        }

        boolean isMatch = expectedTotal.equals(total);
        System.out.println(isMatch);
        System.out.println(expectedTotal);
        System.out.println(total);

    }
}
