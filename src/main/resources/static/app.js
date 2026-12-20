const api = "/api/ballots";
const list = document.querySelector("#ballots");
const pin = document.querySelector("#pin");
const createForm = document.querySelector("#create");

// Use textContent so questions and choices are always displayed as plain text.
function add(parent, tag, text) {
    const element = document.createElement(tag);
    element.textContent = text;
    parent.append(element);
    return element;
}

async function loadBallots() {
    try {
        const response = await fetch(api);
        if (!response.ok) throw new Error();
        const ballots = await response.json();
        list.replaceChildren();
        if (ballots.length === 0) {
            add(list, "p", pin ? "No ballots yet." : "No ballots yet. Create one on the Admin page.");
        }
        for (const ballot of ballots) {
            showBallot(ballot);
        }
    } catch {
        list.textContent = "Could not load ballots. Please refresh the page.";
    }
}

async function send(path, method, fields, message) {
    const headers = {};
    if (pin) headers["X-Admin-Pin"] = pin.value;
    try {
        const response = await fetch(api + path, {
            method: method,
            headers: headers,
            body: new URLSearchParams(fields)
        });
        if (!response.ok) {
            message.textContent = await response.text();
            return false;
        }
        message.textContent = "";
        await loadBallots();
        return true;
    } catch {
        message.textContent = "Connection error. Refresh to check the ballot.";
        return false;
    }
}

if (createForm) {
    createForm.onsubmit = async function (event) {
        event.preventDefault();
        const message = createForm.querySelector("p");
        if (await send("", "POST", new FormData(createForm), message)) {
            createForm.reset();
            message.textContent = "Ballot created.";
        }
    };
}

function showBallot(ballot) {
    const card = add(list, "article", "");
    const status = add(card, "span", ballot.open ? "Open" : "Closed");
    status.className = ballot.open ? "open" : "closed";
    add(card, "h2", ballot.question);

    if (pin || !ballot.open) {
        for (const choice of ballot.choices) {
            const row = add(card, "div", choice.label);
            add(row, "b", choice.votes + (choice.votes === 1 ? " vote" : " votes"));
        }
    }

    if (pin) {
        const toggle = add(card, "button", ballot.open ? "Close voting" : "Reopen voting");
        const remove = add(card, "button", "Delete");
        remove.className = "delete";
        const message = add(card, "p", "");
        toggle.onclick = () => send("/" + ballot.id, "PUT", {open: !ballot.open}, message);
        remove.onclick = () => {
            if (confirm("Delete this ballot and all its votes?")) {
                send("/" + ballot.id, "DELETE", {}, message);
            }
        };
    } else if (ballot.open) {
        showVotingForm(card, ballot);
    }
}

function showVotingForm(card, ballot) {
    const form = add(card, "form", "");
    for (const choice of ballot.choices) {
        const label = add(form, "label", choice.label);
        const radio = document.createElement("input");
        radio.type = "radio";
        radio.name = "choiceId";
        radio.value = choice.id;
        radio.required = true;
        label.prepend(radio);
    }
    add(form, "button", "Submit vote");
    const message = add(form, "p", "");
    message.setAttribute("role", "status");
    form.onsubmit = async function (event) {
        event.preventDefault();
        const fields = new FormData(form);
        fields.set("studentId", document.querySelector("#studentId").value);
        if (await send("/" + ballot.id + "/votes", "POST", fields, message)) {
            const updated = document.getElementById("ballot-" + ballot.id);
            if (updated) add(updated, "p", "Vote recorded.");
        }
    };
    card.id = "ballot-" + ballot.id;
}

loadBallots();
