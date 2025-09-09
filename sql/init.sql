-- Create the database if it does not already exist
CREATE DATABASE IF NOT EXISTS my_db;

-- Use the newly created or existing database
USE my_db;

-- Create the 'users' table if it does not already exist
create table if not exists users
(
    id                     bigint auto_increment comment 'Unique identifier for the user'
        primary key,
    username               varchar(50)                not null comment 'User''s chosen username',
    password               varchar(100)               not null comment 'Hashed password for the user',
    email                  varchar(100)               null comment 'User''s email address',
    phone                  varchar(20)                null comment 'User''s phone number',
    address                text                       null comment 'User''s physical address',
    avatar                 varchar(255)               null comment 'URL or path to the user''s avatar image',
    last_login_ip          varchar(45)                null comment 'IP address from which the user last logged in',
    last_login_time        datetime                   null comment 'Timestamp of the user''s last login',
    status                 int         default 0      not null comment 'User''s account status: 0=inactive, 1=active, 2=frozen, 3=blocked',
    create_time            datetime                   null comment 'Timestamp when the user account was created',
    update_time            datetime                   null comment '最后更新时间',
    additional_info        json                       null comment 'Additional flexible information about the user',
    bio                    text                       null comment '个人简介',
    id_card                varchar(18)                null comment '身份证号码',
    last_login_ip_location varchar(100)               null comment 'ip归属地',
    role                   int         default 1      not null comment '用户角色(1=普通用户, 2= 管理员, 0= 系统管理员)',
    display_name           varchar(50) default 'momo' not null comment '用户昵称',
    constraint username
        unique (username),
    constraint users_id_card_uindex
        unique (id_card) comment '身份证号码唯一索引'
)
    comment 'Table to store user account information';

create index idx_email
    on users (email);

create index idx_phone
    on users (phone);

create index idx_status
    on users (status);

create index idx_username
    on users (username);

-- Create the 'rooms' table for storing room information
create table if not exists rooms
(
    id           bigint auto_increment comment '房间ID'
        primary key,
    room_code    varchar(4)               not null comment '4位数字房间号',
    room_name    varchar(100)             null comment '房间名称',
    creator_id   bigint                   not null comment '房间创建者ID',
    status       int         default 1    not null comment '房间状态: 1=活跃, 0=已关闭',
    max_players  int         default 10   not null comment '最大玩家数量',
    create_time  datetime                 null comment '创建时间',
    update_time  datetime                 null comment '更新时间',
    constraint room_code
        unique (room_code) comment '房间号唯一',
    constraint fk_rooms_creator
        foreign key (creator_id) references users (id)
)
    comment '房间记录表';

create index idx_room_code
    on rooms (room_code);

create index idx_creator_id
    on rooms (creator_id);

create index idx_status
    on rooms (status);

-- Create the 'score_transactions' table for storing score transfer records
create table if not exists score_transactions
(
    id            bigint auto_increment comment '交易ID'
        primary key,
    room_code     varchar(4)                           not null comment '房间号',
    from_user_id  bigint                               not null comment '支出用户ID',
    to_user_id    bigint                               not null comment '接收用户ID',
    amount        decimal(10, 2)                       not null comment '积分数量',
    transaction_time datetime default CURRENT_TIMESTAMP not null comment '交易时间',
    remark        varchar(255)                         null comment '备注',
    constraint fk_transactions_from_user
        foreign key (from_user_id) references users (id),
    constraint fk_transactions_to_user
        foreign key (to_user_id) references users (id)
)
    comment '积分交易记录表';

create index idx_room_code_transactions
    on score_transactions (room_code);

create index idx_from_user_id
    on score_transactions (from_user_id);

create index idx_to_user_id
    on score_transactions (to_user_id);

create index idx_transaction_time
    on score_transactions (transaction_time);


