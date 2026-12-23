package com.campus.market.scheduler;

import com.campus.market.service.OrderService;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 超时关单任务。
 * 每隔 1 分钟扫描一次，把超过 30 分钟还没付款的订单自动取消并退回库存。
 */
public final class TradeExpiryTask {

    /** 未付款超时时间（分钟） */
    private static final int TIMEOUT_MINUTES = 30;

    private static ScheduledExecutorService executor;

    private TradeExpiryTask() {
    }

    public static synchronized void start() {
        if (executor != null) {
            return;
        }
        executor = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "trade-expiry-task");
            thread.setDaemon(true);
            return thread;
        });
        executor.scheduleAtFixedRate(() -> {
            try {
                int count = new OrderService().cancelTimeoutOrders(TIMEOUT_MINUTES);
                if (count > 0) {
                    System.out.println("[校园书市] 已自动取消超时未付款订单 " + count + " 笔");
                }
            } catch (Exception e) {
                System.out.println("[校园书市] 关单任务执行出错：" + e.getMessage());
            }
        }, 1, 1, TimeUnit.MINUTES);
    }

    public static synchronized void stop() {
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
    }
}
