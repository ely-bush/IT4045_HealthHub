async function loadMedications() {
    try {
        const response = await fetch('/medications');
        const medications = await response.json();
        const table = document.getElementById('medicationTable');
        table.innerHTML = '';

        medications.forEach(med => {
            table.innerHTML += `
                <tr>
                    <td>${med.name}</td>
                    <td>${med.dosage}</td>
                    <td>${med.refillSchedule ?? ''}</td>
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
    const medication = {
        name: document.getElementById('medicationName').value.trim(),
        dosage: document.getElementById('medicationDosage').value.trim(),
        refillSchedule: document.getElementById('medicationRefill').value.trim(),
        instructions: document.getElementById('medicationInstructions').value.trim(),
        userId: document.getElementById('medicationUserId').value.trim()
    };

    if (!medication.name || !medication.dosage || !medication.userId) {
        alert('Name, dosage and User ID are required.');
        return;
    }

    try {
        const response = await fetch('/medications', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(medication)
        });

        if (!response.ok) {
            throw new Error('Status ' + response.status);
        }

        // clear the boxes and reload the table
        ['medicationName', 'medicationDosage', 'medicationRefill',
            'medicationInstructions', 'medicationUserId']
            .forEach(id => document.getElementById(id).value = '');
        loadMedications();
    } catch (error) {
        console.error(error);
        alert('Unable to create medication. Check that the User ID is correct.');
    }
}

async function deleteMedication(id) {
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