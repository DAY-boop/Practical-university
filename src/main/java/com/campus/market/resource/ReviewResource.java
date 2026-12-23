package com.campus.market.resource;

import com.campus.market.common.Result;
import com.campus.market.config.CurrentUser;
import com.campus.market.dto.ReviewForm;
import com.campus.market.model.Member;
import com.campus.market.service.ReviewService;
import com.campus.market.vo.ReviewVO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

/**
 * 评价接口。
 */
@Path("/reviews")
@Produces(MediaType.APPLICATION_JSON)
public class ReviewResource {

    private final ReviewService reviewService = new ReviewService();

    /** 某本教材的评价，游客可看 */
    @GET
    public Result<List<ReviewVO>> listByBook(@QueryParam("textbookId") Long textbookId) {
        if (textbookId == null) {
            return Result.ok(List.of());
        }
        return Result.ok(reviewService.listByTextbook(textbookId));
    }

    /** 我写过的评价 */
    @GET
    @Path("/mine")
    public Result<List<ReviewVO>> mine(@Context HttpServletRequest request) {
        Member current = CurrentUser.require(request);
        return Result.ok(reviewService.listMine(current.getId()));
    }

    /** 提交评价 */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Result<Void> create(ReviewForm form, @Context HttpServletRequest request) {
        Member current = CurrentUser.require(request);
        reviewService.create(current, form);
        return Result.ok();
    }
}
