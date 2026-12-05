emailjs.init({
    publicKey: "rGXwemEe23C4KB8jQ",
});

const form = document.querySelector("form");

const formStatus = document.querySelector("#formStatus");
form.addEventListener("submit", function(event) {
    event.preventDefault();
    emailjs.sendForm("service_95pokhs", "template_gs5qn1f", form).then(() => {
        form.reset();
        formStatus.className = "success";
        formStatus.textContent = "Сообщение успешно отправлено!";
    }).catch((error) => {
        console.log(error);
        formStatus.className = "error";
        formStatus.textContent = "Ошибка отправки сообщения!"
    });
});

