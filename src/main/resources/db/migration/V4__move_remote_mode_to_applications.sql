alter table applications
    add column remote_mode varchar(20);

update applications a
    set remote_mode = case
        when c.remote then 'FULL'
        else 'NONE'
        end
    from companies c
    where a.company_id = c.id;

alter table applications
    alter column remote_mode set not null,
    add constraint ck_applications_remote_mode check (remote_mode in ('NONE', 'PARTIAL', 'FULL'));

alter table companies
    drop constraint uk_companies_name_city_remote,
    add constraint uk_companies_name_city
        unique (name, city),
    drop column remote;
