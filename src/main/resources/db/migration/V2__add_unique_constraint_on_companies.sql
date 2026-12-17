alter table companies
    add constraint uk_companies_name_city_remote
    unique (name, city, remote);