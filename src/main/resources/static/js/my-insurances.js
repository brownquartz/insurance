
async function getMyCustomerInfo() {
    if (!localStorage.getItem("customerToken")) {
        redirectToLoginExpired();
        return;
    }
    const fetchMe = await fetch(`/customer/me`, {
        headers: {"Authorization" : "Bearer " + localStorage.getItem("customerToken")}
    })
    if (fetchMe.ok) {
        return fetchMe.json();
    } else {
        redirectToLoginExpired();
        return;
    }
}

getInsurances();
async function getInsurances() {
    const token = await getMyCustomerInfo();
    if (!token) {
        return;
    }
    const insuranceId = token.id;
    const fetchGetInsurances = await fetch(`/customer/${insuranceId}/insurances`, {
        method: "GET",
        headers: {
            "Authorization" : "Bearer " + localStorage.getItem("customerToken"),
            "Content-Type": "application/json"
        }
    })
    if (!fetchGetInsurances.ok) {
        const errorHtml = document.getElementById("insuranceListError");
        errorHtml.innerHTML = `<p>error occurred</p>`;
        return;
    }
    const results = await fetchGetInsurances.json();
    if (results.length === 0) {
        const emptyHtml = document.getElementById("insuranceEmpty");
        emptyHtml.classList.remove("hidden");
        return;
    }
    const insuranceListHtml = document.getElementById("insuranceList");
    const template = document.getElementById("insuranceItemTemplate");
    
    results.forEach(result => {
        const clone = template.content.cloneNode(true);
        
        clone.querySelector(`[data-field="productName"]`).textContent =
            result.basedOnProduct.name;
        const badgeEl = clone.querySelector(`[data-field="statusBadge"]`);
        if (result.active) {
            badgeEl.textContent = "active";
            badgeEl.classList.add("badge-success");
        } else {
            badgeEl.textContent = "inactive";
            badgeEl.classList.add("badge-neutral");
        }
        clone.querySelector(`[data-field="startDate"]`).textContent =
            result.startDate;
        // clone.querySelector(`[data-field="nextPaymentDate"]`).textContent =
        //     result.startDate + result.product.paymentCycleByMonths; 
        clone.querySelector(`[data-action="detail"]`).href = 
            `insurance-detail.html?id=${result.id}`;
        
        insuranceListHtml.appendChild(clone);
    });
}