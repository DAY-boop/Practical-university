package com.campus.market.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 订单号生成器：日期 + 6 位随机数，例如 20251223153012345678。
 */
public final class TradeNoBuilder {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private TradeNoBuilder() {
    }

    public static String next() {
        String time = LocalDateTime.now().format(FORMAT);
        int random = ThreadLocalRandom.current().nextInt(100000, 1000000);
        return time + random;
    }
}
