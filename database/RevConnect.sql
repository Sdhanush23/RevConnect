-- ^Create USERS Table
CREATE TABLE users (
    user_id NUMBER PRIMARY KEY,
    username VARCHAR2(50) UNIQUE NOT NULL,
    email VARCHAR2(100) UNIQUE NOT NULL,
    password VARCHAR2(255) NOT NULL,
    user_type VARCHAR2(20) CHECK (user_type IN ('PERSONAL','CREATOR','BUSINESS')),
    is_private NUMBER(1) DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    security_question VARCHAR2(255),
    security_answer VARCHAR2(255)  
);

desc users;

select * from users;

select username,is_private from users where username='A';

SELECT username, user_type FROM users;


--DROP SEQUENCE users_seq;

-- ^Create USERS Sequence
CREATE SEQUENCE users_seq
START WITH 1
INCREMENT BY 1;

-- ^Create PROFILES Table
CREATE TABLE profiles (
    profile_id NUMBER PRIMARY KEY,
    user_id NUMBER UNIQUE,
    full_name VARCHAR2(100),
    bio VARCHAR2(255),
    profile_picture_path VARCHAR2(255),
    location VARCHAR2(100),
    website VARCHAR2(255),
    CONSTRAINT fk_profiles_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
);

select * from profiles;


ALTER TABLE profiles ADD (
    category VARCHAR2(100),
    detailed_bio VARCHAR2(500),
    business_address VARCHAR2(255),
    contact_info VARCHAR2(255),
    business_hours VARCHAR2(255)
);

desc profiles;

CREATE SEQUENCE profiles_seq
START WITH 1
INCREMENT BY 1;

-- ^Create POSTS Table
CREATE TABLE posts (
    post_id NUMBER PRIMARY KEY,
    user_id NUMBER NOT NULL,
    original_post_id NUMBER,
    content CLOB NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_scheduled NUMBER(1) DEFAULT 0,
    scheduled_time TIMESTAMP,
    is_pinned NUMBER(1) DEFAULT 0,
    CONSTRAINT fk_posts_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id),
    CONSTRAINT fk_original_post
        FOREIGN KEY (original_post_id)
        REFERENCES posts(post_id)
);


ALTER TABLE posts ADD (
    is_promotional NUMBER(1) DEFAULT 0,
    cta_text VARCHAR2(100)
);

ALTER TABLE posts ADD (
    share_count NUMBER DEFAULT 0,
    view_count NUMBER DEFAULT 0
);

ALTER TABLE posts ADD product_name VARCHAR2(150);

ALTER TABLE posts ADD product_id NUMBER;
ALTER TABLE posts ADD CONSTRAINT fk_product
FOREIGN KEY (product_id) REFERENCES products(product_id);


select * from posts;

SELECT CURRENT_TIMESTAMP FROM dual;


--DROP SEQUENCE posts_seq;
desc posts;

SELECT post_id, is_scheduled, scheduled_time, CURRENT_TIMESTAMP
FROM posts
WHERE post_id = 182;

CREATE SEQUENCE posts_seq
START WITH 1
INCREMENT BY 1;


CREATE TABLE post_views (
    view_id NUMBER PRIMARY KEY,
    post_id NUMBER NOT NULL,
    user_id NUMBER NOT NULL,
    viewed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_post_views_post FOREIGN KEY (post_id)
        REFERENCES posts(post_id) ON DELETE CASCADE,
    CONSTRAINT fk_post_views_user FOREIGN KEY (user_id)
        REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT unique_post_user UNIQUE (post_id, user_id)
);

CREATE SEQUENCE post_views_seq START WITH 1 INCREMENT BY 1;


drop table post_views;

SELECT post_id, view_count FROM posts WHERE post_id = 204;

SELECT COUNT(*) FROM post_views WHERE post_id = 204;



CREATE TABLE products (
    product_id NUMBER PRIMARY KEY,
    business_id NUMBER NOT NULL,
    name VARCHAR2(100) NOT NULL,
    description VARCHAR2(500),
    price NUMBER(10,2),
    stock NUMBER,
    created_at TIMESTAMP DEFAULT SYSTIMESTAMP,
    FOREIGN KEY (business_id) REFERENCES users(user_id)
);

CREATE SEQUENCE products_seq START WITH 1 INCREMENT BY 1;

desc products;

-- ^Create COMMENTS Table
CREATE TABLE comments (
    comment_id NUMBER PRIMARY KEY,
    post_id NUMBER NOT NULL,
    user_id NUMBER NOT NULL,
    comment_text CLOB NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_comments_post
        FOREIGN KEY (post_id)
        REFERENCES posts(post_id),
    CONSTRAINT fk_comments_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
);

desc comments;
--DROP SEQUENCE comments_seq;

CREATE SEQUENCE comments_seq
START WITH 1
INCREMENT BY 1;

-- ^Create LIKES Table
CREATE TABLE likes (
    like_id NUMBER PRIMARY KEY,
    post_id NUMBER NOT NULL,
    user_id NUMBER NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_likes_post
        FOREIGN KEY (post_id)
        REFERENCES posts(post_id),
    CONSTRAINT fk_likes_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id),
    CONSTRAINT unique_like UNIQUE (post_id, user_id)
);

desc likes;
--DROP SEQUENCE likes_seq;

CREATE SEQUENCE likes_seq
START WITH 1
INCREMENT BY 1;

-- ^Create CONNECTIONS Table
CREATE TABLE connections (
    connection_id NUMBER PRIMARY KEY,
    sender_id NUMBER NOT NULL,
    receiver_id NUMBER NOT NULL,
    status VARCHAR2(20) 
        CHECK (status IN ('PENDING','ACCEPTED','REJECTED')),
    requested_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_connections_sender
        FOREIGN KEY (sender_id)
        REFERENCES users(user_id),
    CONSTRAINT fk_connections_receiver
        FOREIGN KEY (receiver_id)
        REFERENCES users(user_id)
);

desc connections;
--DROP SEQUENCE connections_seq;
SELECT * FROM connections;
truncate table connections;

ALTER TABLE connections
ADD CONSTRAINT unique_connection_pair
UNIQUE (sender_id, receiver_id);


SELECT connection_id, sender_id, receiver_id, status
FROM connections;



CREATE SEQUENCE connections_seq
START WITH 1
INCREMENT BY 1;

-- ^Create FOLLOWS Table
CREATE TABLE follows (
    follower_id NUMBER NOT NULL,
    following_id NUMBER NOT NULL,
    followed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_follows PRIMARY KEY (follower_id, following_id),
    CONSTRAINT fk_follows_follower
        FOREIGN KEY (follower_id)
        REFERENCES users(user_id),
    CONSTRAINT fk_follows_following
        FOREIGN KEY (following_id)
        REFERENCES users(user_id)
);

desc follows;
-- ^Create NOTIFICATIONS Table
CREATE TABLE notifications (
    notification_id NUMBER PRIMARY KEY,
    user_id NUMBER NOT NULL,
    type VARCHAR2(50),
    message VARCHAR2(255),
    is_read NUMBER(1) DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
);

desc notifications;
--DROP SEQUENCE notifications_seq;


CREATE SEQUENCE notifications_seq
START WITH 1
INCREMENT BY 1;

-- ^Create HASHTAGS Table
CREATE TABLE hashtags (
    hashtag_id NUMBER PRIMARY KEY,
    name VARCHAR2(100) UNIQUE NOT NULL
);

CREATE SEQUENCE hashtags_seq
START WITH 1
INCREMENT BY 1;

-- Create POST_HASHTAGS Table
CREATE TABLE post_hashtags (
    post_id NUMBER NOT NULL,
    hashtag_id NUMBER NOT NULL,
    CONSTRAINT pk_post_hashtags PRIMARY KEY (post_id, hashtag_id),
    CONSTRAINT fk_ph_post
        FOREIGN KEY (post_id)
        REFERENCES posts(post_id),
    CONSTRAINT fk_ph_hashtag
        FOREIGN KEY (hashtag_id)
        REFERENCES hashtags(hashtag_id)
);

CREATE TABLE business_links (
    link_id        NUMBER PRIMARY KEY,
    business_id    NUMBER NOT NULL,
    link_title     VARCHAR2(100) NOT NULL,
    link_url       VARCHAR2(300) NOT NULL,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_business_links_user
    FOREIGN KEY (business_id)
    REFERENCES users(user_id)
);

CREATE SEQUENCE business_links_seq
START WITH 1
INCREMENT BY 1;



SELECT * FROM hashtags;
SELECT * FROM post_hashtags;


SELECT * FROM users;


------------------------------------
--CREATE TABLE users (
--user_id NUMBER PRIMARY KEY,
--email VARCHAR2(100) UNIQUE NOT NULL,
--username VARCHAR2(50) UNIQUE NOT NULL,
--password VARCHAR2(100) NOT NULL,
--role VARCHAR2(20) CHECK (role IN ('PERSONAL','CREATOR','BUSINESS')),
--created_at DATE DEFAULT SYSDATE
--);
--
--CREATE TABLE user_profile (
--profile_id NUMBER PRIMARY KEY,
--user_id NUMBER REFERENCES users(user_id),
--full_name VARCHAR2(100),
--bio VARCHAR2(500),
--location VARCHAR2(100),
--website VARCHAR2(150),
--profile_pic VARCHAR2(200)
--);
--
--CREATE TABLE posts (
--post_id NUMBER PRIMARY KEY,
--user_id NUMBER REFERENCES users(user_id),
--content VARCHAR2(1000),
--hashtags VARCHAR2(300),
--created_at DATE DEFAULT SYSDATE
--);
--
--CREATE TABLE post_likes (
--like_id NUMBER PRIMARY KEY,
--post_id NUMBER REFERENCES posts(post_id),
--user_id NUMBER REFERENCES users(user_id),
--liked_at DATE DEFAULT SYSDATE
--);
--
--CREATE TABLE comments (
--comment_id NUMBER PRIMARY KEY,
--post_id NUMBER REFERENCES posts(post_id),
--user_id NUMBER REFERENCES users(user_id),
--comment_text VARCHAR2(500),
--commented_at DATE DEFAULT SYSDATE
--);
--
--CREATE TABLE connections (
--connection_id NUMBER PRIMARY KEY,
--sender_id NUMBER REFERENCES users(user_id),
--receiver_id NUMBER REFERENCES users(user_id),
--status VARCHAR2(20) CHECK (status IN ('PENDING','ACCEPTED','REJECTED')),
--requested_at DATE DEFAULT SYSDATE
--);
--
--CREATE TABLE follows (
--follow_id NUMBER PRIMARY KEY,
--follower_id NUMBER REFERENCES users(user_id),
--following_id NUMBER REFERENCES users(user_id),
--followed_at DATE DEFAULT SYSDATE
--);
--
--CREATE TABLE notifications (
--notification_id NUMBER PRIMARY KEY,
--user_id NUMBER REFERENCES users(user_id),
--message VARCHAR2(300),
--is_read CHAR(1) DEFAULT 'N',
--created_at DATE DEFAULT SYSDATE
--);
--
--CREATE SEQUENCE users_seq START WITH 1;
--CREATE SEQUENCE profile_seq START WITH 1;
--CREATE SEQUENCE posts_seq START WITH 1;
--CREATE SEQUENCE likes_seq START WITH 1;
--CREATE SEQUENCE comments_seq START WITH 1;
--CREATE SEQUENCE connections_seq START WITH 1;
--CREATE SEQUENCE follows_seq START WITH 1;
--CREATE SEQUENCE notifications_seq START WITH 1;


