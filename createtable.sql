DROP DATABASE IF EXISTS moviedb; 
CREATE DATABASE moviedb;
USE moviedb;

CREATE TABLE movies(
   id VARCHAR(10),
   title VARCHAR(100) NOT NULL,
   year	INTEGER NOT NULL,
   director	VARCHAR(100) NOT NULL,
   PRIMARY KEY (id),
   FULLTEXT(title)
);

CREATE TABLE stars(
	id VARCHAR(10),
	name VARCHAR(100) NOT NULL,
	birthYear INTEGER,
	PRIMARY KEY (id)
);

CREATE TABLE stars_in_movies(
	starId VARCHAR(10) NOT NULL,
	movieID VARCHAR(10) NOT NULL,
	PRIMARY KEY (starId, movieId),
	FOREIGN KEY (movieId) REFERENCES movies (id),  
	FOREIGN KEY (starId) REFERENCES stars (id)
);

CREATE TABLE genres(
	id INTEGER AUTO_INCREMENT,
    name VARCHAR(32) NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE genres_in_movies(
	genreID INTEGER NOT NULL,
    movieID VARCHAR(10) NOT NULL,
    PRIMARY KEY (genreID, movieId),
	FOREIGN KEY (movieId) REFERENCES movies (id),  
	FOREIGN KEY (genreId) REFERENCES genres (id)
);

CREATE TABLE creditcards (
	id VARCHAR(20),
    firstName VARCHAR(50) NOT NULL,
    lastName VARCHAR(50) NOT NULL,
    expiration DATE NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE customers(
	id INTEGER AUTO_INCREMENT,
    firstName VARCHAR(50) NOT NULL,
    lastName VARCHAR(50) NOT NULL,
    ccId VARCHAR(20) NOT NULL,
    address VARCHAR(200) NOT NULL,
    email VARCHAR(50) NOT NULL,
    password VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (ccId) REFERENCES creditcards (id)
);

CREATE TABLE sales(
	id INTEGER AUTO_INCREMENT,
    customerId INTEGER NOT NULL,
    movieID VARCHAR(10) NOT NULL,
    saleDate DATE NOT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (customerID) REFERENCES customers (id),  
    FOREIGN KEY (movieID) REFERENCES movies (id)
);

CREATE TABLE ratings(
	movieID VARCHAR(10) NOT NULL,
    rating FLOAT NOT NULL,
    numVotes INTEGER NOT NULL,
    PRIMARY KEY (movieId),
    FOREIGN KEY (movieId) REFERENCES movies(id)
);