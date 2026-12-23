package com.campus.market.resource;

import com.campus.market.common.PageData;
import com.campus.market.common.Result;
import com.campus.market.config.CurrentUser;
import com.campus.market.dto.WishForm;
import com.campus.market.dto.WishStateForm;
import com.campus.market.model.Member;
import com.campus.market.service.WishService;
import com.campus.market.vo.WishVO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

/**
 * 求购信息接口。
 */
@Path("/wishes")
@Produces(MediaType.APPLICATION_JSON)
public class WishResource {

    private final WishService wishService = new WishService();

    /** 求购广场，游客可看但不能看联系方式 */
    @GET
    public Result<PageData<WishVO>> page(@QueryParam("keyword") String keyword,
                                         @QueryParam("page") Integer page,
                                         @QueryParam("size") Integer size,
                                         @Context HttpServletRequest request) {
        boolean loggedIn = CurrentUser.find(request) != null;
        return Result.ok(wishService.page(keyword, page == null ? 1 : page,
                size == null ? 10 : size, loggedIn));
    }

    @GET
    @Path("/mine")
    public Result<PageData<WishVO>> mine(@QueryParam("page") Integer page,
                                         @QueryParam("size") Integer size,
                                         @Context HttpServletRequest request) {
        Member current = CurrentUser.require(request);
        return Result.ok(wishService.mine(current.getId(), page == null ? 1 : page,
                size == null ? 10 : size));
    }

    @GET
    @Path("/{id}")
    public Result<WishVO> detail(@PathParam("id") long id, @Context HttpServletRequest request) {
        Member current = CurrentUser.find(request);
        WishVO vo = wishService.detail(id);
        if (current == null) {
            vo.setContactInfo(null);
        }
        return Result.ok(vo);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Result<WishVO> create(WishForm form, @Context HttpServletRequest request) {
        Member current = CurrentUser.require(request);
        return Result.ok(wishService.create(current, form));
    }

    @PUT
    @Path("/{id}/state")
    @Consumes(MediaType.APPLICATION_JSON)
    public Result<Void> changeState(@PathParam("id") long id, WishStateForm form,
                                    @Context HttpServletRequest request) {
        Member current = CurrentUser.require(request);
        wishService.changeState(current, id, form.getWishState());
        return Result.ok();
    }
}
