CREATE DATABASE IF NOT EXISTS eatwhat CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE eatwhat;
CREATE TABLE IF NOT EXISTS `user`
(
    id               BIGINT PRIMARY KEY AUTO_INCREMENT,
    username         VARCHAR(50)  NOT NULL UNIQUE,
    password         VARCHAR(100) NOT NULL,
    avatar           MEDIUMTEXT,
    bio              VARCHAR(255),
    total_points     INT          NOT NULL DEFAULT 0,
    available_points INT          NOT NULL DEFAULT 0,
    role             VARCHAR(20)  NOT NULL DEFAULT 'USER',
    status           TINYINT      NOT NULL DEFAULT 1,
    create_time      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS food_shop
(
    id        BIGINT PRIMARY KEY AUTO_INCREMENT,
    shop_name VARCHAR(100) NOT NULL,
    address   VARCHAR(255),
    status    TINYINT      NOT NULL DEFAULT 1
);
CREATE TABLE IF NOT EXISTS food_category
(
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    category_name VARCHAR(60) NOT NULL UNIQUE
);
CREATE TABLE IF NOT EXISTS food
(
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    food_name   VARCHAR(100)  NOT NULL,
    image       VARCHAR(500),
    category_id BIGINT,
    price       DECIMAL(8, 2) NOT NULL DEFAULT 0,
    shop_id     BIGINT        NOT NULL,
    status      TINYINT       NOT NULL DEFAULT 1,
    FOREIGN KEY (category_id) REFERENCES food_category (id),
    FOREIGN KEY (shop_id) REFERENCES food_shop (id)
);
CREATE TABLE IF NOT EXISTS favorite
(
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT NOT NULL,
    food_id     BIGINT NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_favorite_user_food (user_id, food_id)
);
CREATE TABLE IF NOT EXISTS check_in
(
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT  NOT NULL,
    food_id     BIGINT  NOT NULL,
    image       MEDIUMTEXT,
    content     VARCHAR(500),
    is_rewarded TINYINT NOT NULL DEFAULT 0,
    deleted     TINYINT NOT NULL DEFAULT 0,
    create_time DATETIME         DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_checkin_user_food (user_id, food_id)
);
CREATE TABLE IF NOT EXISTS campus_gift
(
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    gift_name   VARCHAR(100) NOT NULL,
    image       VARCHAR(500),
    description VARCHAR(1000),
    points      INT          NOT NULL,
    stock       INT          NOT NULL DEFAULT 0,
    status      TINYINT      NOT NULL DEFAULT 1
);
CREATE TABLE IF NOT EXISTS gift_exchange
(
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id      BIGINT   NOT NULL,
    gift_id      BIGINT   NOT NULL,
    points       INT      NOT NULL,
    status       TINYINT  NOT NULL DEFAULT 0,
    create_time  DATETIME          DEFAULT CURRENT_TIMESTAMP,
    receive_time DATETIME NULL
);
CREATE TABLE IF NOT EXISTS points_record
(
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id       BIGINT      NOT NULL,
    type          VARCHAR(30) NOT NULL,
    points        INT         NOT NULL,
    before_points INT         NOT NULL,
    after_points  INT         NOT NULL,
    check_in_id   BIGINT      NULL,
    exchange_id   BIGINT      NULL,
    create_time   DATETIME DEFAULT CURRENT_TIMESTAMP
);
INSERT IGNORE INTO food_category(category_name)
VALUES ('面食'),
       ('盖饭'),
       ('小吃'),
       ('麻辣烫'),
       ('饮品');