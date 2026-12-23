package com.campus.market.model;

/**
 * 新旧程度：1 几乎全新，2 轻微笔记，3 正常使用，4 笔记较多，5 明显磨损。
 */
public enum WearLevel {

    LIKE_NEW(1, "几乎全新"),
    SLIGHT_MARK(2, "轻微笔记"),
    NORMAL(3, "正常使用"),
    MANY_MARK(4, "笔记较多"),
    HEAVY(5, "明显磨损");

    private final int code;
    private final String label;

    WearLevel(int code, String label) {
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
            for (WearLevel level : values()) {
                if (level.code == code) {
                    return level.label;
                }
            }
        }
        return NORMAL.label;
    }
}
