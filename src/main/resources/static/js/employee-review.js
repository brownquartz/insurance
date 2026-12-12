
getPendingInsurance();
async function getPendingInsurance() {
    const fetchPendingInsurance = await employeeFetch(`/insurance/pending`, {
        method: "GET",
        headers: {
            "Content-Type" : "application/json"
        }
    });
    if (!fetchPendingInsurance.ok) {
        const errorHtml = document.getElementById("reviewError");
        errorHtml.classList.remove("hidden");
        errorHtml.innerHTML = `<p>failed get pending insurance</p>`;
        return;
    }
    const result = await fetchPendingInsurance.json();
    if (result.length === 0) {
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
        clone.querySelector(`[data-field="statusBadge"]`).textContent = "PENDING";
        clone.querySelector(`[data-field="statusBadge"]`).classList.add("badge-warning");
        reviewListHtml.appendChild(clone);
    });

    reviewListHtml.addEventListener("click", (event) => {
        const btnApprove = event.target.closest(`[data-action="approve"]`);
        const btnReject = event.target.closest(`[data-action="reject"]`);
        if (!btnApprove && !btnReject) return;
        
        const clickedBtn = btnApprove || btnReject;
        const card = clickedBtn.closest("[data-insurance-id]");
        const insuranceId = card.dataset.insuranceId;
        
        if (btnApprove) {
            fetchApprove(insuranceId);
        }
        else if (btnReject) {
            fetchReject(insuranceId);
        }
    });
}

async function fetchApprove(insuranceId) {
    const approve = await employeeFetch(`/insurance/${insuranceId}/approve`, {
        method: "PUT",
        headers: {
            "Content-Type" : "application/json"
        }
    })
    if (!approve.ok) {
        alert("approve failed");
        return;
    }
    document.location.href = "employee-review.html";

}

async function fetchReject(insuranceId) {
    const approve = await employeeFetch(`/insurance/${insuranceId}/reject`, {
        method: "PUT",
        headers: {
            "Content-Type" : "application/json"
        }
    })
    if (!approve.ok) {
        alert("reject failed");
        return;
    }
    document.location.href = "employee-review.html";

}