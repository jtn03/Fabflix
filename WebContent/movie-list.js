/**
 * This example is following frontend and backend separation.
 *
 * Before this .js is loaded, the html skeleton is created.
 *
 * This .js performs two steps:
 *      1. Use jQuery to talk to backend API to get the json data.
 *      2. Populate the data to correct html elements.
 */

function getParameterByName(target) {
    // Get request URL
    let url = window.location.href;
    // Encode target parameter name to url encoding
    target = target.replace(/[\[\]]/g, "\\$&");

    // Ues regular expression to find matched parameter value
    let regex = new RegExp("[?&]" + target + "(=([^&#]*)|&|#|$)"),
        results = regex.exec(url);
    if (!results) return null;
    if (!results[2]) return '';

    // Return the decoded parameter value
    return decodeURIComponent(results[2].replace(/\+/g, " "));
}

/**
 * Handles the data returned by the API, read the jsonObject and populate data into html elements
 * @param resultData jsonObject
 */
function handleMovieListResult(resultData) {
    console.log("handleMovieListResult: populating movie table from resultData");

    // Populate the movie table
    // Find the empty table body by id "movie_table_body"
    let movieTableBodyElement = jQuery("#movie_table_body");

    // Iterate through resultData, no more than 20 entries
    for (let i = 0; i < Math.min(20, resultData.length); i++) {

        // Concatenate the html tags with resultData jsonObject
        let rowHTML = "";
        rowHTML += "<tr>";
        rowHTML +=
            "<th>" +
            // Add a link to single-movie.html with id passed with GET url parameter
            '<a href="single-movie.html?id=' + resultData[i]['movie_id'] + '">'
            + resultData[i]["movie_title"] +     // display movie_title for the link text
            '</a>' +
            "</th>";
        rowHTML += "<th>" + resultData[i]["movie_year"] + "</th>";
        rowHTML += "<th>" + resultData[i]["movie_director"] + "</th>";
        // rowHTML += "<th>" + resultData[i]["first3_genres"].join(", ") + "</th>";
        let genreList = resultData[i]["first3_genres"];
        rowHTML +=
            "<th>" +
            genreList.map((genre) => {
                return '<a href="movie-list.html?genre=' + genre["genre_id"] + '">'
                    + genre["genre_name"] + '</a>';
            }).join(", ");
        rowHTML += "</th>";

        let starList = resultData[i]["first3_stars"];
        rowHTML +=
            "<th>" +
            starList.map((star) => {
            return '<a href="single-star.html?id=' + star["star_id"] + '">'
                + star["star_name"] + '</a>';
            }).join(", ");
        rowHTML += "</th>";

        rowHTML += "<th>" + resultData[i]["rating"] + "</th>";
        rowHTML += "</tr>";

        // Append the row created to the table body, which will refresh the page
        movieTableBodyElement.append(rowHTML);
    }
}

jQuery("#searchForm").submit(function (event) {
    event.preventDefault(); // Prevent form submission (page reload)

    // Get search parameters from form inputs
    let title = jQuery("#searchTitle").val().trim();
    let year = jQuery("#searchYear").val().trim();
    let director = jQuery("#searchDirector").val().trim();
    let star = jQuery("#searchStar").val().trim();


    let urlParams = new URLSearchParams();
    if (title) {
        urlParams.append("title", title);
    }
    if (year) {
        urlParams.append("year", year);
    }
    if (director) {
        urlParams.append("director", director);
    }
    if (star) {
        urlParams.append("star", star);
    }


    // Redirect to the Movie List Page with search parameters
    window.location.href = "movie-list.html?" + urlParams.toString();
    // Make the API request with search parameters
});

/**
 * Once this .js is loaded, following scripts will be executed by the browser
 */

let title = getParameterByName("title");
let year = getParameterByName("year");
let director = getParameterByName("director");
let star = getParameterByName("star")
let restore = getParameterByName("restore");
let genre = getParameterByName("genre");
let prefix = getParameterByName("prefix");

let urlParams = new URLSearchParams();
if (title) {
    urlParams.append("title", title);
}
if (year) {
    urlParams.append("year", year);
}
if (director) {
    urlParams.append("director", director);
}
if (star) {
    urlParams.append("star", star);
}
if (restore) {
    urlParams.append("restore", restore);
}
if (genre) {
    urlParams.append("genre", genre);
}
if (prefix) {
    urlParams.append("prefix", prefix);
}

jQuery.ajax({
    dataType: "json", // Setting return data type
    method: "GET", // Setting request method
    url: "api/movielist" + "?" + urlParams.toString(), // Setting request url, which is mapped by MovieListServlet in MovieListServlet.java
    success: (resultData) => handleMovieListResult(resultData) // Setting callback function to handle data returned successfully by the MovieListServlet
});