package com.zemtsov.billing_service.cdr;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;

public class CdrConsumer implements Runnable {
    private final BlockingQueue<CdrEvent> queue;
    private final ConcurrentHashMap<String, Long> totals;

    public CdrConsumer(BlockingQueue<CdrEvent> queue, ConcurrentHashMap<String, Long> totals) {
        this.queue = queue;
        this.totals = totals;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                CdrEvent event = queue.take();
                if (event == CdrEvent.POISON_PILL) {
                    break;
                }
                totals.merge(event.callerId(), event.duration(), Long::sum);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
