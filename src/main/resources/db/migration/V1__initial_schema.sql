-- The application connects to an existing, empty ecommerce_db database.
create table users (
    id varchar(36) primary key,
    email varchar(254) not null unique,
    phone varchar(32) not null unique,
    password varchar(255) not null,
    full_name varchar(150) not null,
    is_active tinyint(1) not null default 0,
    is_blocked tinyint(1) not null default 0,

    deleted tinyint(1) not null default 0,
    created_at datetime(6) not null default current_timestamp(6),
    created_by varchar(36) not null,
    updated_at datetime(6) not null default current_timestamp(6)
        on update current_timestamp(6),
    updated_by varchar(36) not null
);

create table roles (
    id varchar(36) primary key,
    name varchar(100) not null unique,

    deleted tinyint(1) not null default 0,
    created_at datetime(6) not null default current_timestamp(6),
    created_by varchar(36) not null,
    updated_at datetime(6) not null default current_timestamp(6)
        on update current_timestamp(6),
    updated_by varchar(36) not null
);

create table user_roles (
    id varchar(36) primary key,
    user_id varchar(36) not null,
    role_id varchar(36) not null,

    deleted tinyint(1) not null default 0,
    created_at datetime(6) not null default current_timestamp(6),
    created_by varchar(36) not null,
    updated_at datetime(6) not null default current_timestamp(6)
        on update current_timestamp(6),
    updated_by varchar(36) not null,

    unique key uq_user_roles_pair (user_id, role_id),
    constraint fk_user_roles_user foreign key (user_id) references users(id),
    constraint fk_user_roles_role foreign key (role_id) references roles(id)
);

create table addresses (
    id varchar(36) primary key,
    user_id varchar(36) not null,
    recipient_name varchar(150) not null,
    recipient_phone varchar(32) not null,
    province varchar(120) not null,
    ward varchar(120) not null,
    address_line varchar(255) not null,
    is_default tinyint(1) not null default 0,

    deleted tinyint(1) not null default 0,
    created_at datetime(6) not null default current_timestamp(6),
    created_by varchar(36) not null,
    updated_at datetime(6) not null default current_timestamp(6)
        on update current_timestamp(6),
    updated_by varchar(36) not null,

    constraint fk_addresses_user foreign key (user_id) references users(id)
);

create table categories (
    id varchar(36) primary key,
    parent_id varchar(36) null,
    name varchar(150) not null unique,
    description text null,
    is_active tinyint(1) not null default 1,

    deleted tinyint(1) not null default 0,
    created_at datetime(6) not null default current_timestamp(6),
    created_by varchar(36) not null,
    updated_at datetime(6) not null default current_timestamp(6)
        on update current_timestamp(6),
    updated_by varchar(36) not null,

    constraint fk_categories_parent foreign key (parent_id) references categories(id),
    constraint chk_categories_parent check (parent_id is null or parent_id <> id)
);

create table products (
    id varchar(36) primary key,
    category_id varchar(36) not null,
    name varchar(255) not null,
    description text null,
    thumbnail_url varchar(500) null,
    is_active tinyint(1) not null default 1,

    deleted tinyint(1) not null default 0,
    created_at datetime(6) not null default current_timestamp(6),
    created_by varchar(36) not null,
    updated_at datetime(6) not null default current_timestamp(6)
        on update current_timestamp(6),
    updated_by varchar(36) not null,

    constraint fk_products_category foreign key (category_id) references categories(id)
);

create table product_variants (
    id varchar(36) primary key,
    product_id varchar(36) not null,
    sku varchar(100) not null unique,
    variant_name varchar(150) not null,
    weight_gram int not null default 0,
    price decimal(15, 2) not null,
    is_active tinyint(1) not null default 1,

    deleted tinyint(1) not null default 0,
    created_at datetime(6) not null default current_timestamp(6),
    created_by varchar(36) not null,
    updated_at datetime(6) not null default current_timestamp(6)
        on update current_timestamp(6),
    updated_by varchar(36) not null,

    constraint chk_variants_price check (price >= 0),
    constraint chk_variants_weight check (weight_gram >= 0),
    constraint fk_variants_product foreign key (product_id) references products(id)
);

create table product_variant_media (
    id varchar(36) primary key,
    product_variant_id varchar(36) not null,
    media_url varchar(500) not null,
    media_type varchar(20) not null,
    sort_order int not null default 0,

    deleted tinyint(1) not null default 0,
    created_at datetime(6) not null default current_timestamp(6),
    created_by varchar(36) not null,
    updated_at datetime(6) not null default current_timestamp(6)
        on update current_timestamp(6),
    updated_by varchar(36) not null,

    constraint fk_variant_media_variant foreign key (product_variant_id) references product_variants(id)
);

create table inventories (
    id varchar(36) primary key,
    product_variant_id varchar(36) not null unique,
    quantity_in_stock int not null default 0,

    deleted tinyint(1) not null default 0,
    created_at datetime(6) not null default current_timestamp(6),
    created_by varchar(36) not null,
    updated_at datetime(6) not null default current_timestamp(6)
        on update current_timestamp(6),
    updated_by varchar(36) not null,

    constraint chk_inventories_stock check (quantity_in_stock >= 0),
    constraint fk_inventories_variant foreign key (product_variant_id) references product_variants(id)
);

create table carts (
    id varchar(36) primary key,
    user_id varchar(36) not null unique,

    deleted tinyint(1) not null default 0,
    created_at datetime(6) not null default current_timestamp(6),
    created_by varchar(36) not null,
    updated_at datetime(6) not null default current_timestamp(6)
        on update current_timestamp(6),
    updated_by varchar(36) not null,

    constraint fk_carts_user foreign key (user_id) references users(id)
);

create table cart_items (
    id varchar(36) primary key,
    cart_id varchar(36) not null,
    product_variant_id varchar(36) not null,
    quantity int not null default 1,

    deleted tinyint(1) not null default 0,
    created_at datetime(6) not null default current_timestamp(6),
    created_by varchar(36) not null,
    updated_at datetime(6) not null default current_timestamp(6)
        on update current_timestamp(6),
    updated_by varchar(36) not null,

    constraint chk_cart_items_qty check (quantity > 0),
    unique key uq_cart_items_pair (cart_id, product_variant_id),
    constraint fk_cart_items_cart foreign key (cart_id) references carts(id),
    constraint fk_cart_items_variant foreign key (product_variant_id) references product_variants(id)
);

create table vouchers (
    id varchar(36) primary key,
    code varchar(50) not null unique,
    discount_type varchar(20) not null,
    discount_value decimal(15, 2) not null,
    min_order_amount decimal(15, 2) not null default 0,
    max_discount_amount decimal(15, 2) null,
    usage_limit int null,
    used_count int not null default 0,
    start_at datetime(6) not null,
    end_at datetime(6) not null,
    is_active tinyint(1) not null default 0,

    deleted tinyint(1) not null default 0,
    created_at datetime(6) not null default current_timestamp(6),
    created_by varchar(36) not null,
    updated_at datetime(6) not null default current_timestamp(6)
        on update current_timestamp(6),
    updated_by varchar(36) not null,

    constraint chk_vouchers_values check (
        discount_value > 0
        and min_order_amount >= 0
        and (max_discount_amount is null or max_discount_amount > 0)
        and (usage_limit is null or usage_limit > 0)
        and used_count >= 0
        and (usage_limit is null or used_count <= usage_limit)
    ),
    constraint chk_vouchers_dates check (end_at > start_at)
);

create table carriers (
    id varchar(36) primary key,
    name varchar(150) not null unique,
    base_fee decimal(15, 2) not null,
    estimated_days int not null default 3,
    is_active tinyint(1) not null default 1,

    deleted tinyint(1) not null default 0,
    created_at datetime(6) not null default current_timestamp(6),
    created_by varchar(36) not null,
    updated_at datetime(6) not null default current_timestamp(6)
        on update current_timestamp(6),
    updated_by varchar(36) not null,

    constraint chk_carriers_fee check (base_fee >= 0),
    constraint chk_carriers_days check (estimated_days > 0)
);

create table orders (
    id varchar(36) primary key,
    user_id varchar(36) not null,
    voucher_id varchar(36) null,
    carrier_id varchar(36) null,
    shipper_id varchar(36) null,

    recipient_name varchar(150) not null,
    recipient_phone varchar(32) not null,
    shipping_address varchar(500) not null,
    voucher_code varchar(50) null,

    tracking_number varchar(100) null unique,
    estimated_delivery_at datetime(6) null,

    subtotal_amount decimal(15, 2) not null,
    discount_amount decimal(15, 2) not null,
    shipping_fee decimal(15, 2) not null,
    grand_total decimal(15, 2) not null,

    payment_method varchar(20) not null,
    payment_status varchar(30) not null,
    order_status varchar(30) not null,

    note varchar(500) null,
    cancel_reason varchar(500) null,

    deleted tinyint(1) not null default 0,
    created_at datetime(6) not null default current_timestamp(6),
    created_by varchar(36) not null,
    updated_at datetime(6) not null default current_timestamp(6)
        on update current_timestamp(6),
    updated_by varchar(36) not null,

    constraint chk_orders_amounts check (
        subtotal_amount >= 0 and discount_amount >= 0 and shipping_fee >= 0 and grand_total >= 0
    ),
    constraint fk_orders_user foreign key (user_id) references users(id),
    constraint fk_orders_voucher foreign key (voucher_id) references vouchers(id),
    constraint fk_orders_carrier foreign key (carrier_id) references carriers(id),
    constraint fk_orders_shipper foreign key (shipper_id) references users(id)
);

create table order_items (
    id varchar(36) primary key,
    order_id varchar(36) not null,
    product_variant_id varchar(36) not null,
    product_name varchar(255) not null,
    variant_name varchar(150) not null,
    quantity int not null,
    unit_price decimal(15, 2) not null,

    deleted tinyint(1) not null default 0,
    created_at datetime(6) not null default current_timestamp(6),
    created_by varchar(36) not null,
    updated_at datetime(6) not null default current_timestamp(6)
        on update current_timestamp(6),
    updated_by varchar(36) not null,

    constraint chk_order_items_qty check (quantity > 0),
    constraint chk_order_items_price check (unit_price >= 0),
    constraint fk_order_items_order foreign key (order_id) references orders(id),
    constraint fk_order_items_variant foreign key (product_variant_id) references product_variants(id)
);

create table reviews (
    id varchar(36) primary key,
    user_id varchar(36) not null,
    order_item_id varchar(36) not null unique,
    rating tinyint not null,
    comment text null,

    deleted tinyint(1) not null default 0,
    created_at datetime(6) not null default current_timestamp(6),
    created_by varchar(36) not null,
    updated_at datetime(6) not null default current_timestamp(6)
        on update current_timestamp(6),
    updated_by varchar(36) not null,

    constraint chk_reviews_rating check (rating between 1 and 5),
    constraint fk_reviews_user foreign key (user_id) references users(id),
    constraint fk_reviews_order_item foreign key (order_item_id) references order_items(id)
);

create table payment_transactions (
    id varchar(36) primary key,
    order_id varchar(36) not null,
    provider varchar(30) not null,
    provider_transaction_id varchar(150) null unique,
    amount decimal(15, 2) not null,
    status varchar(30) not null,
    paid_at datetime(6) null,

    deleted tinyint(1) not null default 0,
    created_at datetime(6) not null default current_timestamp(6),
    created_by varchar(36) not null,
    updated_at datetime(6) not null default current_timestamp(6)
        on update current_timestamp(6),
    updated_by varchar(36) not null,

    constraint chk_payments_amount check (amount >= 0),
    constraint fk_payments_order foreign key (order_id) references orders(id)
);

create table tracking_logs (
    id varchar(36) primary key,
    order_id varchar(36) not null,
    status varchar(30) not null,
    location varchar(255) null,
    note text null,
    is_notified tinyint(1) not null default 0,

    deleted tinyint(1) not null default 0,
    created_at datetime(6) not null default current_timestamp(6),
    created_by varchar(36) not null,
    updated_at datetime(6) not null default current_timestamp(6)
        on update current_timestamp(6),
    updated_by varchar(36) not null,

    constraint fk_tracking_logs_order foreign key (order_id) references orders(id)
);
