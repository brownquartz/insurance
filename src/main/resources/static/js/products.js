
getActiveProducts();
updateAuthUI();
document.getElementById("applyCancel").addEventListener("click", hiddenApplyModal);

function updateAuthUI() {
    const loggedIn = localStorage.getItem("customerToken") !== null

    document.getElementById("logoutBtn").classList.toggle("hidden", !loggedIn);
    document.getElementById("loginLink").classList.toggle("hidden", loggedIn);
    document.getElementById("navMyInsurances").classList.toggle("hidden", !loggedIn);
    document.getElementById("navMypage").classList.toggle("hidden", !loggedIn);
}

const applyFormHtml = document.getElementById("applyForm");
applyFormHtml.addEventListener("submit", applySubmit);

async function getActiveProducts() {
    const fetchProducts = await fetch(`/product/active`);
    if (!fetchProducts.ok) {
        const errorHtml = document.getElementById("productsError");
        errorHtml.innerHTML = `<p>cant get product information</p>`;
        return;
    }
    const resultFetch = await fetchProducts.json();
    if (!resultFetch) {
        const emptyHtml = document.getElementById("productsEmpty");
        emptyHtml.classList.remove("hidden");
        return;
    }
    const productListHtml = document.getElementById("productList");
    const template = document.getElementById("productCardTemplate");
    resultFetch.forEach(result => {
        const clone = template.content.cloneNode(true);
        clone.querySelector(`.product-card`).dataset.productId = result.id;
        clone.querySelector(`[data-field="name"]`).innerHTML = result.name;
        clone.querySelector(`[data-field="saleEndDate"]`).innerHTML = result.saleEndDate;
        clone.querySelector(`[data-field="basePremiumAmount"]`).innerHTML = result.basePremiumAmount;
        clone.querySelector(`[data-field="baseBenefitAmount"]`).innerHTML = result.baseBenefitAmount;
        clone.querySelector(`[data-field="eligibleMinAge"]`).innerHTML = result.eligibleMinAge;
        clone.querySelector(`[data-field="paymentCycleByMonths"]`).innerHTML = result.paymentCycleByMonths;
        productListHtml.appendChild(clone);
    });

    productListHtml.addEventListener("click", (event) => {
        const applyBtn = event.target.closest(`[data-action="apply"]`);
        if (!applyBtn) return;

        const card = applyBtn.closest("[data-product-id]");
        const productId = card.dataset.productId;
        const productName = card.querySelector(`[data-field="name"]`).textContent;

        moveToApplyModal(productId, productName);
    });

}

async function moveToApplyModal(productId, productName) {
    const applyModalHtml = document.getElementById("applyModal");
    applyModalHtml.classList.remove("hidden");
    document.getElementById("applyProductId").value = productId;
    document.getElementById("applyProductName").value = productName;
    const now = new Date();
    const todayString = `${now.getFullYear()}-${String(now.getMonth()+1).padStart(2,'0')}-${String(now.getDate()).padStart(2,'0')}`;
    document.getElementById("applyStartDate").value = todayString;
}

function hiddenApplyModal() {
    const applyModalHtml = document.getElementById("applyModal");
    document.getElementById("applyProductId").value = "";
    document.getElementById("applyProductName").value = "";
    document.getElementById("applyStartDate").value = "";
    applyModalHtml.classList.add("hidden");
}

async function applySubmit(event) {
    event.preventDefault();
    const applyRequestBody = JSON.stringify({
        productId : document.getElementById("applyProductId").value,
        subscriberId: 0,
        startDate: document.getElementById("applyStartDate").value
    })
    const fetchSubmit = await fetch(`/insurance/customer`, {
        method: "POST",
        headers: {
            "Authorization": "Bearer " + localStorage.getItem("customerToken"),
            "Content-Type": "application/json"
        },
        body: applyRequestBody
    })
    if (!fetchSubmit.ok) {
        alert("cant apply");
        return;
    }
    hiddenApplyModal();

}