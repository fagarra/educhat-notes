document.addEventListener("DOMContentLoaded", function () {
    const chatForm = document.getElementById("chatForm");
    const questionInput = document.getElementById("questionInput");
    const chatBox = document.getElementById("chatBox");
    const suggestionButtons = document.querySelectorAll(".suggestion");

    function addMessage(text, type) {
        const div = document.createElement("div");
        div.className = type === "user" ? "msg-user" : "msg-bot";
        div.textContent = text;
        chatBox.appendChild(div);
        chatBox.scrollTop = chatBox.scrollHeight;
    }

    async function sendQuestion(question) {
        addMessage(question, "user");

        try {
            const response = await fetch("/chat/ask", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({ question: question })
            });

            const data = await response.json();

            if (!response.ok || !data.success) {
                addMessage(data.answer || "Ocurrió un error al procesar la solicitud.", "bot");
                return;
            }

            addMessage(data.answer, "bot");
        } catch (error) {
            addMessage("No fue posible conectar con el servicio de chat.", "bot");
        }
    }

    chatForm.addEventListener("submit", async function (e) {
        e.preventDefault();
        const question = questionInput.value.trim();
        if (!question) return;

        questionInput.value = "";
        await sendQuestion(question);
    });

    suggestionButtons.forEach(button => {
        button.addEventListener("click", async function () {
            const question = this.textContent.trim();
            await sendQuestion(question);
        });
    });
});