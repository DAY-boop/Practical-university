package com.campus.market.service;

import com.campus.market.common.BizException;
import com.campus.market.config.DataSourceManager;
import com.campus.market.config.SchemaExecutor;
import com.campus.market.config.SeedData;
import com.campus.market.dao.MemberDao;
import com.campus.market.dao.TextbookDao;
import com.campus.market.dto.LoginForm;
import com.campus.market.dto.OrderForm;
import com.campus.market.dto.RegisterForm;
import com.campus.market.dto.ReviewForm;
import com.campus.market.model.Member;
import com.campus.market.model.OrderState;
import com.campus.market.model.ShelfState;
import com.campus.market.model.Textbook;
import com.campus.market.vo.OrderVO;
import com.campus.market.vo.TextbookVO;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 交易主流程测试：注册 -> 下单 -> 付款 -> 交付 -> 确认收货 -> 评价，以及取消订单退回库存。
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TradeFlowTest {

    private static final MemberService memberService = new MemberService();
    private static final OrderService orderService = new OrderService();
    private static final ReviewService reviewService = new ReviewService();
    private static final MemberDao memberDao = new MemberDao();
    private static final TextbookDao textbookDao = new TextbookDao();

    private static Member seller;
    private static Member buyer;
    private static long firstBookId;
    private static long secondBookId;
    private static long orderId;

    @BeforeAll
    static void prepare() {
        DataSourceManager.init();
        SchemaExecutor.execute("db/schema.sql");
        SeedData.run();

        seller = memberDao.findByLoginName("student");
        assertNotNull(seller, "演示学生账号应该已经初始化");

        buyer = memberService.register(buildRegister());
        assertTrue(buyer.getId() > 0);

        List<TextbookVO> books = textbookDao.pageByOwner(seller.getId(), 0, 5);
        assertTrue(books.size() >= 2, "演示数据里应该至少有两本教材");
        firstBookId = books.get(0).getId();
        secondBookId = books.get(1).getId();
    }

    private static RegisterForm buildRegister() {
        RegisterForm form = new RegisterForm();
        form.setLoginName("buyer" + System.currentTimeMillis() % 100000);
        form.setPassword("123456");
        form.setDisplayName("测试买家");
        form.setMobile("13900000000");
        form.setCampusArea("东校区");
        return form;
    }

    @Test
    @Order(1)
    void 注册后可以用相同密码登录() {
        LoginForm login = new LoginForm();
        login.setLoginName(buyer.getLoginName());
        login.setPassword("123456");
        Member member = memberService.login(login);
        assertEquals(buyer.getId(), member.getId());
    }

    @Test
    @Order(2)
    void 密码错误时登录失败() {
        LoginForm login = new LoginForm();
        login.setLoginName(buyer.getLoginName());
        login.setPassword("wrong-password");
        assertThrows(BizException.class, () -> memberService.login(login));
    }

    @Test
    @Order(3)
    void 下单会扣减库存并生成待付款订单() {
        Textbook before = textbookDao.findById(firstBookId);
        OrderVO order = orderService.create(buyer, buildOrder(firstBookId));
        orderId = order.getId();

        assertEquals(OrderState.UNPAID.getCode(), order.getOrderState());
        assertEquals(1, order.getLines().size());

        Textbook after = textbookDao.findById(firstBookId);
        assertEquals(before.getInventory() - 1, after.getInventory());
        if (after.getInventory() == 0) {
            assertEquals(ShelfState.SOLD_OUT.getCode(), after.getShelfState());
        }
    }

    @Test
    @Order(4)
    void 付款交付确认之后订单完成并且可以评价() {
        orderService.pay(buyer, orderId);
        orderService.handover(seller, orderId);
        orderService.finish(buyer, orderId);

        OrderVO order = orderService.detail(buyer, orderId);
        assertEquals(OrderState.FINISHED.getCode(), order.getOrderState());
        assertNotNull(order.getPayTime());
        assertNotNull(order.getFinishTime());

        ReviewForm review = new ReviewForm();
        review.setOrderId(orderId);
        review.setStarLevel(5);
        review.setReviewText("书很新，交易顺利");
        reviewService.create(buyer, review);

        assertTrue(orderService.detail(buyer, orderId).getReviewed());
        assertThrows(BizException.class, () -> reviewService.create(buyer, review));
    }

    @Test
    @Order(5)
    void 取消订单会把库存加回去() {
        Textbook before = textbookDao.findById(secondBookId);
        OrderVO order = orderService.create(buyer, buildOrder(secondBookId));
        assertEquals(before.getInventory() - 1, textbookDao.findById(secondBookId).getInventory());

        orderService.cancel(buyer, order.getId(), "临时有事");

        OrderVO canceled = orderService.detail(buyer, order.getId());
        assertEquals(OrderState.CANCELED.getCode(), canceled.getOrderState());
        assertEquals(before.getInventory(), textbookDao.findById(secondBookId).getInventory());
    }

    @Test
    @Order(6)
    void 缺少联系方式不能下单() {
        OrderForm form = buildOrder(secondBookId);
        form.setContactInfo("");
        assertThrows(BizException.class, () -> orderService.create(buyer, form));
    }

    private static OrderForm buildOrder(long textbookId) {
        OrderForm form = new OrderForm();
        form.setTextbookId(textbookId);
        form.setQuantity(1);
        form.setMeetSpot("图书馆一楼");
        form.setContactInfo("13900000000");
        form.setBuyerNote("周三下午见");
        return form;
    }
}
