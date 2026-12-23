-- MySQL 8.0，首次运行时导入。重复导入不会清空已有记录。
set names utf8mb4;
create database if not exists library_borrow default character set utf8mb4;
use library_borrow;

create table if not exists sys_user (
    id int primary key auto_increment,
    username varchar(20) not null unique,
    password varchar(100) not null comment 'BCrypt 密文',
    avatar varchar(255),
    admin boolean not null default false,
    created_at datetime not null default current_timestamp,
    updated_at datetime not null default current_timestamp on update current_timestamp
) engine=InnoDB;

create table if not exists book (
    id int primary key auto_increment,
    name varchar(100) not null,
    author varchar(60) not null,
    category varchar(30) not null,
    stock int not null default 0 comment '当前可借的册数',
    deleted boolean not null default false,
    created_at datetime not null default current_timestamp,
    updated_at datetime not null default current_timestamp on update current_timestamp,
    check (stock >= 0)
) engine=InnoDB;

create table if not exists borrow_record (
    id int primary key auto_increment,
    user_id int not null,
    book_id int not null,
    borrow_time datetime not null default current_timestamp,
    return_time datetime,
    status tinyint not null default 0 comment '0未还 1已还',
    created_at datetime not null default current_timestamp,
    updated_at datetime not null default current_timestamp on update current_timestamp,
    foreign key (user_id) references sys_user(id),
    foreign key (book_id) references book(id),
    index idx_user_status (user_id, status, book_id),
    index idx_book_status (book_id, status)
) engine=InnoDB;

-- 演示用管理员。读者账号在网页上注册。
insert ignore into sys_user (username, password, admin)
values ('admin', '$2a$10$Tka7ZhvALG0l1Uip7qglMOX2GH4nCgOiPfPd92ZckUgLOezQQoLwy', true);

insert ignore into book (id, name, author, category, stock) values
(1, '活着', '余华', '文学', 3),
(2, 'Java核心技术 卷Ⅰ', '凯·霍斯特曼', '计算机', 2),
(3, '明朝那些事儿', '当年明月', '历史', 4),
(4, '月亮与六便士', '毛姆', '文学', 2),
(5, '算法图解', '阿迪蒂亚·巴尔加瓦', '计算机', 3),
(6, '乡土中国', '费孝通', '社会科学', 2),
(7, '我与地坛', '史铁生', '文学', 1),
(8, '人类简史', '尤瓦尔·赫拉利', '历史', 3),
(9, '三体', '刘慈欣', '科幻', 0),
(10, '平凡的世界', '路遥', '文学', 2),
(11, 'Java编程思想', '布鲁斯·埃克尔', '计算机', 3),
(12, '小王子', '圣埃克苏佩里', '文学', 1);
