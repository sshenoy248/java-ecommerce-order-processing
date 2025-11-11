-- V1__init.sql
create type order_status as enum ('PENDING','PROCESSING','SHIPPED','DELIVERED','CANCELED');

create table if not exists orders (
  id bigserial primary key,
  customer_id bigint not null,
  status order_status not null default 'PENDING',
  total_amount_cents bigint not null default 0,
  currency char(3) not null default 'USD',
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  canceled_at timestamptz,
  idempotency_key text unique
);

create table if not exists order_items (
  id bigserial primary key,
  order_id bigint not null references orders(id) on delete cascade,
  product_id bigint not null,
  sku text not null,
  unit_price_cents bigint not null check (unit_price_cents >= 0),
  quantity integer not null check (quantity > 0),
  line_total_cents bigint not null
);

create table if not exists order_status_history (
  id bigserial primary key,
  order_id bigint not null references orders(id) on delete cascade,
  from_status order_status,
  to_status order_status not null,
  changed_at timestamptz not null default now(),
  reason text
);
