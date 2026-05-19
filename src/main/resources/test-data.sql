DELETE FROM comments;
DELETE FROM books;
DELETE FROM authors;
DELETE FROM genres;

ALTER TABLE authors ALTER COLUMN id RESTART WITH 1;
ALTER TABLE genres ALTER COLUMN id RESTART WITH 1;
ALTER TABLE books ALTER COLUMN id RESTART WITH 1;
ALTER TABLE comments ALTER COLUMN id RESTART WITH 1;

INSERT INTO authors (name) VALUES
                               ('Джордж Оруэлл'),
                               ('Джоан Роулинг'),
                               ('Михаил Булгаков');

INSERT INTO genres (name) VALUES
                              ('Антиутопия'),
                              ('Фэнтези'),
                              ('Роман');

INSERT INTO books (title, author_id, genre_id) VALUES
                                                   ('1984', 1, 1),
                                                   ('Скотный двор', 1, 3),
                                                   ('Гарри Поттер и философский камень', 2, 2),
                                                   ('Мастер и Маргарита', 3, 3),
                                                   ('Собачье сердце', 3, 3);

INSERT INTO comments (text, book_id) VALUES
                                         ('Великая антиутопия', 1),
                                         ('Must read', 1),
                                         ('Любимая книга', 3),
                                         ('Шедевр', 4),
                                         ('Гениально', 4),
                                         ('Сатира', 5);