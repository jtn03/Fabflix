# 2025-spring-cs-122b-gas

## General
- **Names:** Jaylene Nguyen & Anna He
- **Project 5 Video Demo Link:** https://www.youtube.com/watch?v=7hV3Gj8_yfo
- **Instruction of deployment:**
    1. Set up master (instance 2) and slave (instance 3) instances along with main instance (instance 1.
    2. Start with the master instance.
    2. (Master only) sure moviedb is populated beforehand.
    2. Clone repository.
    3. (Master only) In the repository file, encrypt passwords with `mvn exec:java -Dexec.cleanupDaemonThreads=false -Dexec.mainClass="movies.UpdateSecurePassword"`
       and `mvn exec:java -Dexec.cleanupDaemonThreads=false -Dexec.mainClass="movies.EmployeeUpdateSecurePassword"`.
    4. Run `mvn package`.
    5. Copy newly built war file with `cp ./target/*.war /var/lib/tomcat/webapps`.
    6. Repeat steps 2,4, and 5 for the slave instance.
    6. Access the website via the tomcat manager: http://INSTANCE1_IP/manager/html
- **Collaborations and Work Distribution:**
    - Jaylene Nguyen: JDBC connection pooling, MySQL master/slave replication, cluster/load balancer
    - Anna He: Full-text search, Autocomplete UI/Search/Cache, Demo video

## Connection Pooling
- *Include the filename/path of all code/configuration files in GitHub of using JDBC Connection Pooling.*
    - Connection pooling: `WebContent/META-INF/context.xml`
    - PreparedStatement files: `src/login.LoginServlet.DashboardLoginServlet.java, src/login.LoginServlet.java, src/movies.MovieListServlet.java, src/movies.PaymentPageServlet.java, 
  src/movies.SAXParserActors.java, src/movies.SAXParserCasts.java, src/movies.SAXParserMains.java, src/movies.ShoppingCartServlet.java, 
  src/movies.SingleMovieServlet.java, src/movies.SingleStarServlet.java`
- *Explain how Connection Pooling is utilized in the Fabflix code.*
    - Configured Tomcat JDBC connection pooling in the `WebContent/META-INF/context.xml` file with the following settings:
      - maxTotal="100" 
      - maxIdle="30" 
      - maxWaitMillis="10000"
    - Whenever DriverManager.getConnection() is called in a servlet, it will use one of the connections in the connection pool 
  instead of creating a new connection every time.
- *Explain how Connection Pooling works with two backend SQL.*
  - Our connection pooling is used to manage database connections across two backend instances: one on the master instance and one on the slave instance.
  - Read/write can be done with the MySQL database on the master instance, while only read can be done on the slave instance.
  - Each of the Tomcat instances can access both backend instances.
  - When a user accesses the website through instance 1's IP, Apache proxies reroute to either the master or slave
  instance using a load balancer. Since users can be rerouted to either instance, sticky sessions are used to maintain cookies 
  on the same server.


## Master/Slave
- *Include the filename/path of all code/configuration files in GitHub of routing queries to Master/Slave SQL.*
  - Config file on the original instance (instance 1): `/etc/apache2/sites-enabled/000-default.conf`
  - Querying files: same files as above in **Connection Pooling** section, `src/movies.AddMovieServlet.java, src/movies.AddStarServlet.java, src/movies.MainPageServlet.jaya, src/movies.MetadataServlet.java`
- *How read/write requests were routed to Master/Slave SQL?*
  - Read requests can be routed to either master or slave instance, since any information in the database from the master database is in the slave instance.
  - Write requests will only be routed to the master instance, since changes will propagate to the MySQL database in the slave instance. If any write requests
  were made to the slave instance, changes will NOT be propagated to its master, which is why write requests are restricted to
  the master instance only.

---
# Past Progress
## Contributions
**Project 1:**
- Jaylene Nguyen: movies.Movie List page (servlet, html, .js), Single movies.Movie page (servlet, .js), Demo video
- Anna He: Single Star page ((servlet, html, .js), Single movies.Movie page (servlet, html, .js), Database creation

**Project 2:**
- Jaylene Nguyen: Login Page (servlet, html, .js), Main Page browsing (servlet, html, .js), movies.Movie List sorting (servlet, html, .js), movies.Movie List pagination (servlet, html, .js), Single Star extension (servlet, html, .js), Single movies.Movie extension (servlet, html, .js)
- Anna He: Main Page searching (servlet, html, .js), movies.Movie List searching (servlet, html, .js), movies.Movie List caching (servlet, html.js), Shopping Cart Page (servlet, html, .js), Payment Page (servlet, html, .js), Demo video

**Project 3:**
- Jaylene Nguyen: adding reCAPTCHA, adding HTTPS, Employee Dashboard, Demo video
- Anna He: using PreparedStatement, using Encrypted Password, XML parsing


## Substring Matching Design
We utilized "LIKE" in movies.MovieListServlet.java for movie title, director, and star. The substring can be anywhere in the string (beginning, middle, end). For example: "AND m.title LIKE %term%".

## PreparedStatement File Usages
* src/login.LoginServlet.DashboardLoginServlet.java
* src/login.LoginServlet.java
* src/movies.MovieListServlet.java
* src/movies.PaymentPageServlet.java
* src/movies.SAXParserActors.java
* src/movies.SAXParserCasts.java
* src/movies.SAXParserMains.java
* src/movies.ShoppingCartServlet.java
* src/movies.SingleMovieServlet.java
* src/movies.SingleStarServlet.java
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
  With the naive approach of just parsing each XML file, checking to see if they are duplicates, and inserting into the database one after another, the time comes out to 2 minutes and 57 seconds.

- Strategy #1: Threading -> 2:10
  With adding the strategy of threading, we were able to parse the main and actor XML files at the same time. This method cut our running time by 47 seconds for a total of 2 minutes and 10 seconds!

- Strategy #2: Batch inserts -> 1:57
  We noticed that the actor XML file took longer than the main XML file, so we wanted to reduce the running time of that thread. With adding the strategy of batch inserts, we were able to make the actors XML file parse faster, cutting the overall running time to 1 minute and 57 seconds!
