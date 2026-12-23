package com.campus.market.dto;

/**
 * 后台修改会员状态或角色的表单。
 * 封禁接口只用 accountState，调整角色接口只用 role。
 */
public class MemberStateForm {

    private Integer accountState;
    private Integer role;

    public Integer getAccountState() { return accountState; }
    public void setAccountState(Integer accountState) { this.accountState = accountState; }

    public Integer getRole() { return role; }
    public void setRole(Integer role) { this.role = role; }
}
