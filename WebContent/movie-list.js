/**
 * This example is following frontend and backend separation.
 *
 * Before this .js is loaded, the html skeleton is created.
 *
 * This .js performs two steps:
 *      1. Use jQuery to talk to backend API to get the json data.
 *      2. Populate the data to correct html elements.
 */

// Global variables to track pagination state
let currentPage = 1;
let itemsPerPage = 10;
let currentSort = "title_asc_rating_asc"; // Initial sorting
let previousResultsCount = -1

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

    // Clear table for each update
    $("#movie_table_body").empty();

    // Extract page info and movies from the response
    const pageInfo = resultData["page_info"]
    const movies = resultData["movies"];
    const moviesCount = movies.length;

    // Update pagination info
    if (pageInfo) {
        currentPage = pageInfo["page"];
        itemsPerPage = pageInfo["limit"];
        if (pageInfo["sort"]) {
            currentSort = pageInfo["sort"];
        }
    }

    const isLastPage = moviesCount < itemsPerPage ||
        (moviesCount === 0);

    // Store current count for next comparison
    previousResultsCount = moviesCount;

    // Update UI elements to match server state
    $('#movies_per_page').val(itemsPerPage);
    $('#sortOption').val(currentSort);


    // Populate the movie table
    // Find the empty table body by id "movie_table_body"
    let movieTableBodyElement = jQuery("#movie_table_body");

    // Iterate through movies array
    for (let i = 0; i < movies.length; i++) {
        // Concatenate the html tags with movie jsonObject
        let rowHTML = "";
        rowHTML += "<tr>";
        rowHTML +=
            "<th>" +
            // Add a link to single-movie.html with id passed with GET url parameter
            '<a href="single-movie.html?id=' + movies[i]['movie_id'] + '">'
            + movies[i]["movie_title"] +     // display movie_title for the link text
            '</a>' +
            "</th>";
        rowHTML += "<th>" + movies[i]["movie_year"] + "</th>";
        rowHTML += "<th>" + movies[i]["movie_director"] + "</th>";

        let genreList = movies[i]["first3_genres"];
        rowHTML +=
            "<th>" +
            genreList.map((genre) => {
                return '<a href="movie-list.html?genre=' + genre["genre_id"] + '">'
                    + genre["genre_name"] + '</a>';
            }).join(", ");
        rowHTML += "</th>";

        let starList = movies[i]["first3_stars"];
        rowHTML +=
            "<th>" +
            starList.map((star) => {
                return '<a href="single-star.html?id=' + star["star_id"] + '">'
                    + star["star_name"] + '</a>';
            }).join(", ");
        rowHTML += "</th>";

        rowHTML += "<th>" + movies[i]["rating"] + "</th>";
        rowHTML += "<th>" + `<button class="btn btn-dark" onclick="addButton('${movies[i]["movie_id"]}')" style="background-color: #FC8EAC;">Add</button>` + "</th>";
        rowHTML += "</tr>";

        // Append the row created to the table body, which will refresh the page
        movieTableBodyElement.append(rowHTML);
    }

    // Update pagination buttons state
    updatePaginationButtons(isLastPage);
}

// Function to update pagination buttons state
function updatePaginationButtons(isLastPage) {
    $("#current-page").text(currentPage);

    // Disable previous button if on first page
    if (currentPage === 1) {
        $("#prev-page").addClass("disabled");
    } else {
        $("#prev-page").removeClass("disabled");
    }

    // Disable next button if no more results
    if (isLastPage) {
        $("#next-page").addClass("disabled");
    } else {
        $("#next-page").removeClass("disabled");
    }
}

function addButton(movieId) {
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

// Function to fetch movies with current parameters
function fetchMovies() {
    // Get and prepare parameters
    let fulltext = getParameterByName("fulltext");
    let query = getParameterByName("query");
    let title = getParameterByName("title");
    let year = getParameterByName("year");
    let director = getParameterByName("director");
    let star = getParameterByName("star");
    let restore = getParameterByName("restore");
    let genre = getParameterByName("genre");
    let prefix = getParameterByName("prefix");

    let urlParams = new URLSearchParams();
    if (fulltext) {
        urlParams.append("fulltext", fulltext);
    }
    if (query) {
        urlParams.append("query", query);
    }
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

    // Add pagination and sorting parameters
    urlParams.append("page", currentPage);
    urlParams.append("limit", itemsPerPage);
    urlParams.append("sort", currentSort);

    // Make AJAX call
    jQuery.ajax({
        dataType: "json", // Setting return data type
        method: "GET", // Setting request method
        url: "api/movielist" + "?" + urlParams.toString(), // Setting request url, which is mapped by MovieListServlet
        success: (resultData) => handleMovieListResult(resultData) // Setting callback function to handle data returned successfully
    });
}

// Event handlers for pagination and sorting
jQuery(document).ready(function() {
    // Initialize dropdown values
    $('#movies_per_page').val(itemsPerPage);
    $('#sortOption').val(currentSort);

    // Handle page size change
    $('#movies_per_page').change(function() {
        itemsPerPage = parseInt($(this).val());
        currentPage = 1; // Reset to first page when changing items per page
    });

    // Handle sort option change
    $('#sortOption').change(function() {
        currentSort = $(this).val();
        currentPage = 1; // Reset to first page when changing sort order
    });

    // Apply changes button
    $('#update_sorting').click(function(e) {
        e.preventDefault();
        currentPage = 1; // Reset to first page when preferences change
        fetchMovies();
    });

    // Previous page button
    $('#prev-page').click(function(e) {
        e.preventDefault();
        if (currentPage > 1) {
            currentPage--;
            fetchMovies();
        }
    });

    // Next page button
    $('#next-page').click(function(e) {
        e.preventDefault();
        if (!$('#next-page').hasClass('disabled')) {
            currentPage++;
            fetchMovies();
        }
    });

    // Initial fetch
    fetchMovies();
});

// Handle search form submission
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
});