create table loan_applications (
    id uuid primary key,
    full_name varchar(255) not null,
    age integer not null,
    monthly_income numeric(19, 2) not null,
    requested_amount numeric(19, 2) not null,
    term_months integer not null,
    status varchar(40) not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);
