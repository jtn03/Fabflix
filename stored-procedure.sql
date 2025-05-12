DELIMITER $$
DROP PROCEDURE IF EXISTS add_star;
CREATE PROCEDURE add_star (IN p_name VARCHAR(100), IN p_birthYear INT)
    BEGIN
        DECLARE next_id VARCHAR(10);
        DECLARE max_id INT;
        SELECT MAX(CAST(SUBSTRING(id, 3) AS UNSIGNED)) INTO max_id
        FROM stars
        WHERE id LIKE "nm%";

        -- New star id
        SET max_id = max_id + 1;
        SET next_id = CONCAT("nm", LPAD(max_id, 7, "0"));

        -- Insert new star
        INSERT INTO stars (id, name, birthYear)
        VALUES (next_id, p_name, p_birthYear);
        SELECT next_id AS new_id;
    END $$


CREATE PROCEDURE add_movie(IN p_title VARCHAR(100), IN p_year INT,
                            IN p_director VARCHAR(100), IN p_star VARCHAR(100),
                            IN p_birthYear INT, IN p_genre VARCHAR(32),
                            OUT out_status VARCHAR(10))
    BEGIN
        DECLARE movie_exists INT DEFAULT 0;
        DECLARE star_exists INT DEFAULT 0;
        DECLARE genre_exists INT DEFAULT 0;
        DECLARE next_movieId VARCHAR(10);
        DECLARE next_starId VARCHAR(10);
        DECLARE next_genreId INT;
        DECLARE max_movieId INT;
        DECLARE max_starId INT;

        DECLARE EXIT HANDLER FOR SQLEXCEPTION
            BEGIN
                ROLLBACK;
                    SET out_status = "ERROR";
            END;

        START TRANSACTION;
        -- Check if movie exists
        SELECT COUNT(*) INTO movie_exists
        FROM movies
        WHERE title = p_title AND year = p_year AND director = p_director;

        IF movie_exists > 0
           THEN ROLLBACK;
           SET out_status = "DUPLICATE";
        ELSE   -- New movie id
            SELECT MAX(CAST(SUBSTRING(id, 3) AS UNSIGNED)) INTO max_movieId
            FROM movies
            WHERE id LIKE "tt%";
            SET max_movieId = max_movieId + 1;
            SET next_movieId = CONCAT("tt", LPAD(max_movieId, 7, "0"));

            -- Check if star exists
            SELECT COUNT(*) INTO star_exists
            FROM stars
            WHERE name = p_star;

            IF star_exists > 0
                -- Use existing star (pick 1 if multiple)
                THEN SELECT id into next_starId
                FROM stars
                WHERE name = p_star
                LIMIT 1;
            ELSE   -- New star id
                SELECT MAX(CAST(SUBSTRING(id, 3) AS UNSIGNED)) INTO max_starId
                FROM stars
                WHERE id LIKE "nm%";
                SET max_starId = max_starId + 1;
                SET next_starId = CONCAT("nm", LPAD(max_starId, 7, "0"));

                -- Insert new star
                INSERT INTO stars (id, name, birthYear)
                VALUES (next_starId, p_star, p_birthYear);
            END IF;

            -- Check if genre exists
            SELECT COUNT(*) INTO genre_exists
            FROM genres
            WHERE name = p_genre;

            IF genre_exists > 0
                -- Use genre
                THEN SELECT id into next_genreId
                FROM genres
                WHERE name = p_genre;
            ELSE   -- New genre id
                SELECT MAX(id) + 1 INTO next_genreId
                FROM genres;

                -- Insert new genre
                INSERT INTO genres (id, name)
                VALUES (next_genreId, p_genre);
            END IF;

            -- Insert new movie and related tables
            INSERT INTO movies (id, title, year, director)
            VALUES (next_movieId, p_title, p_year, p_director);
            INSERT INTO stars_in_movies (starId, movieId)
            VALUES (next_starId, next_movieId);
            INSERT INTO genres_in_movies (genreId, movieId)
            VALUES (next_genreId, next_movieId);
            INSERT INTO ratings (movieId, rating, numVotes)
            VALUES (next_movieId, 0, 1);

            SELECT next_movieId AS new_movieId, next_starId AS new_starId, next_genreId AS new_genreId;
            -- Mark insertion as a success
            COMMIT;
            SET out_status = "SUCCESS";
        END IF;
    END $$


DELIMITER ;