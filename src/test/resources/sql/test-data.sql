-- POSTS
INSERT INTO posts (title, text, likes_count) VALUES
('Test post_1 title', 'Test post_1 context', 159),
('Test post_2 title', 'Test post_2 context', 364);

-- TAGS
INSERT INTO tags (name) VALUES
('tag1'),
('tag2'),
('tag3');

-- COMMENTS
INSERT INTO comments (text, post_id) VALUES
('Test comment to post_1', (SELECT id FROM posts WHERE title = 'Test post_1 title')),
('Test comment to post_2', (SELECT id FROM posts WHERE title = 'Test post_2 title')),
('Another comment to post_1', (SELECT id FROM posts WHERE title = 'Test post_1 title'));

-- POSTS_TAGS
INSERT INTO posts_tags (post_id, tag_id) VALUES
(
    (SELECT id FROM posts WHERE title = 'Test post_1 title'),
    (SELECT id FROM tags WHERE name = 'tag1')
),
(
    (SELECT id FROM posts WHERE title = 'Test post_2 title'),
    (SELECT id FROM tags WHERE name = 'tag1')
),
(
    (SELECT id FROM posts WHERE title = 'Test post_2 title'),
    (SELECT id FROM tags WHERE name = 'tag2')
),
(
    (SELECT id FROM posts WHERE title = 'Test post_2 title'),
    (SELECT id FROM tags WHERE name = 'tag3')
);

-- IMAGES
INSERT INTO images (image, post_id) VALUES
(
    X'131F1663',
    (SELECT id FROM posts WHERE title = 'Test post_1 title')
),
(
    X'14201764',
    (SELECT id FROM posts WHERE title = 'Test post_2 title')
);