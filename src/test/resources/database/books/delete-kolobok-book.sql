DELETE
FROM books_categories
WHERE book_id
IN (
    SELECT id
    FROM books
    WHERE title = 'kolobok'
      AND price = 34.8
);

DELETE FROM books
WHERE title = 'kolobok'
AND price = 34.8;