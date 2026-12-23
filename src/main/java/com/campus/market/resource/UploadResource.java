package com.campus.market.resource;

import com.campus.market.common.Result;
import com.campus.market.dto.ImageForm;
import com.campus.market.service.UploadService;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * 图片上传与读取接口。
 */
@Path("/uploads")
public class UploadResource {

    private final UploadService uploadService = new UploadService();

    /** 上传图片，返回图片地址 */
    @POST
    @Path("/image")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Result<String> upload(ImageForm form) {
        return Result.ok(uploadService.saveImage(form));
    }

    /** 读取图片，返回二进制内容 */
    @GET
    @Path("/{name}")
    public Response read(@PathParam("name") String name) {
        byte[] bytes = uploadService.readImage(name);
        return Response.ok(bytes)
                .type(uploadService.contentTypeOf(name))
                .header("Cache-Control", "max-age=3600")
                .build();
    }
}
