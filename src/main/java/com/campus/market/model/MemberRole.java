package com.campus.market.model;

/**
 * 会员角色：0 学生，1 管理员，2 超级管理员。
 */
public enum MemberRole {

    STUDENT(0, "学生"),
    ADMIN(1, "管理员"),
    SUPER_ADMIN(2, "超级管理员");

    private final int code;
    private final String label;

    MemberRole(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    /** 根据数字取中文名称，找不到时返回“学生” */
    public static String labelOf(Integer code) {
        if (code != null) {
            for (MemberRole role : values()) {
                if (role.code == code) {
                    return role.label;
                }
            }
        }
        return STUDENT.label;
    }
}
