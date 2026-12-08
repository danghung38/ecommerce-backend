insert into roles (id, name, deleted, created_at, created_by, updated_at, updated_by)
values
    (uuid(), 'ADMIN', 0, now(6), '00000000-0000-0000-0000-000000000000', now(6), '00000000-0000-0000-0000-000000000000'),
    (uuid(), 'USER', 0, now(6), '00000000-0000-0000-0000-000000000000', now(6), '00000000-0000-0000-0000-000000000000'),
    (uuid(), 'SHIPPER', 0, now(6), '00000000-0000-0000-0000-000000000000', now(6), '00000000-0000-0000-0000-000000000000');

insert into users (id, email, phone, password, full_name, is_active, is_blocked, deleted, created_at, created_by, updated_at, updated_by)
values (
           uuid(),
           '${seedAdminEmail}',
           '${seedAdminPhone}',
           '${seedAdminPasswordHash}',
           '${seedAdminFullName}',
           1, 0, 0,
           now(6), '00000000-0000-0000-0000-000000000000',
           now(6), '00000000-0000-0000-0000-000000000000'
       );

insert into user_roles (id, user_id, role_id, deleted, created_at, created_by, updated_at, updated_by)
select
    uuid(), users.id, roles.id, 0,
    now(6), '00000000-0000-0000-0000-000000000000',
    now(6), '00000000-0000-0000-0000-000000000000'
from users
         join roles on roles.name in ('ADMIN', 'USER')
where users.email = '${seedAdminEmail}';