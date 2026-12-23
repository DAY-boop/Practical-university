package com.campus.market.service;

import com.campus.market.common.BizException;
import com.campus.market.common.ErrorCode;
import com.campus.market.common.PageData;
import com.campus.market.dao.MemberDao;
import com.campus.market.dao.OrderDao;
import com.campus.market.dao.TextbookDao;
import com.campus.market.dao.WishDao;
import com.campus.market.model.Member;
import com.campus.market.model.MemberRole;
import com.campus.market.model.ShelfState;
import com.campus.market.vo.MemberVO;
import com.campus.market.vo.OrderVO;
import com.campus.market.vo.OverviewVO;
import com.campus.market.vo.TextbookVO;

import java.util.ArrayList;
import java.util.List;

/**
 * 后台管理的业务逻辑。
 */
public class AdminService {

    private final MemberDao memberDao = new MemberDao();
    private final TextbookDao textbookDao = new TextbookDao();
    private final OrderDao orderDao = new OrderDao();
    private final WishDao wishDao = new WishDao();

    /** 后台首页统计 */
    public OverviewVO overview() {
        OverviewVO vo = new OverviewVO();
        vo.setMemberCount(memberDao.countAll());
        vo.setTextbookCount(textbookDao.countAll());
        vo.setOnSaleCount(textbookDao.countByShelfState(ShelfState.ON_SALE.getCode()));
        vo.setOrderCount(orderDao.countAll());
        vo.setFinishedOrderCount(orderDao.countByState(3));
        vo.setWishCount(wishDao.countAll());
        vo.setTodayOrderCount(orderDao.countToday());
        vo.setTurnover(orderDao.sumFinishedAmount());
        return vo;
    }

    /** 会员列表 */
    public PageData<MemberVO> members(String keyword, int page, int size) {
        int pageNo = page < 1 ? 1 : page;
        int pageSize = size < 1 || size > 60 ? 10 : size;
        int offset = (pageNo - 1) * pageSize;
        long total = memberDao.count(keyword);
        List<Member> members = memberDao.page(keyword, offset, pageSize);
        List<MemberVO> records = new ArrayList<>();
        for (Member member : members) {
            records.add(toVo(member));
        }
        return PageData.of(pageNo, pageSize, total, records);
    }

    /** 封禁 / 解封 */
    public void changeMemberState(Member operator, long memberId, Integer accountState) {
        if (accountState == null || (accountState != 0 && accountState != 1)) {
            throw new BizException("账号状态只能是 0 封禁或 1 正常");
        }
        Member target = requireMember(memberId);
        checkCanManage(operator, target);
        memberDao.updateAccountState(memberId, accountState);
    }

    /** 设置角色：只有超级管理员可以调用 */
    public void changeMemberRole(Member operator, long memberId, Integer role) {
        if (role == null || (role != MemberRole.STUDENT.getCode() && role != MemberRole.ADMIN.getCode())) {
            throw new BizException("只能设置为 0 学生或 1 管理员");
        }
        Member target = requireMember(memberId);
        if (target.getId().equals(operator.getId())) {
            throw new BizException("不能修改自己的角色");
        }
        if (target.isSuperManager()) {
            throw new BizException("超级管理员的角色不能修改");
        }
        memberDao.updateRole(memberId, role);
    }

    /** 后台教材列表 */
    public PageData<TextbookVO> textbooks(String keyword, Integer shelfState, int page, int size) {
        int pageNo = page < 1 ? 1 : page;
        int pageSize = size < 1 || size > 60 ? 10 : size;
        int offset = (pageNo - 1) * pageSize;
        long total = textbookDao.countForAdmin(keyword, shelfState);
        List<TextbookVO> records = textbookDao.pageForAdmin(keyword, shelfState, offset, pageSize);
        return PageData.of(pageNo, pageSize, total, records);
    }

    /** 后台订单列表 */
    public PageData<OrderVO> trades(String keyword, Integer orderState, int page, int size) {
        int pageNo = page < 1 ? 1 : page;
        int pageSize = size < 1 || size > 60 ? 10 : size;
        int offset = (pageNo - 1) * pageSize;
        long total = orderDao.countForAdmin(keyword, orderState);
        List<OrderVO> records = orderDao.pageForAdmin(keyword, orderState, offset, pageSize);
        return PageData.of(pageNo, pageSize, total, records);
    }

    private Member requireMember(long id) {
        Member member = memberDao.findById(id);
        if (member == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "会员不存在");
        }
        return member;
    }

    /** 普通管理员不能动管理员，任何管理员都不能封禁自己 */
    private void checkCanManage(Member operator, Member target) {
        if (target.getId().equals(operator.getId())) {
            throw new BizException("不能封禁自己的账号");
        }
        if (!operator.isSuperManager() && target.isManager()) {
            throw new BizException(ErrorCode.FORBIDDEN, "只有超级管理员可以管理管理员账号");
        }
        if (target.isSuperManager()) {
            throw new BizException(ErrorCode.FORBIDDEN, "超级管理员账号不能被操作");
        }
    }

    private MemberVO toVo(Member member) {
        MemberVO vo = new MemberVO();
        vo.setId(member.getId());
        vo.setLoginName(member.getLoginName());
        vo.setDisplayName(member.getDisplayName());
        vo.setMobile(member.getMobile());
        vo.setCampusArea(member.getCampusArea());
        vo.setAvatarPath(member.getAvatarPath());
        vo.setRole(member.getMemberRole());
        vo.setRoleLabel(MemberRole.labelOf(member.getMemberRole()));
        vo.setCreditPoints(member.getCreditPoints());
        vo.setAccountState(member.getAccountState());
        vo.setAccountStateLabel(member.getAccountState() != null && member.getAccountState() == 1 ? "正常" : "已封禁");
        vo.setJoinTime(member.getJoinTime());
        return vo;
    }
}
