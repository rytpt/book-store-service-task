INSERT INTO EMPLOYEES (BIRTH_DATE, EMAIL, NAME, PASSWORD, PHONE)
VALUES ('1990-05-15', 'john.doe@email.com', 'John Doe', '$2a$10$T7/OhPSYaP0t.tuiatFeF.ORsEYmvxuYor9Vt8dvodBXAtGu9hXDG', '555-123-4567'),
       ('1985-09-20', 'jane.smith@email.com', 'Jane Smith', '$2a$10$R5LcLRMLmcI2yuCdeBPBm.GyNkQ6Nz5zaZM4ob3j32R2iKzApLn1a', '555-987-6543'),
       ('1978-03-08', 'bob.jones@email.com', 'Bob Jones', '$2a$10$Q1cTQqx7ndhoqlk9j1DzDueTtfv4KUDsBd5oryPvUkoIDhCWgSzhq', '555-321-6789'),
       ('1982-11-25', 'alice.white@email.com', 'Alice White', '$2a$10$fUGvRIjmZLzh7b9m2QFhU.TwIdu5lhDkPUSX86vdisrDEO4YpMiSK', '555-876-5432'),
       ('1995-07-12', 'mike.wilson@email.com', 'Mike Wilson', '$2a$10$mVWG2ChDXAhPWTbh4YWdc.ig4pt6THxe1XKcT59.zE8AxVhbprFwm', '555-234-5678'),
       ('1989-01-30', 'sara.brown@email.com', 'Sara Brown', '$2a$10$x9j0sEUKm89VfDcY0rR5O.YKC8n/NaEq1vSoYj2/3hMa9Iir855C6', '555-876-5433'),
       ('1975-06-18', 'tom.jenkins@email.com', 'Tom Jenkins', '$2a$10$XP59OX5f7oWDpbPkGH0lc.j/zN1jdF9ConU1sA.izZWgv18Zvr63O', '555-345-6789'),
       ('1987-12-04', 'lisa.taylor@email.com', 'Lisa Taylor', '$2a$10$q2OEDJDx6T7Ye3edkQSp0eaC6Mfgj2Q4PhFGx.ldGisMg.zHzpLre', '555-789-0123'),
       ('1992-08-22', 'david.wright@email.com', 'David Wright', '$2a$10$PLAwh.RD2mK.iRAWYb1BUu.hHDMCdhvfUnSp9AHidahPrQ218qgyC', '555-456-7890'),
       ('1980-04-10', 'emily.harris@email.com', 'Emily Harris', '$2a$10$xAjRuvEXHV0rPrpaJcgGFeY/9wKtqOsP48XAVRFEU.wOmk1KZ5k76', '555-098-7654');

INSERT INTO CLIENTS (BALANCE, EMAIL, NAME, PASSWORD)
VALUES (1000.00, 'client1@example.com', 'Medelyn Wright', '$2a$10$jneaxlTbaVR3GoxEKCR9BeIrEcsylAJWPGI7j96Klm68ZdCq3UvgK'),
       (1500.50, 'client2@example.com', 'Landon Phillips', '$2a$10$.2Nvy5Rb0LEt5kruuiHI7ey0K6zQ8R5RcC1dGWBaSoQMOpv7jDbiy'),
       (800.75, 'client3@example.com', 'Harmony Mason', '$2a$10$/HQDcpWM412f4ic683tRTeVNRgvW9zb13ccWpWsAee.LKtqvVTa0e'),
       (1200.25, 'client4@example.com', 'Archer Harper', '$2a$10$vBhf/FFaE6UR5gKp/Oep.uFWuIrRLTdf4mJcKr6S3KEpK4qdyUP3G'),
       (900.80, 'client5@example.com', 'Kira Jacobs', '$2a$10$Yge1gG0y8HWr3aKRhqOZuOvvjNk4y0TjAs4uO4Fdu09FLbyyoSUFe'),
       (1100.60, 'client6@example.com', 'Maximus Kelly', '$2a$10$nabxVKC39xCifFSO4Wb6.Om0OJY9EvYP6lTUbmZ82afQ1V/BWYiHy'),
       (1300.45, 'client7@example.com', 'Sierra Mitchell', '$2a$10$0wyYJ/Q/E677nwEu5Nx6he3RDXplQ19cDs/pu63J1mjP5mTZrCu/O'),
       (950.30, 'client8@example.com', 'Quinton Saunders', '$2a$10$A8rtJfUOerlMiAV8/EkEZOIsi7/GO9x3bzXy8NPJqVlGi.FOihSTu'),
       (1050.90, 'client9@example.com', 'Amina Clarke', '$2a$10$4vNFdXap0b9OTBm7csCJk.RQoDS81ig28soDoY3xBZ3zJ2VlSBadm'),
       (880.20, 'client10@example.com', 'Bryson Chavez', '$2a$10$Q9G7SSjjkr9a2pL9geIqVeav1hD71weMVwqiUrSHOMnQUF2gKyPLW');

INSERT INTO BOOKS (name, genre, age_group, price, publication_year, author, number_of_pages, characteristics,description, language)
VALUES ('The Hidden Treasure', 'Adventure', 'ADULT', 24.99, '2018-05-15', 'Emily White', 400, 'Mysterious journey','An enthralling adventure of discovery', 'ENGLISH'),
       ('Echoes of Eternity', 'Fantasy', 'TEEN', 16.50, '2011-01-15', 'Daniel Black', 350, 'Magical realms', 'A spellbinding tale of magic and destiny', 'ENGLISH'),
       ('Whispers in the Shadows', 'Mystery', 'ADULT', 29.95, '2018-08-11', 'Sophia Green', 450, 'Intriguing suspense','A gripping mystery that keeps you guessing', 'ENGLISH'),
       ('The Starlight Sonata', 'Romance', 'ADULT', 21.75, '2011-05-15', 'Michael Rose', 320, 'Heartwarming love story','A beautiful journey of love and passion', 'ENGLISH'),
       ('Beyond the Horizon', 'Science Fiction', 'CHILD', 18.99, '2004-05-15', 'Alex Carter', 280,'Interstellar adventure', 'An epic sci-fi adventure beyond the stars', 'ENGLISH'),
       ('Dancing with Shadows', 'Thriller', 'ADULT', 26.50, '2015-05-15', 'Olivia Smith', 380, 'Suspenseful twists','A thrilling tale of danger and intrigue', 'ENGLISH'),
       ('Voices in the Wind', 'Historical Fiction', 'ADULT', 32.00, '2017-05-15', 'William Turner', 500,'Rich historical setting', 'A compelling journey through time', 'ENGLISH'),
       ('Serenade of Souls', 'Fantasy', 'TEEN', 15.99, '2013-05-15', 'Isabella Reed', 330, 'Enchanting realms','A magical fantasy filled with wonder', 'ENGLISH'),
       ('Silent Whispers', 'Mystery', 'ADULT', 27.50, '2021-05-15', 'Benjamin Hall', 420, 'Intricate detective work','A mystery that keeps you on the edge', 'ENGLISH'),
       ('Whirlwind Romance', 'Romance', 'OTHER', 23.25, '2022-05-15', 'Emma Turner', 360, 'Passionate love affair','A romance that sweeps you off your feet', 'ENGLISH');
