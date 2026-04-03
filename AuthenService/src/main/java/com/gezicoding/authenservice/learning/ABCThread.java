package com.gezicoding.authenservice.learning;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class ABCThread {

    private static ReentrantLock lock = new ReentrantLock();
    private static Condition a = lock.newCondition();   
    private static Condition b = lock.newCondition();
    private static Condition c = lock.newCondition();
    private static volatile int i = 0;
    private static int f = 0;
    
    public static void main(String[] args) throws Exception {
        Thread aThread = new Thread(() -> {
            f++;            
            lock.lock();
            try{ 
                System.out.println("A新线程进入临界");
                // i++;
                Thread.sleep(1233);
                while(i < 100) {
                    while (i % 3 != 0) {
                        System.out.println("A新线程尝试获取锁");
                        a.await();
                    }
                    System.out.println("A线程：" + i);
                    i++;
                    b.signal();
                }

            } catch(Exception e) {
                e.printStackTrace();
            }
            finally{
                lock.unlock();
            }
        });

        Thread bThread = new Thread(() -> {
            
            f++;
            lock.lock();
            try{ 
                System.out.println("B新线程进入临界");
                i++;
                while(i < 100) {
                    while (i % 3 != 1) {
                        System.out.println("Bs新线程尝试获取锁");
                        b.await();
                    }
                    System.out.println("B线程：" + i);
                    i++;
                    c.signal();
                }

            } catch(Exception e) {
                e.printStackTrace();
            }
            finally{
                lock.unlock();
            }
        });

        Thread cThread = new Thread(() -> {
            // System.out.println("新线程执行");
            f++;
            lock.lock();
            try{ 
                System.out.println("C新线程进入临界");
                i++;
                while(i < 100) {
                    while (i % 3 != 2) {
                        System.out.println("C新线程尝试获取锁");
                        c.await();
                    }
                    System.out.println("C线程：" + i);
                    i++;
                    a.signal();
                }

            } catch(Exception e) {
                e.printStackTrace();
            }
            finally{
                lock.unlock();
            }
        });

        Thread.sleep(100);
        aThread.start();
        bThread.start();
        cThread.start();
        System.out.println(i);
        Thread.sleep(100);
        System.out.println(i);
        System.out.println(f);
    }
}
