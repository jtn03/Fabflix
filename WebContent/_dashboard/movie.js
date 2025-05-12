let add_movie_form = $("#add_movie_form");

/**
 * Handle the data returned by AddStarServlet
 * @param resultDataString jsonObject
 */
function handleAddMovieResult(resultDataString) {
    let resultDataJson = JSON.parse(resultDataString);

    console.log("handle add movie response");
    console.log(resultDataJson);
    console.log(resultDataJson["status"]);

    // If add movie succeeds, it will update the page with details
    let newMovie;
    if (resultDataJson["status"] === "success") {
        newMovie = "Success! movieID: " + resultDataJson["new_movieId"] +
            ", starID: " + resultDataJson["new_starId"] +
            ", genreID: " + resultDataJson["new_genreId"];

        // Append the new message after existing content
        let currentMovieDetails = $("#add_movie_details").html();
        if (currentMovieDetails && currentMovieDetails.trim() !== "") {
            // Add to existing content
            $("#add_movie_details").html(currentMovieDetails + "<br><br>" + newMovie);
        } else {
            $("#add_movie_details").html(newMovie);
        }

    } else if (resultDataJson["status"] === "duplicate") {
        // Duplicate movie attempted to be inserted
        // Append the new message after existing content
        let currentMovieDetails = $("#add_movie_details").html();
        if (currentMovieDetails && currentMovieDetails.trim() !== "") {
            // Add to existing content
            $("#add_movie_details").html(currentMovieDetails + "<br><br>" + resultDataJson["message"]);
        } else {
            $("#add_movie_details").html(resultDataJson["message"]);
        }

    } else {
        // If login fails, the web page will display
        // error messages on <div> with id "add_movie_error_message"
        console.log("show error message");
        console.log(resultDataJson["message"]);
        $("#add_movie_error_message").text(resultDataJson["message"]);
    }
}

/**
 * Submit the form content with POST method
 * @param formSubmitEvent
 */
function submitAddMovieForm(formSubmitEvent) {
    console.log("submit add movie form");
    /**
     * When users click the submit button, the browser will not direct
     * users to the url defined in HTML form. Instead, it will call this
     * event handler when the event is triggered.
     */
    formSubmitEvent.preventDefault();

    $.ajax(
        "../api/_dashboard/movie", {
            method: "POST",
            // Serialize the add star form to the data sent by POST request
            data: add_movie_form.serialize(),
            success: handleAddMovieResult
        }
    );
}

// Bind the submit action of the form to a handler function
add_movie_form.submit(submitAddMovieForm);

