

function handleShoppingCartResult(resultData) {
    let cartTableBodyElement = jQuery("#cart_table_body");

    cartTableBodyElement.empty()
    let totalpricecount = 0;
    for (let i=0; i < resultData.length; i++) {
        let rowHTML = "";
        rowHTML += "<tr>";
        rowHTML += "<td>" + resultData[i]["movie_title"] + "</td>";
        rowHTML += "<td>" + "$" + resultData[i]["movie_price"] + ".00" + "</td>";
        rowHTML += "<td>" + `<button class="btn btn-outline-secondary me-1" onclick="updateButton('${resultData[i]["movie_id"]}', -1)">-</button>` +
            " " + resultData[i]["movie_quantity"] + " " +
            `<button class="btn btn-outline-secondary me-1" onclick="updateButton('${resultData[i]["movie_id"]}', 1)" >+</button>` +
            "</td>";
        rowHTML += "<td>" +
            `<button class="btn btn-sm btn-danger" onclick="deleteButton('${resultData[i]["movie_id"]}')">Delete</button>` +
        "</td>";
        rowHTML += "</tr>";

        cartTableBodyElement.append(rowHTML);
        totalpricecount += (resultData[i]["movie_price"] * resultData[i]["movie_quantity"]);
    }

    let totalPriceElement = jQuery("#total_price");
    totalPriceElement.append("<p>Total Price: " + "$" + totalpricecount + ".00");
}

function updateButton(id, quantity) {
    jQuery.ajax({
        dataType: "json",
        method: "POST",
        url: "api/shopping-cart",
        data: {
            action: "update",
            movieId: id,
            movieQuantity: quantity
        },
        success: (resultData) => handleShoppingCartResult(resultData) // Setting callback function to handle data returned successfully by the MovieListServlet
    })
    window.location.reload();
}

function deleteButton(id) {
    jQuery.ajax({
        dataType: "json",
        method: "POST",
        url: "api/shopping-cart",
        data: {
            action: "remove",
            movieId: id,
            movieQuantity: 0
        },
        success: (resultData) => handleShoppingCartResult(resultData) // Setting callback function to handle data returned successfully by the MovieListServlet
    })
    window.location.reload();
}


jQuery.ajax({
    dataType: "json", // Setting return data type
    method: "GET", // Setting request method
    url: "api/shopping-cart",
    success: (resultData) => handleShoppingCartResult(resultData) // Setting callback function to handle data returned successfully by the MovieListServlet
});