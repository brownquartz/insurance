

getPendingInsurance();
async function getPendingInsurance() {
    const fetchPendingInsurance = await fetch(`/insurance/pending`, {
        method: "GET",
        headers: {
            "Authorization" : "Bearer " + localStorage.getItem("employeeToken"),
            "Content-Type" : "application/json"
        }
    });
    if (!fetchPendingInsurance.ok) {
        // TODO
        alert("get error");
        document.location.href = "employee-login.html";
        return;
    }
    const result = await fetchPendingInsurance.json();
    if (!result) {
        const emptyHtml = document.getElementById("reviewEmpty");
        emptyHtml.classList.remove("hidden");
        return;
    }
    const template = document.getElementById("reviewItemTemplate");
    const reviewListHtml = document.getElementById("reviewList");
    result.forEach(ins => {
        const clone = template.content.cloneNode(true);
        clone.querySelector(`.list-item`).dataset.insuranceId = ins.id;
        clone.querySelector(`[data-field="productName"]`).innerText = ins.basedOnProduct.name;
        clone.querySelector(`[data-field="customerName"]`).innerText = ins.subscriber.name;
        clone.querySelector(`[data-field="startDate"]`).innerText = ins.startDate;
        reviewListHtml.appendChild(clone);
    });

}