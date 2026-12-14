create table stock (
    sku varchar(255) primary key,
    available integer not null check (available >= 0)
);
