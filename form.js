const username = document.getElementById("name");
const email = document.getElementById("email");
const password = document.getElementById("password");
const category = document.getElementById("category");
const form = document.getElementById("form");

function isEmail(email) {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email);
}

function setErrorFor(input, message) {
    input.style.border = "2px solid red";
    //alert(message);
}

function setSuccessFor(input) {
    input.style.border = "2px solid green";
}

form.addEventListener("submit", (e) => {
    // e.preventDefault();
    // checkInputs();
    if (!checkInputs()) {
        e.preventDefault();
    }
});

function checkInputs() {
    let isValid = true;
    
    if (username.value.trim() === "") {
        setErrorFor(username, "Name cannot be blank");
        return false;
    }
    setSuccessFor(username);

    if (email.value.trim() === "") {
        setErrorFor(email, "Email cannot be blank");
        return false;
    }
    if (!isEmail(email.value.trim())) {
        setErrorFor(email, "Not a valid email");
        return false;
    }
    setSuccessFor(email);

    if (password.value.trim() === "") {
        setErrorFor(password, "Password cannot be blank");
        return false;
    }
    setSuccessFor(password);

    if (category.value.trim() === "") {
        setErrorFor(category, "Category cannot be blank");
        return false;
    }
    setSuccessFor(category);

    return true;
}
