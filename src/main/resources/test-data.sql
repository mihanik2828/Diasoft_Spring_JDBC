-- Очистка таблиц (в правильном порядке из-за внешних ключей)
DELETE FROM books;
DELETE FROM authors;
DELETE FROM genres;

-- Сброс автоинкремента для H2
ALTER TABLE authors ALTER COLUMN id RESTART WITH 1;
ALTER TABLE genres ALTER COLUMN id RESTART WITH 1;
ALTER TABLE books ALTER COLUMN id RESTART WITH 1;

-- Авторы (3)
INSERT INTO authors (name) VALUES
                               ('Джордж Оруэлл'),      -- id=1
                               ('Джоан Роулинг'),      -- id=2
                               ('Михаил Булгаков');    -- id=3

-- Жанры (3)
INSERT INTO genres (name) VALUES
                              ('Антиутопия'),         -- id=1
                              ('Фэнтези'),            -- id=2
                              ('Роман');              -- id=3

-- Книги (5)
INSERT INTO books (title, author_id, genre_id) VALUES
                                                   ('1984', 1, 1),
                                                   ('Скотный двор', 1, 3),
                                                   ('Гарри Поттер и философский камень', 2, 2),
                                                   ('Мастер и Маргарита', 3, 3),
                                                   ('Собачье сердце', 3, 3);