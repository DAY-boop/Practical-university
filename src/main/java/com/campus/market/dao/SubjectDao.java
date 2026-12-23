package com.campus.market.dao;

import com.campus.market.model.Subject;

import java.util.List;

/**
 * 学科表的数据访问类。
 */
public class SubjectDao extends BaseDao {

    public List<Subject> findAll() {
        String sql = "SELECT id, subject_name, up_id, seq_no FROM subject ORDER BY seq_no ASC, id ASC";
        return query(sql, rs -> {
            Subject subject = new Subject();
            subject.setId(rs.getLong("id"));
            subject.setSubjectName(rs.getString("subject_name"));
            subject.setUpId(rs.getLong("up_id"));
            subject.setSeqNo(rs.getInt("seq_no"));
            return subject;
        });
    }

    public Subject findById(long id) {
        String sql = "SELECT id, subject_name, up_id, seq_no FROM subject WHERE id = ?";
        return queryOne(sql, rs -> {
            Subject subject = new Subject();
            subject.setId(rs.getLong("id"));
            subject.setSubjectName(rs.getString("subject_name"));
            subject.setUpId(rs.getLong("up_id"));
            subject.setSeqNo(rs.getInt("seq_no"));
            return subject;
        }, id);
    }
}
