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

/**
 * Handles the data returned by the API, read the jsonObject and populate data into html elements
 * @param resultData jsonObject
 */

function handleResult(resultData) {
    console.log("handleResult: populating tables from metadata");

    // Populate the genre container
    // Find the empty container body by id "genre_list"
    let metadataBodyElement = jQuery("#metadata_body");

    let tableElement = resultData;
    for (let i = 0; i < tableElement.length; i++) {
        let table = tableElement[i];
        let tableHTML = "";
        tableHTML += "<h3 class='mt-4 mb-2'>" + table["name"] + "</h3>";
        tableHTML += "<table class='table table-striped'>";
        tableHTML += "<thead><tr>";
        tableHTML += "<th>Attribute</th>";
        tableHTML += "<th>Type</th>";
        tableHTML += "</tr></thead>";
        tableHTML += '<tbody>';

        let columns = table["columns"];
        for (let j = 0; j < columns.length; j++) {
            let column = columns[j];
            tableHTML += "<tr>";
            tableHTML += "<td>" + column["attribute"] + "</td>";
            tableHTML += "<td>" + column["type"] + "</td>";
            tableHTML += "</tr>";
        }
        tableHTML += "</tbody>";
        tableHTML += "</table>";

        metadataBodyElement.append(tableHTML)
    }

}


jQuery.ajax({
    dataType: "json",  // Setting return data type
    method: "GET",  // Setting request method
    url: "../api/_dashboard/metadata",  // Request URL for metadata
    success: (resultData) => handleResult(resultData),  // Callback function to handle data
});