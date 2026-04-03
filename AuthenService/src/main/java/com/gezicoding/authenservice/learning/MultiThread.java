package com.gezicoding.authenservice.learning;

public class MultiThread {

    private static boolean ready = false;
    private static int number = 0;

    private static class InnerMultiThread extends Thread {
        @Override
        public void run() {
            System.out.println("InnerMultiThread run");
            while (!ready) {
                Thread.yield();
            }
            System.out.println(number);
        }
        
    }
    public static void main(String[] args) throws InterruptedException {
        Thread thread = new InnerMultiThread();
        thread.start();
        number = 42;
        // Thread.sleep(500);
        ready = true;
        thread.join();
    }
}
