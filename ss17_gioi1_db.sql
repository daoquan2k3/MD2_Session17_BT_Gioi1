CREATE TABLE books (
    book_id SERIAL PRIMARY KEY ,
    book_title VARCHAR(100) NOT NULL ,
    book_author VARCHAR(50) NOT NULL ,
    published_year date NOT NULL ,
    price DECIMAL(10, 2) NOT NULL
);

CREATE OR REPLACE PROCEDURE add_book(
    p_title VARCHAR,
    p_author VARCHAR,
    p_published_year DATE,
    p_price NUMERIC
)
    LANGUAGE plpgsql
AS $$
BEGIN
    INSERT INTO books (book_title, book_author, published_year, price)
    VALUES (p_title, p_author, p_published_year, p_price);
END;
$$;

CREATE OR REPLACE PROCEDURE update_book(
    p_id INT,
    p_title VARCHAR,
    p_author VARCHAR,
    p_published_year DATE,
    p_price DECIMAL
)
    LANGUAGE plpgsql
AS $$
BEGIN
    UPDATE books
    SET book_title = p_title,
        book_author = p_author,
        published_year = p_published_year,
        price = p_price
    WHERE book_id = p_id;
END;
$$;
CREATE OR REPLACE PROCEDURE delete_book(p_id INT)
    LANGUAGE plpgsql
AS $$
BEGIN
    DELETE FROM books WHERE book_id = p_id;
END;
$$;
CREATE OR REPLACE PROCEDURE find_book_by_author(p_cursor INOUT REFCURSOR, p_author VARCHAR)
    LANGUAGE plpgsql
AS $$
BEGIN
    OPEN p_cursor FOR
        SELECT * FROM books WHERE book_author ILIKE '%' || p_author || '%';
END;
$$;
CREATE OR REPLACE PROCEDURE list_all_books(p_cursor INOUT REFCURSOR)
    LANGUAGE plpgsql
AS $$
BEGIN
    OPEN p_cursor FOR SELECT * FROM books ORDER BY book_id;
END;
$$;