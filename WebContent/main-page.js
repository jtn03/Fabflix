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

/**
 * Handles the data returned by the API, read the jsonObject and populate data into html elements
 * @param resultData jsonObject
 */

function handleResult(resultData) {
    console.log("handleResult: populating genres from resultData and titles");

    // Populate the genre container
    // Find the empty container body by id "genre_list"
    let genreListBodyElement = jQuery("#genre_list");
    for (let i=0; i < resultData.length; i++) {
        let genreId = resultData[i]["genre_id"]
        let genreName = resultData[i]["genre_name"]

        let genreListElement = jQuery("<a>")
            .attr("href", "movie-list.html?genre=" + genreId)
            .attr("class", "text-primary m-2")
            .text(genreName);
        genreListBodyElement.append(genreListElement);
    }


    // Populate the title container
    let titleListBodyElement = jQuery("#title_list");

    // Alphabet prefix
    const alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    for (let i=0; i < alphabet.length; i++) {
        let letter = alphabet.charAt(i)

        let titleListAlphaElement = jQuery("<a>")
            .attr("href", "movie-list.html?prefix=" + letter)
            .attr("class", "text-primary m-2")
            .text(letter);
        titleListBodyElement.append(titleListAlphaElement);
    }

    // Number prefix
    for (let i=0; i <= 9; i++) {
        let titleListNumElement = jQuery("<a>")
            .attr("href", "movie-list.html?prefix=" + i)
            .attr("class", "text-primary m-2")
            .text(i.toString());
        titleListBodyElement.append(titleListNumElement);
    }

    // "*" prefix
    titleListBodyElement.append(jQuery("<a>")
            .attr("href", "movie-list.html?prefix=*")
            .attr("class", "text-primary m-2")
            .text("*"));
}

// Make the initial request to load the genres

jQuery.ajax({
    dataType: "json",  // Setting return data type
    method: "GET",  // Setting request method
    url: "api/main-page",  // Request URL for main page
    success: (resultData) => handleResult(resultData),  // Callback function to handle data
});