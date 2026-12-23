package com.campus.market.model;

/**
 * 教材上架状态：1 在售，2 已下架，3 已售罄。
 */
public enum ShelfState {

    ON_SALE(1, "在售"),
    OFF_SHELF(2, "已下架"),
    SOLD_OUT(3, "已售罄");

    private final int code;
    private final String label;

    ShelfState(int code, String label) {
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
            for (ShelfState state : values()) {
                if (state.code == code) {
                    return state.label;
                }
            }
        }
        return "未知";
    }
}
