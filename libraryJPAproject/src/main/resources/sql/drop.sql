
    alter table book_author 
       drop 
       foreign key FKbjqhp85wjv8vpr0beygh6jsgo;

    alter table book_author 
       drop 
       foreign key FKhwgu59n9o80xv75plf9ggj7xn;

    alter table librarian 
       drop 
       foreign key FKmohi0pkgs7r1jwkeb9n6ops8j;

    alter table loan 
       drop 
       foreign key FK88c0ydlo57pcgp137tntrgqx1;

    alter table loan 
       drop 
       foreign key FKskvlv9lnj3plivn0grmqf950f;

    alter table member 
       drop 
       foreign key FKenlgn2eamyskca8n4lkf0m7a6;

    drop table if exists author;

    drop table if exists book;

    drop table if exists book_author;

    drop table if exists librarian;

    drop table if exists loan;

    drop table if exists member;

    drop table if exists person;
