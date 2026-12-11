const staffListErrorHtml = document.getElementById("staffListError");
const staffEmptyHtml = document.getElementById("staffEmpty");

getEmployees();
getStaffBranch();
async function getEmployees() {

    staffListErrorHtml.classList.add("hidden");
    staffListErrorHtml.innerHTML = ``;
    staffEmptyHtml.classList.add("hidden");

    const fetchGetEmployees = await fetch(`/employee`, {
        method: "GET",
        headers: {
            "Authorization": "Bearer " + localStorage.getItem(`employeeToken`),
            "Content-Type": "application/json"
        }
    });
    if (!fetchGetEmployees.ok) {
        staffListErrorHtml.classList.remove("hidden");
        staffListErrorHtml.innerHTML = `<p>failed get staff list</p>`;
        return;
    }
    const employeeList = await fetchGetEmployees.json();
    if (employeeList.length === 0) {
        staffEmptyHtml.classList.remove("hidden");
        return;
    }

    const staffTableHtml = document.getElementById("staffTableBody");
    staffTableHtml.innerHTML = ``;
    const template = document.getElementById("staffRowTemplate");
    employeeList.forEach(emp => {
        const clone = template.content.cloneNode(true);
        clone.querySelector("tr").dataset.employeeId = emp.id;
        clone.querySelector(`[data-field="name"]`).textContent = emp.name;
        clone.querySelector(`[data-field="role"]`).textContent = emp.role;
        clone.querySelector(`[data-field="branchName"]`).textContent = emp.branchName;
        clone.querySelector(`[data-action="delete"]`).addEventListener("click", () => deleteStaff(emp.id));
        staffTableHtml.appendChild(clone);
    });
}

async function getStaffBranch() {
    const fetchGetBranches = await fetch(`/branch`, {
        method: "GET",
        headers: {
            "Authorization": "Bearer " + localStorage.getItem(`employeeToken`),
            "Content-Type": "application/json"
        }
    })
    if (!fetchGetBranches.ok) {
        staffListErrorHtml.classList.remove("hidden");
        staffListErrorHtml.innerHTML = `<p>failed get branch list</p>`;
        return;
    }
    const branchesList = await fetchGetBranches.json();
    if (branchesList.length === 0) {
        staffListErrorHtml.classList.remove("hidden");
        if (staffListErrorHtml.innerHTML === ``) {
            staffListErrorHtml.innerHTML = `<p>failed get branch list</p>`;
        } else {
            staffListErrorHtml.innerHTML += `<p>failed get branch list</p>`;
        }
        return;
    }

    const staffBranchIdHtml = document.getElementById("staffBranchId");
    let staffBranchContent = `<option value="">-</option>`;
    branchesList.forEach(branch => {
        staffBranchContent += `<option value="${branch.id}">${branch.name}(${branch.level})</option>`;
    });
    staffBranchIdHtml.innerHTML = staffBranchContent;
}

async function deleteStaff(empId) {
    const fetchDeleteStaff = await fetch(`/employee/${empId}`, {
        method: "DELETE",
        headers: {
            "Authorization": "Bearer " + localStorage.getItem("employeeToken"),
            "Content-Type": "application/json"
        }
    });
    if(!fetchDeleteStaff.ok) {
        alert("failed delete staff");
        return;
    }

    getEmployees();
}

const staffAddFormHtml = document.getElementById("staffAddForm");
staffAddFormHtml.addEventListener("submit", staffAddSubmit);

async function staffAddSubmit(event) {
    event.preventDefault();

    const errorHtml = document.getElementById("staffAddError");
    const successHtml = document.getElementById("staffAddSuccess");

    errorHtml.classList.add("hidden");
    errorHtml.innerHTML = ``;
    successHtml.classList.add("hidden");
    successHtml.innerHTML = ``;

    const nameHtml = document.getElementById("staffName");
    const staffRoleHtml = document.getElementById("staffRole");
    const staffBranchIdHtml = document.getElementById("staffBranchId");

    const fetchStaffAdd = await fetch(`/employee`, {
        method: "POST",
        headers: {
            "Authorization" : "Bearer " + localStorage.getItem("employeeToken"),
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            name: nameHtml.value,
            role: staffRoleHtml.value,
            branch: staffBranchIdHtml.value ? {id: staffBranchIdHtml.value} : null
        })
    })
    if (!fetchStaffAdd.ok) {
        errorHtml.classList.remove("hidden");
        errorHtml.innerHTML = `<p>failed add staff</p>`;
        return;
    }
    successHtml.classList.remove("hidden");
    successHtml.innerHTML = `<p>succeed add staff ${nameHtml.value}</p>`;

    nameHtml.value = ``;
    staffRoleHtml.value = ``;
    staffBranchIdHtml.value = ``;

    getEmployees();

}