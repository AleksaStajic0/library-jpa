
    create table author (
        birth_year integer,
        id bigint not null auto_increment,
        name varchar(100) not null,
        biography TEXT,
        primary key (id)
    ) engine=InnoDB;

    create table book (
        available_copies integer not null,
        publish_year integer,
        total_copies integer not null,
        id bigint not null auto_increment,
        isbn varchar(20),
        title varchar(200) not null,
        primary key (id)
    ) engine=InnoDB;

    create table book_author (
        author_id bigint not null,
        book_id bigint not null
    ) engine=InnoDB;

    create table librarian (
        hire_date date,
        salary decimal(10,2),
        id bigint not null,
        employee_id varchar(255),
        primary key (id)
    ) engine=InnoDB;

    create table loan (
        due_date date not null,
        loan_date date not null,
        return_date date,
        returned bit not null,
        book_id bigint not null,
        id bigint not null auto_increment,
        member_id bigint not null,
        notes varchar(500),
        primary key (id)
    ) engine=InnoDB;

    create table member (
        membership_date date,
        id bigint not null,
        membership_type enum ('BASIC','PREMIUM','STUDENT','VIP'),
        primary key (id)
    ) engine=InnoDB;

    create table person (
        id bigint not null auto_increment,
        phone varchar(20),
        name varchar(100) not null,
        email varchar(150),
        primary key (id)
    ) engine=InnoDB;

    create index idx_book_isbn 
       on book (isbn);

    create index idx_book_title 
       on book (title);

    alter table book 
       add constraint UK_ehpdfjpu1jm3hijhj4mm0hx9h unique (isbn);

    alter table librarian 
       add constraint UK_1cdvbct0x4mn85v9qm33bh8jq unique (employee_id);

    create index idx_loan_member 
       on loan (member_id);

    create index idx_loan_book 
       on loan (book_id);

    create index idx_loan_date 
       on loan (loan_date);

    alter table person 
       add constraint UK_fwmwi44u55bo4rvwsv0cln012 unique (email);

    alter table book_author 
       add constraint FKbjqhp85wjv8vpr0beygh6jsgo 
       foreign key (author_id) 
       references author (id);

    alter table book_author 
       add constraint FKhwgu59n9o80xv75plf9ggj7xn 
       foreign key (book_id) 
       references book (id);

    alter table librarian 
       add constraint FKmohi0pkgs7r1jwkeb9n6ops8j 
       foreign key (id) 
       references person (id);

    alter table loan 
       add constraint FK88c0ydlo57pcgp137tntrgqx1 
       foreign key (book_id) 
       references book (id);

    alter table loan 
       add constraint FKskvlv9lnj3plivn0grmqf950f 
       foreign key (member_id) 
       references member (id);

    alter table member 
       add constraint FKenlgn2eamyskca8n4lkf0m7a6 
       foreign key (id) 
       references person (id);
