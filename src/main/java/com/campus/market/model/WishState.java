package com.campus.market.model;

/**
 * 求购状态：0 求购中，1 已买到，2 已关闭。
 */
public enum WishState {

    OPEN(0, "求购中"),
    BOUGHT(1, "已买到"),
    CLOSED(2, "已关闭");

    private final int code;
    private final String label;

    WishState(int code, String label) {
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
            for (WishState state : values()) {
                if (state.code == code) {
                    return state.label;
                }
            }
        }
        return "未知";
    }
}
