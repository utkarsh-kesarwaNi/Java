package com.uk.thread.virtualthread;

import java.util.concurrent.CountDownLatch;

public class VirtualThread {
    private static void handleRequests() {
        System.out.println("starting the thread: " + Thread.currentThread());
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println("terminating the thread: " + Thread.currentThread());
    }

    static void main() throws InterruptedException {
        int threadCount = 5000;
        CountDownLatch countDownLatch = new CountDownLatch(threadCount);
        for(int i=1; i<=threadCount; i++) {
//            Create virtual thread
            Thread.startVirtualThread(() -> {
                handleRequests();
                countDownLatch.countDown();
            });
        }
        countDownLatch.await();
    }
}

/*
 * Virtual threads are demon threads
 */