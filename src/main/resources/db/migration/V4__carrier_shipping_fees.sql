alter table carriers
    add column extra_kg_fee decimal(15, 2) not null default 5000,
    add column inter_province_fee decimal(15, 2) not null default 10000;

alter table carriers
    alter column extra_kg_fee drop default,
    alter column inter_province_fee drop default;
