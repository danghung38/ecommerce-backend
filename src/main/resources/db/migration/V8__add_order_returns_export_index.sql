create index idx_order_returns_status_created_id
    on order_returns (status, created_at desc , id desc);

create index idx_order_returns_created_id
    on order_returns (created_at desc , id desc);