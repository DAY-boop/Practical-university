package com.campus.market.resource;

import com.campus.market.common.PageData;
import com.campus.market.common.Result;
import com.campus.market.config.CurrentUser;
import com.campus.market.dto.ShelfForm;
import com.campus.market.dto.TextbookForm;
import com.campus.market.model.Member;
import com.campus.market.service.TextbookService;
import com.campus.market.vo.TextbookVO;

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

import java.math.BigDecimal;

/**
 * 教材接口：浏览、详情、发布、修改、上下架。
 */
@Path("/textbooks")
@Produces(MediaType.APPLICATION_JSON)
public class TextbookResource {

    private final TextbookService textbookService = new TextbookService();

    /** 首页搜索列表，游客可访问 */
    @GET
    public Result<PageData<TextbookVO>> search(@QueryParam("keyword") String keyword,
                                               @QueryParam("subjectId") Long subjectId,
                                               @QueryParam("wearLevel") Integer wearLevel,
                                               @QueryParam("minPrice") BigDecimal minPrice,
                                               @QueryParam("maxPrice") BigDecimal maxPrice,
                                               @QueryParam("sort") String sort,
                                               @QueryParam("page") Integer page,
                                               @QueryParam("size") Integer size,
                                               @Context HttpServletRequest request) {
        Member current = CurrentUser.find(request);
        Long memberId = current == null ? null : current.getId();
        return Result.ok(textbookService.search(keyword, subjectId, wearLevel, minPrice, maxPrice, sort,
                page == null ? 1 : page, size == null ? 12 : size, memberId));
    }

    /** 我发布的教材 */
    @GET
    @Path("/mine")
    public Result<PageData<TextbookVO>> mine(@QueryParam("page") Integer page,
                                             @QueryParam("size") Integer size,
                                             @Context HttpServletRequest request) {
        Member current = CurrentUser.require(request);
        return Result.ok(textbookService.mine(current.getId(),
                page == null ? 1 : page, size == null ? 10 : size));
    }

    /** 教材详情 */
    @GET
    @Path("/{id}")
    public Result<TextbookVO> detail(@PathParam("id") long id, @Context HttpServletRequest request) {
        Member current = CurrentUser.find(request);
        Long memberId = current == null ? null : current.getId();
        return Result.ok(textbookService.detail(id, memberId));
    }

    /** 发布教材 */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Result<TextbookVO> create(TextbookForm form, @Context HttpServletRequest request) {
        Member current = CurrentUser.require(request);
        return Result.ok(textbookService.create(current, form));
    }

    /** 修改教材 */
    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Result<TextbookVO> update(@PathParam("id") long id, TextbookForm form,
                                     @Context HttpServletRequest request) {
        Member current = CurrentUser.require(request);
        return Result.ok(textbookService.update(current, id, form));
    }

    /** 上架 / 下架 */
    @PUT
    @Path("/{id}/shelf")
    @Consumes(MediaType.APPLICATION_JSON)
    public Result<Void> changeShelf(@PathParam("id") long id, ShelfForm form,
                                    @Context HttpServletRequest request) {
        Member current = CurrentUser.require(request);
        textbookService.changeShelf(current, id, form.getShelfState());
        return Result.ok();
    }
}
