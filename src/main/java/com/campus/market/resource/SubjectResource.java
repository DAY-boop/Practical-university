package com.campus.market.resource;

import com.campus.market.common.Result;
import com.campus.market.dao.SubjectDao;
import com.campus.market.model.Subject;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

/**
 * 学科列表接口，页面上的筛选栏会用到。
 */
@Path("/subjects")
@Produces(MediaType.APPLICATION_JSON)
public class SubjectResource {

    private final SubjectDao subjectDao = new SubjectDao();

    @GET
    public Result<List<Subject>> list() {
        return Result.ok(subjectDao.findAll());
    }
}
