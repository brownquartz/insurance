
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
        let status = "";
        let badge = "";
        if (result.status === "PENDING") {
            status = "심사중";
            badge = "badge-warning";
        } else if (result.status === "APPROVED") {
            status = "가입중";
            badge = "badge-success";
        } else if (result.status === "REJECTED") {
            status = "거절됨";
            badge = "badge-danger";
        } else if (result.status === "CANCELLED") {
            status = "해지됨";
            badge = "badge-neutral";
        }
        badgeEl.textContent = status;
        badgeEl.classList.add(badge);

        clone.querySelector(`[data-field="startDate"]`).textContent =
            result.startDate;
        const nextPaymentDateField = clone.querySelector(`[data-field="nextPaymentDate"]`);
        clone.querySelector(`[data-action="detail"]`).href = 
            `insurance-detail.html?id=${result.id}`;
        
        insuranceListHtml.appendChild(clone);

        fetch(`/insurance/${result.id}/nextPaymentDate`, {
            method: "GET",
            headers: {
                "Authorization" : "Bearer " + localStorage.getItem("customerToken"),
                "Content-Type" : "application/json"
            }
        }).then(response => response.text())
        .then(text => {
            const date = text ? JSON.parse(text) : null;
            nextPaymentDateField.textContent = date ?? "없음";
        })
    });
}