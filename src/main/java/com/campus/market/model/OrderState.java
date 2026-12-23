package com.campus.market.model;

/**
 * 订单状态：0 待付款，1 待交付，2 待确认，3 已完成，4 已取消。
 */
public enum OrderState {

    UNPAID(0, "待付款"),
    TO_HANDOVER(1, "待交付"),
    TO_CONFIRM(2, "待确认"),
    FINISHED(3, "已完成"),
    CANCELED(4, "已取消");

    private final int code;
    private final String label;

    OrderState(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public static String labelOf(Integer code) {
        if (code != null) {
            for (OrderState state : values()) {
                if (state.code == code) {
                    return state.label;
                }
            }
        }
        return "未知";
    }
}
