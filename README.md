## 2025-spring-cs-122b-gas

## Demo Link
https://youtu.be/smUhRIVc9-g

## Contributions
Project 3:
- Jaylene Nguyen: adding reCAPTCHA, adding HTTPS, Employee Dashboard, Stored Procedure, Demo video
- Anna He: using PreparedStatement, using Encrypted Password, XML parsing

Project 2:
- Jaylene Nguyen: Login Page (servlet, html, .js), Main Page browsing (servlet, html, .js), Movie List sorting (servlet, html, .js), Movie List pagination (servlet, html, .js), Single Star extension (servlet, html, .js), Single Movie extension (servlet, html, .js)
- Anna He: Main Page searching (servlet, html, .js), Movie List searching (servlet, html, .js), Movie List caching (servlet, html.js), Shopping Cart Page (servlet, html, .js), Payment Page (servlet, html, .js), Demo video

Project 1:
- Jaylene Nguyen: Movie List page (servlet, html, .js), Single Movie page (servlet, .js), Demo video
- Anna He: Single Star page ((servlet, html, .js), Single Movie page (servlet, html, .js), Database creation

## Substring Matching Design
We utilized "LIKE" in MovieListServlet.java for movie title, director, and star. The substring can be anywhere in the string (beginning, middle, end). For example: "AND m.title LIKE %term%". 

## PreparedStatement File Usages
LoginServlet, MainPageServlet, PaymentPageServlet, MovieListServlet, ShoppingCartServlet, SingleMovieServlet, SingleStarServlet, SAXParserActors, SAXParserCasts, SAXParserMains

## XML Parsing Inconsistency Data Report
- Inserted 5983 stars
- 880 duplicate stars
- Inserted 8569 movies
- 30 duplicate movies
- 3516 inconsistent movies
- Inserted 138 genres
- Inserted 9612 genres_in_movies
- Inserted 19616 stars_in_movies
- 20736 stars not found

## XML Parsing Optimization Strategies
- Naive Approach -> 2:57
- Strategy #1: Threading -> 2:10
