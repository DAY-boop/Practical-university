package com.campus.market.service;

import com.campus.market.common.BizException;
import com.campus.market.common.ErrorCode;
import com.campus.market.common.PasswordTool;
import com.campus.market.dao.MemberDao;
import com.campus.market.dto.LoginForm;
import com.campus.market.dto.PasswordForm;
import com.campus.market.dto.ProfileForm;
import com.campus.market.dto.RegisterForm;
import com.campus.market.model.Member;
import com.campus.market.model.MemberRole;
import com.campus.market.vo.MemberVO;

import java.time.LocalDateTime;

/**
 * 会员相关的业务逻辑：注册、登录、资料修改、密码修改。
 */
public class MemberService {

    private final MemberDao memberDao = new MemberDao();

    /** 注册：校验 -> 生成盐和摘要 -> 写入数据库 */
    public Member register(RegisterForm form) {
        String loginName = trim(form.getLoginName());
        String password = form.getPassword();
        String displayName = trim(form.getDisplayName());

        if (loginName.length() < 4 || loginName.length() > 20) {
            throw new BizException("登录账号需要 4 到 20 个字符");
        }
        if (!loginName.matches("[A-Za-z0-9_]+")) {
            throw new BizException("登录账号只能包含字母、数字和下划线");
        }
        if (password == null || password.length() < 6 || password.length() > 20) {
            throw new BizException("密码长度需要在 6 到 20 位之间");
        }
        if (displayName.isEmpty()) {
            throw new BizException("请填写昵称");
        }
        if (memberDao.existsLoginName(loginName)) {
            throw new BizException(ErrorCode.CONFLICT, "该账号已被注册，请换一个");
        }

        Member member = new Member();
        String salt = PasswordTool.newSalt();
        member.setLoginName(loginName);
        member.setSecretSalt(salt);
        member.setSecretHash(PasswordTool.digest(password, salt));
        member.setDisplayName(displayName);
        member.setMobile(trim(form.getMobile()));
        member.setCampusArea(trim(form.getCampusArea()));
        member.setMemberRole(MemberRole.STUDENT.getCode());
        member.setCreditPoints(100);
        member.setAccountState(1);
        member.setJoinTime(LocalDateTime.now());
        member.setUpdateTime(LocalDateTime.now());

        long id = memberDao.insert(member);
        return memberDao.findById(id);
    }

    /** 登录：账号密码校验通过后返回会员对象 */
    public Member login(LoginForm form) {
        String loginName = trim(form.getLoginName());
        String password = form.getPassword();
        if (loginName.isEmpty() || password == null || password.isEmpty()) {
            throw new BizException("请输入账号和密码");
        }
        Member member = memberDao.findByLoginName(loginName);
        if (member == null || !PasswordTool.matches(password, member.getSecretSalt(), member.getSecretHash())) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "账号或密码不正确");
        }
        if (member.getAccountState() != null && member.getAccountState() == 0) {
            throw new BizException(ErrorCode.FORBIDDEN, "该账号已被封禁，请联系管理员");
        }
        return member;
    }

    /** 修改资料，返回最新的会员信息 */
    public Member updateProfile(Member current, ProfileForm form) {
        String displayName = trim(form.getDisplayName());
        if (displayName.isEmpty()) {
            throw new BizException("昵称不能为空");
        }
        String avatar = form.getAvatarPath() == null ? current.getAvatarPath() : trim(form.getAvatarPath());
        memberDao.updateProfile(current.getId(), displayName, trim(form.getMobile()),
                trim(form.getCampusArea()), avatar);
        return memberDao.findById(current.getId());
    }

    /** 修改密码 */
    public void changePassword(Member current, PasswordForm form) {
        if (!PasswordTool.matches(form.getOldPassword(), current.getSecretSalt(), current.getSecretHash())) {
            throw new BizException("原密码不正确");
        }
        String newPassword = form.getNewPassword();
        if (newPassword == null || newPassword.length() < 6 || newPassword.length() > 20) {
            throw new BizException("新密码长度需要在 6 到 20 位之间");
        }
        String salt = PasswordTool.newSalt();
        memberDao.updateSecret(current.getId(), PasswordTool.digest(newPassword, salt), salt);
    }

    public Member findById(long id) {
        return memberDao.findById(id);
    }

    /** 实体转成返回给前端的对象 */
    public MemberVO toVo(Member member) {
        if (member == null) {
            return null;
        }
        MemberVO vo = new MemberVO();
        vo.setId(member.getId());
        vo.setLoginName(member.getLoginName());
        vo.setDisplayName(member.getDisplayName());
        vo.setMobile(member.getMobile());
        vo.setCampusArea(member.getCampusArea());
        vo.setAvatarPath(member.getAvatarPath());
        vo.setRole(member.getMemberRole());
        vo.setRoleLabel(MemberRole.labelOf(member.getMemberRole()));
        vo.setCreditPoints(member.getCreditPoints());
        vo.setAccountState(member.getAccountState());
        vo.setAccountStateLabel(member.getAccountState() != null && member.getAccountState() == 1 ? "正常" : "已封禁");
        vo.setJoinTime(member.getJoinTime());
        return vo;
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
