package com.campus.market.config;

import com.campus.market.common.BizException;
import com.campus.market.common.ErrorCode;
import com.campus.market.model.Member;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * 当前登录会员的工具类。
 * 登录成功后会把 Member 对象放进 Session，业务代码通过这里取。
 */
public final class CurrentUser {

    /** Session 中保存登录会员的键名 */
    public static final String SESSION_KEY = "currentMember";

    private CurrentUser() {
    }

    /** 取当前登录会员，未登录返回 null */
    public static Member find(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        return (Member) session.getAttribute(SESSION_KEY);
    }

    /** 取当前登录会员，未登录直接抛 401 */
    public static Member require(HttpServletRequest request) {
        Member member = find(request);
        if (member == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "请先登录后再操作");
        }
        return member;
    }

    /** 取当前登录的管理员，普通学生调用会抛 403 */
    public static Member requireManager(HttpServletRequest request) {
        Member member = require(request);
        if (!member.isManager()) {
            throw new BizException(ErrorCode.FORBIDDEN, "只有管理员才能访问该功能");
        }
        return member;
    }

    /** 取当前登录的超级管理员 */
    public static Member requireSuperManager(HttpServletRequest request) {
        Member member = require(request);
        if (!member.isSuperManager()) {
            throw new BizException(ErrorCode.FORBIDDEN, "只有超级管理员才能执行该操作");
        }
        return member;
    }

    /** 登录成功后写入 Session */
    public static void store(HttpServletRequest request, Member member) {
        HttpSession session = request.getSession(true);
        session.setAttribute(SESSION_KEY, member);
    }

    /** 退出登录 */
    public static void clear(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(SESSION_KEY);
        }
    }
}
