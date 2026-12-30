
let currentCustomerId = null;
let cart = [];

// CUSTOMER REGISTRATION

const registerForm = document.getElementById("registerForm");

registerForm.addEventListener("submit", async function(event) {

    event.preventDefault();

    const customerData = {
        name: document.getElementById("name").value,
        email: document.getElementById("email").value
    };

    try {
        const response = await fetch("/api/customers/register", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(customerData)
        });

        if (!response.ok) {
            throw new Error("Registration failed");
        }

        const customer = await response.json();

        currentCustomerId = customer.id;

        document.getElementById("message").textContent =
            "Registered successfully! Customer ID: " + customer.id;

        registerForm.reset();

    } catch (error) {
        document.getElementById("message").textContent =
            error.message;
    }
});


// GET ALL PRODUCTS

async function loadProducts() {

    try {
        const response = await fetch("/api/products");

        if (!response.ok) {
            throw new Error("Unable to load products");
        }

        const products = await response.json();

        const productList = document.getElementById("productList");

        productList.innerHTML = "";

        products.forEach(product => {

            const card = document.createElement("div");
            card.className = "product-card";

            const name = document.createElement("h3");
            name.textContent = product.productName;

            const price = document.createElement("p");
            price.textContent = "Price: " + product.price;

            const button = document.createElement("button");
            button.textContent = "Add to Cart";

            if (product.stockQuantity <= 0 || product.isActive === false) {
                button.disabled = true;
                button.textContent = "Unavailable";
            }

            button.addEventListener("click", function() {
                addToCart(product);
            });

            card.appendChild(name);
            card.appendChild(price);
            card.appendChild(button);

            productList.appendChild(card);

        });

    } catch (error) {
        document.getElementById("productList").textContent =
            error.message;
    }
}


// ADD TO CART

function addToCart(product) {

    const productId = product.id ?? product.productId;

    const existingItem = cart.find(
        item => item.productId === productId
    );

    if (existingItem) {

        if (existingItem.quantity >= product.stockQuantity) {
            alert("You cannot add more than available stock.");
            return;
        }

        existingItem.quantity++;

    } else {

        if (product.stockQuantity <= 0) {
            alert("This product is out of stock.");
            return;
        }

        cart.push({
            productId: productId,
            productName: product.productName,
            price: Number(product.price),
            quantity: 1,
            stockQuantity: product.stockQuantity
        });
    }

    displayCart();
}


// DISPLAY CART

function displayCart() {
    const cartItems = document.getElementById("cartItems");
    cartItems.innerHTML = "";

    let total = 0;

    if (cart.length === 0) {
        cartItems.textContent = "Your cart is empty.";
    }

    cart.forEach((item, index) => {
        const subtotal = item.price * item.quantity;
        total += subtotal;

        const row = document.createElement("div");
        row.className = "receipt-row";

        row.innerHTML = `
            <span>${item.productName}</span>
            <span>${item.quantity}</span>
            <span>${item.price.toFixed(2)}</span>
            <span>${subtotal.toFixed(2)}</span>
        `;

        cartItems.appendChild(row);
    });

    document.getElementById("cartTotal").textContent =
        total.toFixed(2);
}
        // INCREASE QUANTITY

        const increaseBtn = document.createElement("button");
        increaseBtn.textContent = "+";
        increaseBtn.disabled = item.quantity >= item.stockQuantity;

        increaseBtn.addEventListener("click", function() {

            if (item.quantity < item.stockQuantity) {
                item.quantity++;
                displayCart();
            }
        });

// REMOVE PRODUCT
const removeBtn = document.createElement("button");
removeBtn.textContent = "Remove";

removeBtn.addEventListener("click", function() {
    cart.splice(index, 1);
    displayCart();
});

// APPEND ELEMENTS
row.appendChild(name);
row.appendChild(quantity);
row.appendChild(price);
row.appendChild(subtotalText);
row.appendChild(decreaseBtn);
row.appendChild(increaseBtn);
row.appendChild(removeBtn);

cartItems.appendChild(row);

// PLACE ORDER

document.getElementById("placeOrderBtn")
    .addEventListener("click", async function() {

        if (!currentCustomerId) {
            alert("Please register before placing an order.");
            return;
        }

        if (cart.length === 0) {
            alert("Your cart is empty.");
            return;
        }

        const orderData = {
            items: cart.map(item => ({
                productId: item.productId,
                quantity: item.quantity
            }))
        };

        try {

            const response = await fetch(
                `/api/orders?customerId=${currentCustomerId}`,
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify(orderData)
                }
            );

            const message = await response.text();

            document.getElementById("orderMessage").textContent =
                message;

            if (!response.ok ||
                !message.startsWith("Order placed successfully!")) {
                return;
            }

            cart = [];
            displayCart();
            loadProducts();

        } catch (error) {

            document.getElementById("orderMessage").textContent =
                "Something went wrong: " + error.message;
        }
    });


// INITIALIZE PAGE

loadProducts();
displayCart();
