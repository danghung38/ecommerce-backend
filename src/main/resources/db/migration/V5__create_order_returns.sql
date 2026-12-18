create table order_returns (
    id varchar(36) primary key,
    order_id varchar(36) not null,
    origin_type varchar(30) not null,
    reason varchar(500) not null,
    status varchar(30) not null default 'PENDING',

    deleted tinyint(1) not null default 0,
    created_at datetime(6) not null default current_timestamp(6),
    created_by varchar(36) not null,
    updated_at datetime(6) not null default current_timestamp(6)
        on update current_timestamp(6),
    updated_by varchar(36) not null,

    constraint uq_order_returns_order unique (order_id),
    constraint fk_order_returns_order foreign key (order_id) references orders(id)
);
