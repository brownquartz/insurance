
const cancelListErrorHtml = document.getElementById("cancelListError");
const cancelListHtml = document.getElementById("cancelList");
const cancelEmptyHtml = document.getElementById("cancelEmpty");

getInsurances();
async function getInsurances() {
    cancelListErrorHtml.innerHTML = ``;
    cancelListErrorHtml.classList.add("hidden");
    cancelListHtml.innerHTML = ``;
    cancelEmptyHtml.innerHTML = ``;
    cancelEmptyHtml.classList.add("hidden");

    const fetchGetInsurances = await employeeFetch(`/insurance`, {
        method: "GET", 
        headers: {
            "Content-Type": "application/json"
        }
    });
    if (!fetchGetInsurances.ok) {
        cancelListErrorHtml.innerHTML = `<p>failed get insurances</p>`;
        cancelListErrorHtml.classList.remove("hidden");
        return;
    }

    const insurances = await fetchGetInsurances.json();
    if (insurances.length === 0) {
        cancelEmptyHtml.classList.remove("hidden");
        return;
    }

    const template = document.getElementById("cancelItemTemplate");
    insurances.forEach(ins => {
        const clone = template.content.cloneNode(true);
        clone.querySelector(".list-item").dataset.insuranceId = ins.id;
        clone.querySelector(`[data-field="productName"]`).textContent = ins.basedOnProduct.name;
        const badgeEl = clone.querySelector(`[data-field="statusBadge"]`);
        let status = "";
        let badge = "";
        if (ins.status === "PENDING") {
            status = "심사중";
            badge = "badge-warning";
        } else if (ins.status === "APPROVED") {
            status = "가입중";
            badge = "badge-success";
        } else if (ins.status === "REJECTED") {
            status = "거절됨";
            badge = "badge-danger";
        } else if (ins.status === "CANCELLED") {
            status = "해지됨";
            badge = "badge-neutral";
        }
        badgeEl.textContent = status;
        badgeEl.classList.add(badge);
        clone.querySelector(`[data-field="customerName"]`).textContent = ins.subscriber.name;
        clone.querySelector(`[data-field="startDate"]`).textContent = ins.startDate;
        clone.querySelector(`[data-action="cancel"]`).addEventListener("click", () => cancelInsurance(ins.id));
        cancelListHtml.appendChild(clone);
    });

}

async function cancelInsurance(insId) {
    
    const fetchCancelInsurance = await employeeFetch(`/insurance/${insId}/employee`, {
        method: "DELETE", 
        headers: {
            "Content-Type": "application/json" 
        }
    });
    if (!fetchCancelInsurance.ok) {
        const result = await fetchCancelInsurance.json();
        const msg = result.message;
        alert(msg);
        return;
    }

    getInsurances();

}