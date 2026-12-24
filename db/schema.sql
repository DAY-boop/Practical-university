-- ============================================================
-- 校园书市（二手教材交易平台）建表脚本
-- 说明：语句全部幂等，可重复执行；不建立物理外键，
--       关联关系由业务层保证，方便后期拆表与软删除。
-- ============================================================

-- 会员表：学生与管理员共用，用 member_role 区分
-- member_role: 0 学生 / 1 管理员 / 2 超级管理员
-- account_state: 1 正常 / 0 已封禁
CREATE TABLE IF NOT EXISTS member (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    login_name   VARCHAR(32)  NOT NULL,
    secret_hash  VARCHAR(64)  NOT NULL,
    secret_salt  VARCHAR(32)  NOT NULL,
    display_name VARCHAR(32)  NOT NULL,
    mobile       VARCHAR(20),
    campus_area  VARCHAR(64),
    avatar_path  VARCHAR(255),
    member_role  TINYINT      NOT NULL DEFAULT 0,
    credit_points INT         NOT NULL DEFAULT 100,
    account_state TINYINT     NOT NULL DEFAULT 1,
    join_time    DATETIME     NOT NULL,
    update_time  DATETIME     NOT NULL,
    CONSTRAINT uk_member_login UNIQUE (login_name)
);

-- 学科表：up_id 为 0 表示一级学科，预留二级分类
CREATE TABLE IF NOT EXISTS subject (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    subject_name VARCHAR(32) NOT NULL,
    up_id        BIGINT      NOT NULL DEFAULT 0,
    seq_no       INT         NOT NULL DEFAULT 0,
    CONSTRAINT uk_subject_name UNIQUE (subject_name)
);

-- 教材表
-- shelf_state: 1 在售 / 2 已下架 / 3 已售罄
-- wear_level: 1 几乎全新 ... 5 明显磨损
CREATE TABLE IF NOT EXISTS textbook (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    owner_id     BIGINT        NOT NULL,
    subject_id   BIGINT        NOT NULL,
    book_name    VARCHAR(120)  NOT NULL,
    writer       VARCHAR(64),
    press_house  VARCHAR(64),
    isbn_code    VARCHAR(20),
    print_edition VARCHAR(32),
    course_title VARCHAR(64),
    wear_level   TINYINT       NOT NULL DEFAULT 3,
    list_price   DECIMAL(10,2),
    sale_price   DECIMAL(10,2) NOT NULL,
    inventory    INT           NOT NULL DEFAULT 1,
    cover_path   VARCHAR(255),
    intro_text   VARCHAR(2000),
    shelf_state  TINYINT       NOT NULL DEFAULT 1,
    browse_count INT           NOT NULL DEFAULT 0,
    create_time  DATETIME      NOT NULL,
    modify_time  DATETIME      NOT NULL
);

-- 交易订单表
-- order_state: 0 待付款 / 1 待交付 / 2 待确认 / 3 已完成 / 4 已取消
-- pay_time / handover_time / finish_time 均可空：未到对应环节时为 NULL，环节完成后回填
CREATE TABLE IF NOT EXISTS trade_order (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    trade_no      VARCHAR(32)   NOT NULL,
    purchaser_id  BIGINT        NOT NULL,
    owner_id      BIGINT        NOT NULL,
    amount_total  DECIMAL(10,2) NOT NULL,
    order_state   TINYINT       NOT NULL DEFAULT 0,
    meet_spot     VARCHAR(128),
    contact_info  VARCHAR(64),
    buyer_note    VARCHAR(255),
    void_reason   VARCHAR(255),
    create_time   DATETIME      NOT NULL,
    pay_time      DATETIME,
    handover_time DATETIME,
    finish_time   DATETIME,
    CONSTRAINT uk_trade_order_no UNIQUE (trade_no)
);

-- 订单明细表：保存下单时的书名与价格快照
CREATE TABLE IF NOT EXISTS order_line (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id     BIGINT        NOT NULL,
    textbook_id  BIGINT        NOT NULL,
    book_name_snap VARCHAR(120) NOT NULL,
    cover_snap   VARCHAR(255),
    price_snap   DECIMAL(10,2) NOT NULL,
    quantity     INT           NOT NULL DEFAULT 1,
    line_total   DECIMAL(10,2) NOT NULL
);

-- 教材评价表：同一订单每人只能评一次
CREATE TABLE IF NOT EXISTS book_review (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id    BIGINT        NOT NULL,
    textbook_id BIGINT        NOT NULL,
    writer_id   BIGINT        NOT NULL,
    target_id   BIGINT        NOT NULL,
    star_level  TINYINT       NOT NULL,
    review_text VARCHAR(1000),
    create_time DATETIME      NOT NULL,
    CONSTRAINT uk_review_order_writer UNIQUE (order_id, writer_id)
);

-- 收藏表
CREATE TABLE IF NOT EXISTS bookmark (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id   BIGINT   NOT NULL,
    textbook_id BIGINT   NOT NULL,
    create_time DATETIME NOT NULL,
    CONSTRAINT uk_bookmark_member_book UNIQUE (member_id, textbook_id)
);

-- 求购信息表
-- wish_state: 0 求购中 / 1 已买到 / 2 已关闭
CREATE TABLE IF NOT EXISTS purchase_wish (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_id    BIGINT        NOT NULL,
    subject_id   BIGINT,
    book_name    VARCHAR(120)  NOT NULL,
    writer       VARCHAR(64),
    press_house  VARCHAR(64),
    course_title VARCHAR(64),
    expect_price DECIMAL(10,2),
    wear_level   TINYINT,
    detail_text  VARCHAR(1000),
    contact_info VARCHAR(64),
    campus_area  VARCHAR(64),
    wish_state   TINYINT       NOT NULL DEFAULT 0,
    create_time  DATETIME      NOT NULL,
    update_time  DATETIME      NOT NULL
);
