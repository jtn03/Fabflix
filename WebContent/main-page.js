/**
 * This example is following frontend and backend separation.
 *
 * Before this .js is loaded, the html skeleton is created.
 *
 * This .js performs three steps:
 *      1. Get parameter from request URL so it know which id to look for
 *      2. Use jQuery to talk to backend API to get the json data.
 *      3. Populate the data to correct html elements.
 */

/*
 * Handles the data returned by the API, read the jsonObject and populate data into html elements
 * @param resultData jsonObject

 */

jQuery("#searchForm").submit(function (event) {
    event.preventDefault(); // Prevent form submission (page reload)

    // Get search parameters from form inputs
    let title = jQuery("#searchTitle").val().trim();
    let year = jQuery("#searchYear").val().trim();
    let director = jQuery("#searchDirector").val().trim();
    let star = jQuery("#searchStar").val().trim();

    console.log("This is the title: ", title);
    console.log("This is the year: ", year)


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

// Make the initial request to load the movie list
/*
jQuery.ajax({
    dataType: "json",  // Setting return data type
    method: "GET",  // Setting request method
    url: "api/main-page",  // Request URL for all movies
    success: (resultData) => handleResult(resultData),  // Callback function to handle data
});
 */