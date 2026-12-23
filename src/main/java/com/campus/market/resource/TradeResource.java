package com.campus.market.resource;

import com.campus.market.common.PageData;
import com.campus.market.common.Result;
import com.campus.market.config.CurrentUser;
import com.campus.market.dto.CancelForm;
import com.campus.market.dto.OrderForm;
import com.campus.market.model.Member;
import com.campus.market.service.OrderService;
import com.campus.market.vo.OrderVO;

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
 * 交易订单接口。
 */
@Path("/trades")
@Produces(MediaType.APPLICATION_JSON)
public class TradeResource {

    private final OrderService orderService = new OrderService();

    /** 我的订单，role=buyer 我买到的，role=seller 我卖出的 */
    @GET
    public Result<PageData<OrderVO>> list(@QueryParam("role") String role,
                                          @QueryParam("page") Integer page,
                                          @QueryParam("size") Integer size,
                                          @Context HttpServletRequest request) {
        Member current = CurrentUser.require(request);
        return Result.ok(orderService.list(current, role,
                page == null ? 1 : page, size == null ? 10 : size));
    }

    /** 下单 */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Result<OrderVO> create(OrderForm form, @Context HttpServletRequest request) {
        Member current = CurrentUser.require(request);
        return Result.ok(orderService.create(current, form));
    }

    @GET
    @Path("/{id}")
    public Result<OrderVO> detail(@PathParam("id") long id, @Context HttpServletRequest request) {
        Member current = CurrentUser.require(request);
        return Result.ok(orderService.detail(current, id));
    }

    @PUT
    @Path("/{id}/pay")
    public Result<Void> pay(@PathParam("id") long id, @Context HttpServletRequest request) {
        Member current = CurrentUser.require(request);
        orderService.pay(current, id);
        return Result.ok();
    }

    @PUT
    @Path("/{id}/handover")
    public Result<Void> handover(@PathParam("id") long id, @Context HttpServletRequest request) {
        Member current = CurrentUser.require(request);
        orderService.handover(current, id);
        return Result.ok();
    }

    @PUT
    @Path("/{id}/finish")
    public Result<Void> finish(@PathParam("id") long id, @Context HttpServletRequest request) {
        Member current = CurrentUser.require(request);
        orderService.finish(current, id);
        return Result.ok();
    }

    @PUT
    @Path("/{id}/cancel")
    @Consumes(MediaType.APPLICATION_JSON)
    public Result<Void> cancel(@PathParam("id") long id, CancelForm form,
                               @Context HttpServletRequest request) {
        Member current = CurrentUser.require(request);
        orderService.cancel(current, id, form == null ? null : form.getVoidReason());
        return Result.ok();
    }
}
