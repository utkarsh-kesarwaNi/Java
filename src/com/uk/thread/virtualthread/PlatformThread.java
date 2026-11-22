package com.uk.thread.virtualthread;

public class PlatformThread {

    private static void handleRequests() {
        System.out.println("starting the thread: " + Thread.currentThread());
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println("terminating the thread: " + Thread.currentThread());
    }

    static void main() {
        for(int i=0; i<=5000; i++) {
            new Thread(PlatformThread::handleRequests).start();
        }
    }
}
