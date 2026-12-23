package com.campus.market.dao;

import com.campus.market.model.Member;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * 会员表的数据访问类。
 */
public class MemberDao extends BaseDao {

    private static final String COLUMNS = "id, login_name, secret_hash, secret_salt, display_name, mobile,"
            + " campus_area, avatar_path, member_role, credit_points, account_state, join_time, update_time";

    public Member findById(long id) {
        String sql = "SELECT " + COLUMNS + " FROM member WHERE id = ?";
        return queryOne(sql, this::mapMember, id);
    }

    public Member findByLoginName(String loginName) {
        String sql = "SELECT " + COLUMNS + " FROM member WHERE login_name = ?";
        return queryOne(sql, this::mapMember, loginName);
    }

    public boolean existsLoginName(String loginName) {
        return queryCount("SELECT COUNT(*) FROM member WHERE login_name = ?", loginName) > 0;
    }

    public long insert(Member member) {
        String sql = "INSERT INTO member (login_name, secret_hash, secret_salt, display_name, mobile,"
                + " campus_area, avatar_path, member_role, credit_points, account_state, join_time, update_time)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        return insertAndGetId(sql, member.getLoginName(), member.getSecretHash(), member.getSecretSalt(),
                member.getDisplayName(), member.getMobile(), member.getCampusArea(), member.getAvatarPath(),
                member.getMemberRole(), member.getCreditPoints(), member.getAccountState(),
                member.getJoinTime(), member.getUpdateTime());
    }

    public void updateProfile(long id, String displayName, String mobile, String campusArea, String avatarPath) {
        String sql = "UPDATE member SET display_name = ?, mobile = ?, campus_area = ?, avatar_path = ?,"
                + " update_time = CURRENT_TIMESTAMP WHERE id = ?";
        update(sql, displayName, mobile, campusArea, avatarPath, id);
    }

    public void updateSecret(long id, String hash, String salt) {
        String sql = "UPDATE member SET secret_hash = ?, secret_salt = ?, update_time = CURRENT_TIMESTAMP"
                + " WHERE id = ?";
        update(sql, hash, salt, id);
    }

    public void updateAccountState(long id, int state) {
        update("UPDATE member SET account_state = ? WHERE id = ?", state, id);
    }

    public void updateRole(long id, int role) {
        update("UPDATE member SET member_role = ? WHERE id = ?", role, id);
    }

    /** 后台会员列表，按注册时间倒序 */
    public List<Member> page(String keyword, int offset, int size) {
        String like = "%" + safe(keyword) + "%";
        String sql = "SELECT " + COLUMNS + " FROM member"
                + " WHERE login_name LIKE ? OR display_name LIKE ? OR mobile LIKE ?"
                + " ORDER BY id DESC LIMIT ? OFFSET ?";
        return query(sql, this::mapMember, like, like, like, size, offset);
    }

    public long count(String keyword) {
        String like = "%" + safe(keyword) + "%";
        String sql = "SELECT COUNT(*) FROM member WHERE login_name LIKE ? OR display_name LIKE ? OR mobile LIKE ?";
        return queryCount(sql, like, like, like);
    }

    public long countAll() {
        return queryCount("SELECT COUNT(*) FROM member");
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private Member mapMember(ResultSet rs) throws SQLException {
        Member member = new Member();
        member.setId(rs.getLong("id"));
        member.setLoginName(rs.getString("login_name"));
        member.setSecretHash(rs.getString("secret_hash"));
        member.setSecretSalt(rs.getString("secret_salt"));
        member.setDisplayName(rs.getString("display_name"));
        member.setMobile(rs.getString("mobile"));
        member.setCampusArea(rs.getString("campus_area"));
        member.setAvatarPath(rs.getString("avatar_path"));
        member.setMemberRole(rs.getInt("member_role"));
        member.setCreditPoints(rs.getInt("credit_points"));
        member.setAccountState(rs.getInt("account_state"));
        member.setJoinTime(readTime(rs, "join_time"));
        member.setUpdateTime(readTime(rs, "update_time"));
        return member;
    }
}
