let checkout_form = $("#checkout_form");

/**

 * @param resultDataString jsonObject
 */
function handleCheckoutResult(resultDataString) {
    let resultDataJson = JSON.parse(resultDataString);
    console.log(resultDataJson["status"]);
    if (resultDataJson["status"] === "success") {
        window.location.href = "confirmation-page.html"
    } else {
        $("#checkout_error_message").text(resultDataJson["message"]);
    }
}

/**
 * Submit the form content with POST method
 * @param formSubmitEvent
 */
function submitCheckoutForm(formSubmitEvent) {
    /**
     * When users click the submit button, the browser will not direct
     * users to the url defined in HTML form. Instead, it will call this
     * event handler when the event is triggered.
     */
    formSubmitEvent.preventDefault();

    $.ajax(
        "api/payment-page", {
            method: "POST",
            data: checkout_form.serialize(),
            success: handleCheckoutResult
        }
    );
}

// Bind the submit action of the form to a handler function
checkout_form.submit(submitCheckoutForm);

