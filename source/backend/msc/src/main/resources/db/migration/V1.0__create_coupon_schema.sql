create table coupons
(
    name         varchar(50) primary key check (name ~ '^[A-Z0-9_-]{1,50}$'),
    created_at   timestamptz not null default now(),
    max_usage    int         not null check (max_usage > 0),
    country_code varchar(2)  not null check (country_code ~ '^[A-Z]{2}$')
);

create table coupon_usages
(
    coupon_name varchar(50) not null references coupons (name) on delete cascade,
    user_id     uuid        not null,
    primary key (coupon_name, user_id)
);

create or replace function trg_normalize_coupon_name()
    returns trigger as
$$
begin
    if new.name is not null then
        new.name := upper(trim(new.name));
    end if;
    return new;
end;
$$ language plpgsql;

create trigger tr_coupon_normalize
    before insert or update
    on coupons
    for each row
execute function trg_normalize_coupon_name();
