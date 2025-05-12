let add_star_form = $("#add_star_form");

/**
 * Handle the data returned by AddStarServlet
 * @param resultDataString jsonObject
 */
function handleAddStarResult(resultDataString) {
    let resultDataJson = JSON.parse(resultDataString);

    console.log("handle add star response");
    console.log(resultDataJson);
    console.log(resultDataJson["status"]);

    // If add star succeeds, it will update the page with details

    let newStar;
    if (resultDataJson["status"] === "success") {
        newStar = "Success! Star ID: " + resultDataJson["new_id"]
        $("#add_star_details").text(newStar);
    } else {
        // If login fails, the web page will display
        // error messages on <div> with id "add_star_error_message"
        console.log("show error message");
        console.log(resultDataJson["message"]);
        $("#add_star_error_message").text(resultDataJson["message"]);
    }
}

/**
 * Submit the form content with POST method
 * @param formSubmitEvent
 */
function submitAddStarForm(formSubmitEvent) {
    console.log("submit add star form");
    /**
     * When users click the submit button, the browser will not direct
     * users to the url defined in HTML form. Instead, it will call this
     * event handler when the event is triggered.
     */
    formSubmitEvent.preventDefault();

    $.ajax(
        "../api/_dashboard/star", {
            method: "POST",
            // Serialize the add star form to the data sent by POST request
            data: add_star_form.serialize(),
            success: handleAddStarResult
        }
    );
}

// Bind the submit action of the form to a handler function
add_star_form.submit(submitAddStarForm);

