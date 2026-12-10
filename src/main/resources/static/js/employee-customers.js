const customerListErrorHtml = document.getElementById("customerListError");
const customerListEmptyHtml = document.getElementById("customerEmpty");

getCustomers();
async function getCustomers() {

    customerListErrorHtml.classList.add("hidden");
    customerListErrorHtml.innerHTML = ``;
    customerListEmptyHtml.classList.add("hidden");

    const fetchCustomers = await fetch(`/customer`, {
        method: "GET", 
        headers: {
            "Authorization": "Bearer " + localStorage.getItem("employeeToken"),
            "Content-Type": "application/json"
        }
    });
    if (!fetchCustomers.ok) {
        customerListErrorHtml.classList.remove("hidden");
        customerListErrorHtml.innerHTML = `<p>cannot get customer information</p>`;
        return;
    }

    const customersInfo = await fetchCustomers.json();
    if (customersInfo.length === 0) {
        customerListEmptyHtml.classList.remove("hidden");
        return;
    }

    const customerTable = document.getElementById("customerTableBody");
    const template = document.getElementById("customerRowTemplate");
    customersInfo.forEach(customer => {
        const clone = template.content.cloneNode(true);
        clone.querySelector(`[data-field="name"]`).textContent = customer.name;
        clone.querySelector(`[data-field="age"]`).textContent = customer.age;
        clone.querySelector(`[data-field="isPersonal"]`).textContent = customer.isPersonal ? "개인" : "법인";
        if (customer.status === "GUEST") {
            clone.querySelector(`[data-field="statusBadge"]`).textContent = "손님";
            clone.querySelector(`[data-field="statusBadge"]`).classList.add("badge-neutral");
        }
        else {
            clone.querySelector(`[data-field="statusBadge"]`).textContent = "고객";
            clone.querySelector(`[data-field="statusBadge"]`).classList.add("badge-success");
        }
        clone.querySelector(`[data-field="birthDate"]`).textContent = customer.birthDate;
        customerTable.appendChild(clone);
    });
}