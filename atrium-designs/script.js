const services = [
    { name: "Logos", price: 25 },
    { name: "Business Cards", price: 25 },
    { name: "Flyers", price: 50 },
    { name: "Banners", price: 35 },
    { name: "Brochures", price: 75 },
    { name: "Social Media Post", price: 40 },
    { name: "Marketing Videos", price: 35 }
];

const serviceList = document.getElementById("service-list");
const selectedServices = document.getElementById("selected-services");
const totalPrice = document.getElementById("total-price");
const calculateButton = document.getElementById("calculate-button");
const calculatorMessage = document.getElementById("calculator-message");

function displayServices() {
    services.forEach(function(service, index) {
        const card = document.createElement("label");
        card.className = "service-card";

        card.innerHTML = `
            <input type="checkbox" value="${index}">
            <div class="service-details">
                <strong>${service.name}</strong>
                <span>$${service.price.toFixed(2)}</span>
            </div>
        `;

        serviceList.appendChild(card);
    });
}

function getSelectedServices() {
    const checkboxes = document.querySelectorAll(
        '#service-list input[type="checkbox"]:checked'
    );

    return Array.from(checkboxes).map(function(checkbox) {
        return services[Number(checkbox.value)];
    });
}

function displaySelectedServices(selected) {
    if (selected.length === 0) {
        selectedServices.textContent = "No services selected yet.";
        return;
    }

    selectedServices.innerHTML = "";

    selected.forEach(function(service) {
        const item = document.createElement("div");
        item.className = "selected-item";

        const name = document.createElement("span");
        name.textContent = service.name;

        const price = document.createElement("strong");
        price.textContent = "$" + service.price.toFixed(2);

        item.appendChild(name);
        item.appendChild(price);
        selectedServices.appendChild(item);
    });
}

serviceList.addEventListener("change", function() {
    const selected = getSelectedServices();

    displaySelectedServices(selected);
    calculatorMessage.textContent =
        selected.length + (selected.length === 1
            ? " service selected."
            : " services selected.");

    totalPrice.textContent = "$0.00";
});

calculateButton.addEventListener("click", async function() {
    const selected = getSelectedServices();

    if (selected.length === 0) {
        calculatorMessage.textContent =
            "Please select at least one service.";
        totalPrice.textContent = "$0.00";
        return;
    }

    const formData = new URLSearchParams();

    selected.forEach(function(service) {
        formData.append("services", service.name);
    });

    calculateButton.disabled = true;
    calculateButton.textContent = "Calculating...";
    calculatorMessage.textContent = "Calculating your estimate...";

    try {
        const response = await fetch("/api/calculate", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: formData.toString()
        });

        const result = await response.text();

        if (!response.ok) {
            throw new Error(result);
        }

        const total = Number(result);

        if (!Number.isFinite(total)) {
            throw new Error("The server returned an invalid total.");
        }

        totalPrice.textContent = "$" + total.toFixed(2);
        calculatorMessage.textContent =
            "Your estimated total has been calculated by Java.";

    } catch (error) {
        calculatorMessage.textContent =
            "Could not connect to Java. Make sure the server is running.";

        console.error(error);
    } finally {
        calculateButton.disabled = false;
        calculateButton.textContent = "Calculate Price";
    }
});

displayServices();
