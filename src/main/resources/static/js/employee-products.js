
const productListErrorHtml = document.getElementById("productListError");
const productListEmptyHtml = document.getElementById("productEmpty");

const productAddErrorHtml = document.getElementById("productAddError");
const productAddSuccessHtml = document.getElementById("productAddSuccess");

const productEditFormHtml = document.getElementById("productEditForm");
document.getElementById("productEditCancel").addEventListener("click", closeApplyModal);
productEditFormHtml.addEventListener("submit", editProduct);

const future = new Date();
future.setFullYear(future.getFullYear() + 1);
const todayString = `${future.getFullYear()}-${String(future.getMonth()+1).padStart(2,'0')}-${String(future.getDate()).padStart(2,'0')}`;
document.getElementById("saleEndDate").value = todayString;

getProductList();
async function getProductList() {
    const currentScrollY = window.scrollY;

    try {
        productListErrorHtml.classList.add("hidden");
        productListErrorHtml.innerHTML = ``;
        productListEmptyHtml.classList.add("hidden");

        const fetchGetProducts = await employeeFetch(`product`, {
            method: "GET",
            headers: {
                "Content-Type" : "application/json"
            }
        });
        if (!fetchGetProducts.ok) {
            productListErrorHtml.classList.remove("hidden");
            productListErrorHtml.innerHTML = `<p>cannot get products list</p>`;
            return;
        }
        const productsInfo = await fetchGetProducts.json();
        if (productsInfo.length === 0) {
            productListEmptyHtml.classList.remove("hidden");
            return;
        }

        const productTable = document.getElementById("productTableBody");
        productTable.innerHTML = ``;
        const template = document.getElementById("productRowTemplate");
        productsInfo.forEach(prod => {
            const clone = template.content.cloneNode(true);
            clone.querySelector("tr").dataset.productId = prod.id;
            clone.querySelector(`[data-field="name"]`).textContent = prod.name;
            clone.querySelector(`[data-field="basePremiumAmount"]`).textContent = prod.basePremiumAmount;
            clone.querySelector(`[data-field="baseBenefitAmount"]`).textContent = prod.baseBenefitAmount;
            clone.querySelector(`[data-field="eligibleMinAge"]`).textContent = prod.eligibleMinAge;
            clone.querySelector(`[data-field="paymentCycleByMonths"]`).textContent = prod.paymentCycleByMonths + `か月`;
            clone.querySelector(`[data-field="saleEndDate"]`).textContent = prod.saleEndDate;
            clone.querySelector(`[data-action="edit"]`).addEventListener("click" , () => openEditModal(prod));
            clone.querySelector(`[data-action="delete"]`).addEventListener("click" , () => deleteProduct(prod.id));

            productTable.appendChild(clone);
        });
    } catch (error) {
        if (error instanceof TypeError) {
            alert("type error occurred");
            return;
        }
        alert(error.message);
    }
    finally {
        window.scrollTo(0, currentScrollY);
    }
}

async function openEditModal(targetProduct) {
    const editModalHtml = document.getElementById("productEditModal");
    editModalHtml.classList.remove("hidden");

    document.getElementById("productEditId").value = targetProduct.id;
    document.getElementById("productEditName").value = targetProduct.name;
    document.getElementById("productEditEligibleMinAge").value = targetProduct.eligibleMinAge;
    document.getElementById("productEditPaymentCycleByMonths").value = targetProduct.paymentCycleByMonths;
    document.getElementById("productEditSaleEndDate").value = targetProduct.saleEndDate;

}

const productEditErrorHtml = document.getElementById("productEditError");
async function editProduct(event) {
    event.preventDefault();

    productEditErrorHtml.classList.add("hidden");
    productEditErrorHtml.innerHTML = ``;
    
    const productId = document.getElementById("productEditId").value;
    const productName = document.getElementById("productEditName").value;
    const productEligibleMinAge = document.getElementById("productEditEligibleMinAge").value;
    const productSaleEndDate = document.getElementById("productEditSaleEndDate").value;
    const productPaymentCycleByMonths = document.getElementById("productEditPaymentCycleByMonths").value;
    const fetchEditProduct = await employeeFetch(`/product/${productId}`, {
        method: "PUT", 
        headers: {
            "Content-Type": "application/json"
        }, 
        body: JSON.stringify({
            name: productName,
            eligibleMinAge: productEligibleMinAge,
            saleEndDate: productSaleEndDate,
            paymentCycleByMonths: productPaymentCycleByMonths
        })
    });
    if (!fetchEditProduct.ok) {
        productEditErrorHtml.classList.remove("hidden");
        productEditErrorHtml.innerHTML = `<p>failed edit product</p>`;
        return;
    }
    closeApplyModal();
    getProductList();
}

function closeApplyModal() {
    const editModalHtml = document.getElementById("productEditModal");
    document.getElementById("productEditId").value = "";
    document.getElementById("productEditName").value = "";
    document.getElementById("productEditEligibleMinAge").value = "";
    document.getElementById("productEditPaymentCycleByMonths").value = "";
    document.getElementById("productEditSaleEndDate").value = "";
    editModalHtml.classList.add("hidden");
}

async function deleteProduct(productId) {
    const fetchDeleteProduct = await employeeFetch(`/product/${productId}`, {
        method: "DELETE", 
        headers: {
            "Content-Type": "application/json"
        }
    });

    if (!fetchDeleteProduct.ok) {
        alert("failed delete product");
        return;
    }

    getProductList();
}

const productAddFormHtml = document.getElementById("productAddForm");
productAddFormHtml.addEventListener("submit", productAdd);

async function productAdd(event) {
    event.preventDefault();

    productAddErrorHtml.classList.add("hidden");
    productAddErrorHtml.innerHTML = ``;
    productAddSuccessHtml.classList.add("hidden");
    productAddSuccessHtml.innerHTML = ``;

    const fetchProductAdd = await employeeFetch(`/product`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        }, 
        body: JSON.stringify({
            name: document.getElementById("productName").value,
            basePremiumAmount: document.getElementById("basePremiumAmount").value,
            baseBenefitAmount: document.getElementById("baseBenefitAmount").value,
            eligibleMinAge: document.getElementById("eligibleMinAge").value,
            paymentCycleByMonths: document.getElementById("paymentCycleByMonths").value,
            saleEndDate: document.getElementById("saleEndDate").value
        })
    });

    if (!fetchProductAdd.ok) {
        productAddErrorHtml.classList.remove("hidden");
        productAddErrorHtml.innerHTML = `<p>failed add product</p>`;
        return;
    }

    productAddSuccessHtml.classList.remove("hidden");
    productAddSuccessHtml.innerHTML = `<p>succeed add product</p>`;

    getProductList();
}