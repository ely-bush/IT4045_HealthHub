document.addEventListener('DOMContentLoaded', async () => {
   const user = await window.HealthHubAuth.requireAuth();
   if (!user) {
       return; //send back to login page
   }

   const query = `?userId=${encodeURIComponent(user.id)}`;

    loadUpcomingAppointments(query);
    loadRecentUpdates(query);
});

async function loadUpcomingAppointments(query) {
    const box = document.getElementById('homeAppointments');

    try {
        const response = await fetch('/appointments' + query);
        if (!response.ok) {
            throw new Error(`Status ${response.status}`);
        }

        const  now = new Date();
        const upcoming = (await response.json())
            .filter(appointment => new Date(appointment.dateTime) >= now)
            .sort((a, b) => new Date(a.dateTime) - new Date(b.dateTime))
            .slice(0, 3);

        if (upcoming.length === 0) {
            box.textContent = 'No upcoming appointments.';
            return;
        }

        box.innerHTML = upcoming.map(appointment => `
            <div class="home-appointment">
                <strong>${escapeHomeText(formatDateTime(appointment.dateTime))}</strong>
                ${appointment.location ? ' at ' + escapeHomeText(appointment.location) : ''}
            </div>
        `).join('');

    } catch (error) {
        console.error('Unable to load appointments.', error);
        box.textContent = 'Could not load appointments.';
    }
}

async function loadRecentUpdates(query) {
    const list = document.getElementById('homeUpdates');

    const getList = url => fetch(url)
        .then(response => response.ok ? response.json() : [])
        .catch(() => []);

    const [medications, providers, problems] = await Promise.all([
        getList('/medications' + query),
        getList('/providers' + query),
        getList('/healthlogs' + query)
    ]);

    const items = [
        ...medications.map(m =>
            `<span class="tag tag-med">Medication</span>${escapeHomeText(m.name)}${m.dosage ? ' — ' + escapeHomeText(m.dosage) : ''}`),
        ...providers.map(p =>
            `<span class="tag">Care Team</span>${escapeHomeText(p.name)}${p.specialty ? ' — ' + escapeHomeText(p.specialty) : ''}`),
        ...problems.map(h =>
            `<span class="tag tag-problem">Problem</span>${escapeHomeText(h.condition)}`)
    ];

    list.innerHTML = items.length === 0
        ? '<li class="muted">No updates yet.</li>'
        : items.slice(0, 8).map(text => `<li>${text}</li>`).join('');
}

function formatDateTime(value) {
    const date = new Date(value);

    if (isNaN(date)) {
        return value;
    }
    return date.toLocaleString(undefined, {
        weekday: "short", month: "short", day: "numeric",
        hour: "numeric", minute: "2-digit"
    });
}

function escapeHomeText(value) {
    if (value === null || value === undefined) {
        return '';
    }

    return String(value)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}