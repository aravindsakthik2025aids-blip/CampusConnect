const eventList = document.getElementById("eventList");
const searchBox = document.getElementById("searchBox");
let events = [];

function formatDate(date) {
    if (!date) return "Date not set";
    return new Date(`${date}T00:00:00`).toLocaleDateString(undefined, {
        day: "numeric",
        month: "long",
        year: "numeric"
    });
}

function displayEvents(query = "") {
    const normalizedQuery = query.trim().toLocaleLowerCase();
    const filtered = events.filter(event =>
        `${event.title} ${event.category} ${event.venue}`
            .toLocaleLowerCase()
            .includes(normalizedQuery)
    );
    eventList.replaceChildren();

    if (!filtered.length) {
        const empty = document.createElement("p");
        empty.className = "text-secondary";
        empty.textContent = events.length
            ? "No matching events found."
            : "No events have been posted yet.";
        eventList.append(empty);
        return;
    }

    filtered.forEach(event => {
        const column = document.createElement("div");
        column.className = "col-md-4";
        const card = document.createElement("div");
        card.className = "card h-100 shadow-sm border-0";
        const body = document.createElement("div");
        body.className = "card-body p-4";

        const category = document.createElement("span");
        category.className = "badge text-bg-primary";
        category.textContent = event.category;
        const title = document.createElement("h5");
        title.className = "mt-3";
        title.textContent = event.title;
        const date = document.createElement("p");
        date.textContent = `Date: ${formatDate(event.eventDate)}`;
        const venue = document.createElement("p");
        venue.textContent = `Venue: ${event.venue}`;
        const count = document.createElement("p");
        count.textContent = `${event.registrationCount} / ${event.capacity} registered`;
        const link = document.createElement("a");
        link.className = "btn btn-primary";
        link.href = `event-details.html?id=${encodeURIComponent(event.eventId)}`;
        link.textContent = "View Event";

        body.append(category, title, date, venue, count, link);
        card.append(body);
        column.append(card);
        eventList.append(column);
    });
}

searchBox.addEventListener("input", () => displayEvents(searchBox.value));

apiRequest("/events")
    .then(data => {
        events = data;
        eventList.setAttribute("aria-busy", "false");
        displayEvents(searchBox.value);
    })
    .catch(error => {
        eventList.setAttribute("aria-busy", "false");
        eventList.replaceChildren();
        const message = document.createElement("p");
        message.className = "text-danger";
        message.textContent = error.message;
        eventList.append(message);
    });
