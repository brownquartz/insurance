
const branchListErrorHtml = document.getElementById("branchListError");
const branchEmptyHtml = document.getElementById("branchEmpty");
const branchAddErrorHtml = document.getElementById("branchAddError");
const branchAddFormHtml = document.getElementById("branchAddForm");

getAllBranches();

async function getAllBranches() {
    branchListErrorHtml.classList.add("hidden");
    branchListErrorHtml.innerHTML = ``;
    branchEmptyHtml.classList.add("hidden");

    const fetchBranches = await fetch(`branch`, {
        method: "GET",
        headers: {
            "Authorization" : "Bearer " + localStorage.getItem("employeeToken"),
            "Content-Type" : "application/json"
        }
    });
    if (!fetchBranches.ok) {
        branchListErrorHtml.classList.remove("hidden");
        branchListErrorHtml.innerHTML = `failed get branch list`;
        return;
    }
    const branches = await fetchBranches.json();
    if (branches.length === 0) {
        branchEmptyHtml.classList.remove("hidden");
        return;
    }

    const branchTable = document.getElementById("branchTableBody");
    branchTable.innerHTML = ``;
    const template = document.getElementById("branchRowTemplate");
    let branchParentList = `<option value="">없음</option>`;
    branches.forEach(branch => {
        const clone = template.content.cloneNode(true);
        clone.querySelector(`tr`).dataset.branchId = branch.id;
        clone.querySelector(`[data-field="name"]`).textContent = branch.name;
        clone.querySelector(`[data-field="level"]`).textContent = branch.level;
        if (!branch.parent) {
            clone.querySelector(`[data-field="parentName"]`).textContent = "-";
        } else {
            clone.querySelector(`[data-field="parentName"]`).textContent = branch.parent.name;
        }
        clone.querySelector(`[data-action="delete"]`).addEventListener("click", () => deleteBranch(branch.id));
        branchTable.appendChild(clone);
        branchParentList += `<option value="${branch.id}">${branch.name}</option>`;
    });
    document.getElementById("branchParentId").innerHTML = branchParentList;
}

async function deleteBranch(branchId) {
    const fetchDeleteBranch = await fetch(`/branch/${branchId}`, {
        method: "DELETE",
        headers: {
            "Authorization" : "Bearer " + localStorage.getItem("employeeToken"),
            "Content-Type" : "application/json"
        }
    });
    if (!fetchDeleteBranch.ok) {
        alert(`failed delete branch`)
        return;
    }
    getAllBranches();
}


branchAddFormHtml.addEventListener("submit", branchAdd);

async function branchAdd(event) {
    event.preventDefault();

    branchAddErrorHtml.classList.add("hidden");
    branchAddErrorHtml.innerHTML = ``;
    const parentId = document.getElementById("branchParentId").value;
    const fetchBranchAdd = await fetch(`branch`, {
        method: "POST",
        headers: {
            "Authorization": "Bearer " + localStorage.getItem("employeeToken"),
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            name: document.getElementById("branchName").value,
            level: document.getElementById("branchLevel").value,
            parent: parentId ? {id:parentId} : null,
        })
    });
    if (!fetchBranchAdd.ok) {
        branchAddErrorHtml.classList.remove("hidden");
        branchAddErrorHtml.innerHTML = `<p>failed add branch</p>`;
        return;
    }

    getAllBranches();
}