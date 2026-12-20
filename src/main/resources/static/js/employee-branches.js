
const branchListErrorHtml = document.getElementById("branchListError");
const branchEmptyHtml = document.getElementById("branchEmpty");
const branchAddErrorHtml = document.getElementById("branchAddError");
const branchAddFormHtml = document.getElementById("branchAddForm");

const branchEditFormHtml = document.getElementById("branchEditForm");
document.getElementById("branchEditCancel").addEventListener("click", closeEditModal);
branchEditFormHtml.addEventListener("submit", editBranch);

getAllBranches();

async function getAllBranches() {
    branchListErrorHtml.classList.add("hidden");
    branchListErrorHtml.innerHTML = ``;
    branchEmptyHtml.classList.add("hidden");
    document.getElementById("branchParentId").innerHTML = ``;

    const fetchBranches = await employeeFetch(`branch`, {
        method: "GET",
        headers: {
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
        clone.querySelector(`[data-action="edit"]`).addEventListener("click", () => openEditModal(branch));
        clone.querySelector(`[data-action="delete"]`).addEventListener("click", () => deleteBranch(branch.id));
        branchTable.appendChild(clone);
        branchParentList += `<option value="${branch.id}">${branch.name}</option>`;
    });
    document.getElementById("branchParentId").innerHTML = branchParentList;
    document.getElementById("branchEditParentId").innerHTML = branchParentList;
}

async function openEditModal(targetBranch) {
    const editModalHtml = document.getElementById("branchEditModal");
    editModalHtml.classList.remove("hidden");

    document.getElementById("branchEditId").value = targetBranch.id;
    document.getElementById("branchEditName").value = targetBranch.name;
    document.getElementById("branchEditLevel").value = targetBranch.level;
    if (targetBranch.parent) {
        document.getElementById("branchEditParentId").value = targetBranch.parent.id;
    }
}

const branchEditErrorHtml = document.getElementById("branchEditError");
async function editBranch(event) {
    event.preventDefault();

    branchEditErrorHtml.classList.add("hidden");
    branchEditErrorHtml.innerHTML = ``;
    
    const branchId = document.getElementById("branchEditId").value;
    const branchName = document.getElementById("branchEditName").value;
    const branchLevel = document.getElementById("branchEditLevel").value;
    const branchParentId = document.getElementById("branchEditParentId").value;
    const fetchEditbranch = await employeeFetch(`/branch/${branchId}`, {
        method: "PUT", 
        headers: {
            "Content-Type": "application/json"
        }, 
        body: JSON.stringify({
            name: branchName,
            level: branchLevel,
            parent: branchParentId ? {id: branchParentId} : null
        })
    });
    if (!fetchEditbranch.ok) {
        branchEditErrorHtml.classList.remove("hidden");
        branchEditErrorHtml.innerHTML = `<p>failed edit branch</p>`;
        return;
    }
    closeEditModal();
    getAllBranches();
}

function closeEditModal() {
    const editModalHtml = document.getElementById("branchEditModal");
    document.getElementById("branchEditId").value = "";
    document.getElementById("branchEditName").value = "";
    document.getElementById("branchEditLevel").value = "";
    document.getElementById("branchEditParentId").value = "";
    editModalHtml.classList.add("hidden");
}

async function deleteBranch(branchId) {
    const fetchDeleteBranch = await employeeFetch(`/branch/${branchId}`, {
        method: "DELETE",
        headers: {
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
    const fetchBranchAdd = await employeeFetch(`branch`, {
        method: "POST",
        headers: {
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