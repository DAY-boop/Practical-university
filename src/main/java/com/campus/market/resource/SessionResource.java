package com.campus.market.resource;

import com.campus.market.common.Result;
import com.campus.market.config.CurrentUser;
import com.campus.market.dto.LoginForm;
import com.campus.market.dto.PasswordForm;
import com.campus.market.dto.ProfileForm;
import com.campus.market.dto.RegisterForm;
import com.campus.market.model.Member;
import com.campus.market.service.MemberService;
import com.campus.market.vo.MemberVO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

/**
 * 登录、注册、退出、当前用户、资料与密码。
 */
@Path("/session")
@Produces(MediaType.APPLICATION_JSON)
public class SessionResource {

    private final MemberService memberService = new MemberService();

    @POST
    @Path("/register")
    @Consumes(MediaType.APPLICATION_JSON)
    public Result<MemberVO> register(RegisterForm form, @Context HttpServletRequest request) {
        Member member = memberService.register(form);
        CurrentUser.store(request, member);
        return Result.ok(memberService.toVo(member));
    }

    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    public Result<MemberVO> login(LoginForm form, @Context HttpServletRequest request) {
        Member member = memberService.login(form);
        CurrentUser.store(request, member);
        return Result.ok(memberService.toVo(member));
    }

    @POST
    @Path("/logout")
    public Result<Void> logout(@Context HttpServletRequest request) {
        CurrentUser.clear(request);
        return Result.ok();
    }

    /** 当前登录用户，未登录时 data 为 null */
    @GET
    @Path("/current")
    public Result<MemberVO> current(@Context HttpServletRequest request) {
        Member member = CurrentUser.find(request);
        return Result.ok(memberService.toVo(member));
    }

    @PUT
    @Path("/profile")
    @Consumes(MediaType.APPLICATION_JSON)
    public Result<MemberVO> updateProfile(ProfileForm form, @Context HttpServletRequest request) {
        Member current = CurrentUser.require(request);
        Member updated = memberService.updateProfile(current, form);
        CurrentUser.store(request, updated);
        return Result.ok(memberService.toVo(updated));
    }

    @PUT
    @Path("/password")
    @Consumes(MediaType.APPLICATION_JSON)
    public Result<Void> changePassword(PasswordForm form, @Context HttpServletRequest request) {
        Member current = CurrentUser.require(request);
        memberService.changePassword(current, form);
        return Result.ok();
    }
}
