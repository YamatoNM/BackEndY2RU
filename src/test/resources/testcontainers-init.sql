DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS category;
DROP TABLE IF EXISTS users;

Create table category(
id BIGINT GENERATED ALWAYS
AS IDENTITY PRIMARY KEY,
NAME VARCHAR(100) NOT NULL UNIQUE);

CREATE TABLE PRODUCTS(
id BIGINT GENERATED ALWAYS
AS IDENTITY PRIMARY KEY,
NAME VARCHAR(150) NOT NULL,
DESCRIPTION TEXT,
PRICE NUMERIC(10,2) NOT NULL
CHECK (PRICE >=0),
STOCK INTEGER NOT NULL DEFAULT 0
CHECK (STOCK >= 0),
CATEGORY_ID BIGINT
REFERENCES CATEGORY(ID),
CREATED_AT TIMESTAMP NOT NULL DEFAULT NOW()

)

CREATE INDEX IDX_PRODUCT_CATEGORY ON
PRODUCTS(CATEGORY_ID);

CREATE TABLE USERS(
id BIGINT GENERATED ALWAYS
AS IDENTITY PRIMARY KEY
,EMAIL          VARCHAR(255) NOT NULL UNIQUE
,PASSWORD_HASH  VARCHAR(128) NOT NULL
,ROLE           VARCHAR(20)  NOT NULL DEFAULT 'USER'
CHECK(ROLE IN ('USER', 'ADMIN'))
,CREATED_AT     TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE REFRESH_TOKENS(
ID         BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
TOKEN      VARCHAR(255) NOT NULL UNIQUE,
USER_ID    BIGINT       NOT NULL REFERENCES USERS(ID) ON DELETE CASCADE,
EXPIRES_AT TIMESTAMP    NOT NULL,
REVOKED    BOOLEAN      NOT NULL DEFAULT FALSE,
CREATED_AT TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX IDX_REFRESH_TOKENS_USERS ON REFRESH_TOKENS(USER_ID);


INSERT INTO CATEGORY(NAME) VALUES
('Electronics'),
('Accessories'),
('Home-use'),
('Books')

insert into product (NAME, DESCRIPTION, PRICE, STOCK, CATEGORY_ID) values
    ('Smartphone',
    'A high-end smartphone with a large display and powerful processor.',
     999.99,
     50,
     (SELECT id FROM categories WHERE name = 'Electronics')),


    ('Laptop',
    'A lightweight laptop with long battery life and fast performance.',
     1299.99,
     30,
     (SELECT id FROM categories WHERE name = 'Electronics')),
    ('Headphones', 'Noise-cancelling headphones with excellent sound quality.', 199.99, 100, 2),
    ('Wireless Mouse', 'A wireless mouse with ergonomic design and long battery life.', 49.99, 200, 2),
    ('Blender', 'A powerful blender for making smoothies and soups.', 89.99, 75, 3),
    ('Vacuum Cleaner', 'A lightweight vacuum cleaner with strong suction power.', 149.99, 40, 3),
    ('Novel', 'A gripping novel that will keep you on the edge of your seat.', 14.99, 150, 4),
    ('Cookbook', 'A cookbook with delicious recipes for every occasion.', 29.99, 80, 4);


