## 2025-spring-cs-122b-gas

## Demo Link
https://youtu.be/Eq9eGG3ma6E

## Contributions

Project 4:
- Jaylene Nguyen: Connection Pooling, Master/Slave, Load balancing
- Anna He: Full-text Search, Autocomplete, Demo video

Project 3:
- Jaylene Nguyen: adding reCAPTCHA, adding HTTPS, Employee Dashboard, Demo video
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

## Parsing Conditions
Filtering of the data was based off of many factors. For mains243.xml, we filtered out titles that were labeled "NKT", also if they were null or empty. We filtered out movies with years such as "19yy". We also filtered out movies with no directors or "Unknown" directors. For genres, we filtered out duplicate genres. We also filtered out movies that had no genres. For actors63.xml, we filtered out duplicate stars based on their stage name. For casts124.xml, we filtered out stars to be parsed in stars_in_movies if they do not appear in actors or movies.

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
Report is based off running the parser locally.
- Naive Approach -> 2:57  
With the naive approach of just parsing each XML file, checking to see if they are duplicates, and inserting into the database one after another, the time comes out to 2 minutes and 57 seconds.

- Strategy #1: Threading -> 2:10  
With adding the strategy of threading, we were able to parse the main and actor XML files at the same time. This method cut our running time by 47 seconds for a total of 2 minutes and 10 seconds!

- Strategy #2: Batch inserts -> 1:57  
We noticed that the actor XML file took longer than the main XML file, so we wanted to reduce the running time of that thread. With adding the strategy of batch inserts, we were able to make the actors XML file parse faster, cutting the overall running time to 1 minute and 57 seconds!
