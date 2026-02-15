const aname= document.getElementById("aname");
const apass= document.getElementById("apass");
const submit= document.getElementById("submit");
const errorEl = document.getElementById("admin-error");
submit.addEventListener("click", (e)=>{
    if(!checkInputs()){
        e.preventDefault();
    }
});

function setErrorFor(input, message) {
    input.style.border = "2px solid red";
    if (errorEl) {
        errorEl.textContent = message;
    }
}

function setSuccessFor(input) {
    input.style.border = "2px solid green";
    if (errorEl) {
        errorEl.textContent = "";
    }
}

function checkInputs(){
    if(aname.value.trim() ===""){
        setErrorFor(aname, "Name cannot be blank");
        return false;
    }
    setSuccessFor(aname);

    if(apass.value.trim() ===""){
        setErrorFor(apass, "Password cannot be blank");
        return false;
    }
    setSuccessFor(apass);
    return true;
}