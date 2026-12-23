-- 旧版图书借阅系统数据库升级脚本（只需执行一次）
-- 先备份 library_borrow 数据库，再执行本文件。
-- 新数据库请执行 library.sql，不需要执行本文件。
use library_borrow;

alter table sys_user
    add column updated_at datetime not null default current_timestamp
        on update current_timestamp;

alter table book
    add column created_at datetime not null default current_timestamp,
    add column updated_at datetime not null default current_timestamp
        on update current_timestamp;

alter table borrow_record
    add column created_at datetime not null default current_timestamp,
    add column updated_at datetime not null default current_timestamp
        on update current_timestamp;
