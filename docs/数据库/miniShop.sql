create database if not exists minishop;
use minishop;

drop table if exists `user`;
create table `user` (
    `id` bigint not null auto_increment comment '主键',
    `name` varchar(32) not null comment '姓名',
    `username` varchar(32) not null comment '用户名',
    `password` varchar(64) not null comment '密码',
    `phone` varchar(11) NOT NULL COMMENT '手机号',
    `sex` varchar(2)  NOT NULL COMMENT '性别',
    `create_time` datetime not null comment '创建时间',
    `update_time` datetime not null comment '更新时间',
    primary key (`id`),
    unique key `idx_username` (`username`)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_bin comment='用户表';

drop table if exists `todo`;
create table `todo` (
    `id` bigint not null auto_increment comment '主键',
    `user_id` bigint not null comment '用户ID',
    `title` varchar(64) not null comment '标题',
    `content` text comment '内容',
    `status` int not null default 0 comment '0：未完成，1：已完成',
    `create_time` datetime not null comment '创建时间',
    `update_time` datetime not null comment '更新时间',
    primary key (`id`)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_bin comment='待办事项表';