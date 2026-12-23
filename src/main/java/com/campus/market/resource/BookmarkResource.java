package com.campus.market.resource;

import com.campus.market.common.Result;
import com.campus.market.config.CurrentUser;
import com.campus.market.model.Member;
import com.campus.market.service.BookmarkService;
import com.campus.market.vo.TextbookVO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

/**
 * 收藏接口。
 */
@Path("/bookmarks")
@Produces(MediaType.APPLICATION_JSON)
public class BookmarkResource {

    private final BookmarkService bookmarkService = new BookmarkService();

    @GET
    public Result<List<TextbookVO>> list(@Context HttpServletRequest request) {
        Member current = CurrentUser.require(request);
        return Result.ok(bookmarkService.list(current.getId()));
    }

    @POST
    @Path("/{textbookId}")
    public Result<Void> add(@PathParam("textbookId") long textbookId, @Context HttpServletRequest request) {
        Member current = CurrentUser.require(request);
        bookmarkService.add(current.getId(), textbookId);
        return Result.ok();
    }

    @DELETE
    @Path("/{textbookId}")
    public Result<Void> remove(@PathParam("textbookId") long textbookId, @Context HttpServletRequest request) {
        Member current = CurrentUser.require(request);
        bookmarkService.remove(current.getId(), textbookId);
        return Result.ok();
    }
}
