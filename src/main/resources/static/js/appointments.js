async function loadAppointments() {
    try {
        const adminDashboard = Boolean(document.getElementById('userTable'));
        const user = adminDashboard ? null : await window.HealthHubAuth.requireAuth();
        if (!adminDashboard && !user) {
            return;
        }

        const url = adminDashboard
            ? '/appointments'
            : `/appointments?userId=${encodeURIComponent(user.id)}`;
        const response = await fetch(url);
        if (!response.ok) {
            throw new Error(`Status ${response.status}`);
        }
        const appointments = await response.json();
        const table = document.getElementById('appointmentTable');
        if (!table) {
            return;
        }
        table.innerHTML = '';
        if (appointments.length === 0) {
            table.innerHTML = '<tr class="empty-row"><td colspan="5">No upcoming appointments.</td></tr>';
            return;
        }

        appointments.forEach(appointment => {
            table.innerHTML += `
                <tr>
                    <td>${escapeAppointmentText(appointment.dateTime)}</td>
                    <td>${escapeAppointmentText(appointment.location)}</td>
                    <td>${escapeAppointmentText(appointment.notes)}</td>
                    <td>${escapeAppointmentText(appointment.userId)}</td>
                    <td><button onclick="deleteAppointment('${appointment.id}')">Delete</button></td>
                </tr>`;
        });
    } catch (error) {
        console.error('Unable to load appointments.', error);
    }
}

async function createAppointment() {
    const adminDashboard = Boolean(document.getElementById('userTable'));
    const user = adminDashboard ? null : await window.HealthHubAuth.requireAuth();
    if (!adminDashboard && !user) {
        return;
    }

    const userEmail = adminDashboard
        ? document.getElementById('appointmentUserEmail').value.trim()
        : '';
    if (adminDashboard && !userEmail) {
        window.alert('User email is required.');
        return;
    }

    try {
        const userId = adminDashboard
            ? await window.HealthHubAuth.resolveUserIdByEmail(userEmail)
            : user.id;
        if (!userId) {
            window.alert('No user found with that email address.');
            return;
        }

        const appointment = {
            dateTime: document.getElementById('appointmentDateTime').value,
            location: document.getElementById('appointmentLocation').value.trim(),
            notes: document.getElementById('appointmentNotes').value.trim() || '',
            userId
        };
        if (!appointment.dateTime || !appointment.location) {
            window.alert('Date/time and location are required.');
            return;
        }

        const response = await fetch('/appointments', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            credentials: 'same-origin',
            body: JSON.stringify(appointment)
        });
        if (!response.ok) {
            throw new Error(`Server rejected the appointment (status ${response.status}).`);
        }

        ['appointmentDateTime', 'appointmentLocation', 'appointmentNotes']
            .forEach(id => document.getElementById(id).value = '');
        if (adminDashboard) {
            document.getElementById('appointmentUserEmail').value = '';
        }
        loadAppointments();
    } catch (error) {
        console.error('Unable to create appointment.', error);
        window.alert(`Unable to create appointment: ${error.message}`);
    }
}

async function deleteAppointment(id) {
    if (!window.confirm('Delete this appointment?')) {
        return;
    }
    try {
        const response = await fetch(`/appointments/${encodeURIComponent(id)}`, {
            method: 'DELETE',
            credentials: 'same-origin'
        });
        if (!response.ok) {
            throw new Error(`Status ${response.status}`);
        }
        loadAppointments();
    } catch (error) {
        console.error('Unable to delete appointment.', error);
        window.alert('Unable to delete appointment. Please try again.');
    }
}

function escapeAppointmentText(value) {
    return String(value ?? '')
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

document.addEventListener('DOMContentLoaded', loadAppointments);