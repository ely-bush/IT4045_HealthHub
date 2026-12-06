async function loadMedications() {
    try {
        const adminDashboard = Boolean(document.getElementById('userTable'));
        const user = adminDashboard ? null : await window.HealthHubAuth.requireAuth();
        if (!adminDashboard && !user) {
            return;
        }
        const url = adminDashboard
            ? '/medications'
            : `/medications?userId=${encodeURIComponent(user.id)}`;
        const response = await fetch(url);
        if (!response.ok) {
            throw new Error('Status ' + response.status);
        }
        const medications = await response.json();
        const table = document.getElementById('medicationTable');
        if (!table) {
            return;
        }
        table.innerHTML = '';

        if (medications.length === 0) {
            table.innerHTML = '<tr class="empty-row"><td colspan="5">No medications yet.</td></tr>';
            return;
        }

        medications.forEach(med => {
            table.innerHTML += `
                <tr>
                    <td>${escapeMedicationText(med.name)}</td>
                    <td>${escapeMedicationText(med.dosage)}</td>
                    <td>${escapeMedicationText(med.refillSchedule ?? '')}</td>
                    <td>${med.userId}</td>
                    <td><button onclick="deleteMedication('${med.id}')">Delete</button></td>
                </tr>`;
        });
    } catch (error) {
        console.error(error);
    }
}

document.addEventListener('DOMContentLoaded', loadMedications);

async function createMedication() {
    const adminDashboard = Boolean(document.getElementById('userTable'));
    const user = adminDashboard ? null : await window.HealthHubAuth.requireAuth();
    if (!adminDashboard && !user) {
        return;
    }
    const userEmail = adminDashboard
        ? document.getElementById('medicationUserEmail').value.trim()
        : '';
    if (adminDashboard && !userEmail) {
        alert('User email is required.');
        return;
    }

    try {
        const userId = adminDashboard
            ? await window.HealthHubAuth.resolveUserIdByEmail(userEmail)
            : user.id;
        if (!userId) {
            alert('No user found with that email address.');
            return;
        }

        const medication = {
            name: document.getElementById('medicationName').value.trim(),
            dosage: document.getElementById('medicationDosage').value.trim(),
            refillSchedule: document.getElementById('medicationRefill').value.trim(),
            instructions: document.getElementById('medicationInstructions').value.trim(),
            userId
        };

        if (!medication.name || !medication.dosage) {
            alert('Name and dosage are required.');
            return;
        }

        const response = await fetch('/medications', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            credentials: 'same-origin',
            body: JSON.stringify(medication)
        });

        if (!response.ok) {
            throw new Error(`Server rejected the medication (status ${response.status}).`);
        }

        // clear the boxes and reload the table
        ['medicationName', 'medicationDosage', 'medicationRefill',
            'medicationInstructions', 'medicationUserEmail']
            .forEach(id => {
                const input = document.getElementById(id);
                if (input) {
                    input.value = '';
                }
            });

        loadMedications();
    } catch (error) {
        console.error(error);
        alert(`Unable to create medication: ${error.message}`);
    }
}

async function deleteMedication(id) {
    const user = await window.HealthHubAuth.requireAuth();
    if (!user) {
        return;
    }
    if (!confirm('Delete this medication?')) {
        return;
    }

    try {
        const response = await fetch(`/medications/${id}`, { method: 'DELETE' });
        if (!response.ok) {
            throw new Error('Status ' + response.status);
        }
        loadMedications();
    } catch (error) {
        console.error(error);
    }
}

function escapeMedicationText(value) {
    return String(value ?? '')
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}