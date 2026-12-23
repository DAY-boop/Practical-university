package com.campus.market.resource;

import com.campus.market.common.PageData;
import com.campus.market.common.Result;
import com.campus.market.config.CurrentUser;
import com.campus.market.dto.MemberStateForm;
import com.campus.market.dto.ShelfForm;
import com.campus.market.model.Member;
import com.campus.market.service.AdminService;
import com.campus.market.service.TextbookService;
import com.campus.market.vo.MemberVO;
import com.campus.market.vo.OrderVO;
import com.campus.market.vo.OverviewVO;
import com.campus.market.vo.TextbookVO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

/**
 * 后台管理接口。
 * 每个方法开头都会调用 CurrentUser.requireManager(request)，普通学生访问会得到 403。
 */
@Path("/admin")
@Produces(MediaType.APPLICATION_JSON)
public class AdminResource {

    private final AdminService adminService = new AdminService();
    private final TextbookService textbookService = new TextbookService();

    @GET
    @Path("/overview")
    public Result<OverviewVO> overview(@Context HttpServletRequest request) {
        CurrentUser.requireManager(request);
        return Result.ok(adminService.overview());
    }

    @GET
    @Path("/members")
    public Result<PageData<MemberVO>> members(@QueryParam("keyword") String keyword,
                                              @QueryParam("page") Integer page,
                                              @QueryParam("size") Integer size,
                                              @Context HttpServletRequest request) {
        CurrentUser.requireManager(request);
        return Result.ok(adminService.members(keyword, page == null ? 1 : page, size == null ? 10 : size));
    }

    /** 封禁 / 解封会员 */
    @PUT
    @Path("/members/{id}/state")
    @Consumes(MediaType.APPLICATION_JSON)
    public Result<Void> changeMemberState(@PathParam("id") long id, MemberStateForm form,
                                          @Context HttpServletRequest request) {
        Member operator = CurrentUser.requireManager(request);
        adminService.changeMemberState(operator, id, form.getAccountState());
        return Result.ok();
    }

    /** 设置会员角色，仅超级管理员可用 */
    @PUT
    @Path("/members/{id}/role")
    @Consumes(MediaType.APPLICATION_JSON)
    public Result<Void> changeMemberRole(@PathParam("id") long id, MemberStateForm form,
                                         @Context HttpServletRequest request) {
        Member operator = CurrentUser.requireSuperManager(request);
        adminService.changeMemberRole(operator, id, form.getRole());
        return Result.ok();
    }

    @GET
    @Path("/textbooks")
    public Result<PageData<TextbookVO>> textbooks(@QueryParam("keyword") String keyword,
                                                  @QueryParam("shelfState") Integer shelfState,
                                                  @QueryParam("page") Integer page,
                                                  @QueryParam("size") Integer size,
                                                  @Context HttpServletRequest request) {
        CurrentUser.requireManager(request);
        return Result.ok(adminService.textbooks(keyword, shelfState,
                page == null ? 1 : page, size == null ? 10 : size));
    }

    /** 管理员强制上架 / 下架教材 */
    @PUT
    @Path("/textbooks/{id}/shelf")
    @Consumes(MediaType.APPLICATION_JSON)
    public Result<Void> changeTextbookShelf(@PathParam("id") long id, ShelfForm form,
                                            @Context HttpServletRequest request) {
        CurrentUser.requireManager(request);
        textbookService.adminChangeShelf(id, form.getShelfState());
        return Result.ok();
    }

    @GET
    @Path("/trades")
    public Result<PageData<OrderVO>> trades(@QueryParam("keyword") String keyword,
                                            @QueryParam("orderState") Integer orderState,
                                            @QueryParam("page") Integer page,
                                            @QueryParam("size") Integer size,
                                            @Context HttpServletRequest request) {
        CurrentUser.requireManager(request);
        return Result.ok(adminService.trades(keyword, orderState,
                page == null ? 1 : page, size == null ? 10 : size));
    }
}
