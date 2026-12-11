
const productListErrorHtml = document.getElementById("productListError");
const productListEmptyHtml = document.getElementById("productEmpty");

const productAddErrorHtml = document.getElementById("productAddError");
const productAddSuccessHtml = document.getElementById("productAddSuccess");

getProductList();
async function getProductList() {
    const currentScrollY = window.scrollY;

    try {
        productListErrorHtml.classList.add("hidden");
        productListErrorHtml.innerHTML = ``;
        productListEmptyHtml.classList.add("hidden");

        const fetchGetProducts = await fetch(`product`, {
            method: "GET",
            headers: {
                "Authorization" : "Bearer " + localStorage.getItem("employeeToken"),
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


async function deleteProduct(productId) {
    const fetchDeleteProduct = await fetch(`/product/${productId}`, {
        method: "DELETE", 
        headers: {
            "Authorization": "Bearer " + localStorage.getItem("employeeToken"),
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

    const fetchProductAdd = await fetch(`/product`, {
        method: "POST",
        headers: {
            "Authorization": "Bearer " + localStorage.getItem("employeeToken"),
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