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


/**
 * Retrieve parameter from request URL, matching by parameter name
 * @param target String
 * @returns {*}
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

function handleResult(resultData) {

    console.log("handleResult: populating movie info from resultData");

    // populate the movie info h3
    // find the empty h3 body by id "movie_info"
    let movieInfoElement = jQuery("#movie_info");

    let starsStr = resultData[0]["movie_stars"];
    let starsArray = starsStr.split(", ");
    let starsLinks = starsArray.map((star) => {
        let [star_id, star_name] = star.split(":")
        return '<a href="single-star.html?id=' + star_id + '">' + star_name + '</a>';
    });

    let genresStr = resultData[0]["movie_genres"];
    let genresArray = genresStr.split(", ");
    genresArray.sort();
    let genresLinks = genresArray.map((genre) => {
        let [genre_id, genre_name] = genre.split(":")
        return '<a href="single-'
    });

    // append two html <p> created to the h3 body, which will refresh the page
    movieInfoElement.append("<p>Title: " + resultData[0]["movie_title"] + "</p>" +
        "<p>Year: " + resultData[0]["movie_year"] + "</p>" +
        "<p>Director: " + resultData[0]["movie_director"] + "</p>" +
        "<p>Genres: " + resultData[0]["movie_genres"] + "</p>" +
        "<p>Stars: " + starsLinks.join(", ") + "</p>" +
        "<p>Rating: " + resultData[0]["movie_rating"] + "</p>");
}

function addButton() {
    let movieId = getParameterByName('id');
    jQuery.ajax({
        method: "POST",
        url: "api/shopping-cart",
        data: {
            action: "add",
            movieId: movieId,
            movieQuantity: 0
        },
        success: () => alert("Add to cart was successful!")
    });
}

function checkout() {
    window.location.href = "shopping-cart.html";
}

/**
 * Once this .js is loaded, following scripts will be executed by the browser\
 */

// Get id from URL
let movieId = getParameterByName('id');

// Makes the HTTP GET request and registers on success callback function handleResult
jQuery.ajax({
    dataType: "json",  // Setting return data type
    method: "GET",// Setting request method
    url: "api/single-movie?id=" + movieId,
    success: (resultData) => handleResult(resultData)
});