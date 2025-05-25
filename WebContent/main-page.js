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
    let fulltext = jQuery("#autocomplete").val().trim();

    let urlParams = new URLSearchParams();
    if (fulltext) {
        urlParams.append("fulltext", fulltext);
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

function handleLookup(query, doneCallback) {
    console.log("autocomplete initiated")

    if (sessionStorage.getItem(query)) {
        console.log("suggestion from frontend cache")
        let cachedData = JSON.parse(sessionStorage.getItem(query));
        handleLookupAjaxSuccess(cachedData, query, doneCallback);
        return;
    }

    // sending the HTTP GET request to the Java Servlet endpoint hero-suggestion
    // with the query data
    console.log("suggestion from backend server")
    let urlParams = new URLSearchParams();
    urlParams.append("query", query);

    jQuery.ajax({
        "method": "GET",
        url: "api/movielist" + "?" + urlParams.toString(),
        "success": function(data) {
            handleLookupAjaxSuccess(data, query, doneCallback)
        },
        error: function(errorData) {
            console.log("lookup ajax error")
            console.log(errorData)
        }
    })

}

function handleLookupAjaxSuccess(data, query, doneCallback) {
    const jsonData = data
    console.log(jsonData)
    // TODO: if you want to cache the result into a global variable you can do it here
    if (!sessionStorage.getItem(query)) {
        sessionStorage.setItem(query, JSON.stringify(jsonData));
    }

    // call the callback function provided by the autocomplete library
    // add "{suggestions: jsonData}" to satisfy the library response format according to
    //   the "Response Format" section in documentation
    doneCallback( { suggestions: jsonData } );
}

function handleSelectSuggestion(suggestion) {
    window.location.href = "single-movie.html?id=" + suggestion["data"]["movie_id"];
}

function handleNormalSearch(query) {
    let urlParams = new URLSearchParams();
    if (fulltext) {
        urlParams.append("fulltext", query);
    }
    // Redirect to the Movie List Page with search parameters
    window.location.href = "movie-list.html?" + urlParams.toString();
    // Make the API request with search parameters
}

// Make the initial request to load the genres

jQuery.ajax({
    dataType: "json",  // Setting return data type
    method: "GET",  // Setting request method
    url: "api/main-page",  // Request URL for main page
    success: (resultData) => handleResult(resultData),  // Callback function to handle data
});

$('#autocomplete').autocomplete({
    lookup: function (query, doneCallback) {
        handleLookup(query, doneCallback)
    },
    onSelect: function(suggestion) {
        handleSelectSuggestion(suggestion)
    },
    // set delay time
    deferRequestBy: 300,
    minChars: 3
    // there are some other parameters that you might want to use to satisfy all the requirements
    // TODO: add other parameters, such as minimum characters
})

$('#autocomplete').keypress(function(event) {
    // keyCode 13 is the enter key
    if (event.keyCode == 13) {
        // pass the value of the input box to the handler function
        handleNormalSearch($('#autocomplete').val())
    }
})