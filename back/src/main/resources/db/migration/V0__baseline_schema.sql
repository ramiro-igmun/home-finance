-- Migration V0: Initial schema (before ACCOUNT column was added)
-- This baseline captures the original schema state

create table if not exists POSITION
(
  ID          DECFLOAT(40) auto_increment
    primary key,
  DATE        DATE,
  AMOUNT      NUMERIC(14, 2),
  CATEGORY_ID DECFLOAT(40),
  TYPE        CHARACTER VARYING(20),
  DESCRIPTION CHARACTER VARYING
);

create table if not exists CATEGORY
(
  ID  DECFLOAT(40) auto_increment
    primary key,
  TAG CHARACTER VARYING unique,
  COLOR CHARACTER VARYING(20),
  PARENT_CATEGORY_ID DECFLOAT(40),
  constraint "PARENT_CATEGORY_ID_fk"
    foreign key (PARENT_CATEGORY_ID) references CATEGORY
);

create table if not exists category_index
(
  ID          DECFLOAT(40) auto_increment
    primary key,
  DESCRIPTION CHARACTER VARYING,
  CATEGORY_ID DECFLOAT(40),
  constraint "CATEGORY_ID_fk"
    foreign key (CATEGORY_ID) references CATEGORY
);

create index if not exists tag_index on CATEGORY(TAG);
create index if not exists description_index on POSITION(DESCRIPTION);
create index if not exists category_index_description on CATEGORY_INDEX(DESCRIPTION);
create index if not exists category_index_category on CATEGORY_INDEX(CATEGORY_ID);
