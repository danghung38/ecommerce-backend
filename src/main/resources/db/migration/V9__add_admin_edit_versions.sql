alter table products add column version bigint not null default 0;
alter table product_variants add column version bigint not null default 0;
alter table carriers add column version bigint not null default 0;
alter table order_returns add column version bigint not null default 0;
