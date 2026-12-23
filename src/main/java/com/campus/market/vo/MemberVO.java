package com.campus.market.vo;

import java.time.LocalDateTime;

/**
 * 返回给前端的会员信息（不含密码与盐）。
 */
public class MemberVO {

    private Long id;
    private String loginName;
    private String displayName;
    private String mobile;
    private String campusArea;
    private String avatarPath;
    private Integer role;
    private String roleLabel;
    private Integer creditPoints;
    private Integer accountState;
    private String accountStateLabel;
    private LocalDateTime joinTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLoginName() { return loginName; }
    public void setLoginName(String loginName) { this.loginName = loginName; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getCampusArea() { return campusArea; }
    public void setCampusArea(String campusArea) { this.campusArea = campusArea; }

    public String getAvatarPath() { return avatarPath; }
    public void setAvatarPath(String avatarPath) { this.avatarPath = avatarPath; }

    public Integer getRole() { return role; }
    public void setRole(Integer role) { this.role = role; }

    public String getRoleLabel() { return roleLabel; }
    public void setRoleLabel(String roleLabel) { this.roleLabel = roleLabel; }

    public Integer getCreditPoints() { return creditPoints; }
    public void setCreditPoints(Integer creditPoints) { this.creditPoints = creditPoints; }

    public Integer getAccountState() { return accountState; }
    public void setAccountState(Integer accountState) { this.accountState = accountState; }

    public String getAccountStateLabel() { return accountStateLabel; }
    public void setAccountStateLabel(String accountStateLabel) { this.accountStateLabel = accountStateLabel; }

    public LocalDateTime getJoinTime() { return joinTime; }
    public void setJoinTime(LocalDateTime joinTime) { this.joinTime = joinTime; }
}
