async function loadHealthLogs() {
    try {
        const adminDashboard = Boolean(document.getElementById('userTable'));
        const user = adminDashboard ? null : await window.HealthHubAuth.requireAuth();
        if (!adminDashboard && !user) {
            return;
        }

        const url = adminDashboard
            ? '/health-logs'
            : `/health-logs?userId=${encodeURIComponent(user.id)}`;
        const response = await fetch(url);
        if (!response.ok) {
            throw new Error(`Status ${response.status}`);
        }
        const healthLogs = await response.json();
        const table = document.getElementById('healthLogTable');
        if (!table) {
            return;
        }
        table.innerHTML = '';
        if (healthLogs.length === 0) {
            table.innerHTML = '<tr class="empty-row"><td colspan="5">No problems recorded.</td></tr>';
            return;
        }

        healthLogs.forEach(log => {
            table.innerHTML += `
                <tr>
                    <td>${escapeHealthLogText(log.condition)}</td>
                    <td>${escapeHealthLogText(log.symptoms)}</td>
                    <td>${escapeHealthLogText(log.familyHistory)}</td>
                    <td>${escapeHealthLogText(log.userId)}</td>
                    <td><button onclick="deleteHealthLog('${log.id}')">Delete</button></td>
                </tr>`;
        });
    } catch (error) {
        console.error('Unable to load health problems.', error);
    }
}

async function createHealthLog() {
    const adminDashboard = Boolean(document.getElementById('userTable'));
    const user = adminDashboard ? null : await window.HealthHubAuth.requireAuth();
    if (!adminDashboard && !user) {
        return;
    }

    const userEmail = adminDashboard
        ? document.getElementById('healthUserEmail').value.trim()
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

        const healthLog = {
            condition: document.getElementById('healthCondition').value.trim(),
            symptoms: document.getElementById('healthSymptoms').value.trim(),
            familyHistory: document.getElementById('healthFamilyHistory').value.trim(),
            userId
        };
        if (!healthLog.condition) {
            window.alert('Condition is required.');
            return;
        }

        const response = await fetch('/health-logs', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            credentials: 'same-origin',
            body: JSON.stringify(healthLog)
        });
        if (!response.ok) {
            throw new Error(`Server rejected the health problem (status ${response.status}).`);
        }

        ['healthCondition', 'healthSymptoms', 'healthFamilyHistory']
            .forEach(id => document.getElementById(id).value = '');
        if (adminDashboard) {
            document.getElementById('healthUserEmail').value = '';
        }
        loadHealthLogs();
    } catch (error) {
        console.error('Unable to create health problem.', error);
        window.alert(`Unable to save this health problem: ${error.message}`);
    }
}

async function deleteHealthLog(id) {
    if (!window.confirm('Delete this health problem?')) {
        return;
    }
    try {
        const response = await fetch(`/health-logs/${encodeURIComponent(id)}`, {
            method: 'DELETE',
            credentials: 'same-origin'
        });
        if (!response.ok) {
            throw new Error(`Status ${response.status}`);
        }
        loadHealthLogs();
    } catch (error) {
        console.error('Unable to delete health problem.', error);
        window.alert('Unable to delete this health problem. Please try again.');
    }
}

function escapeHealthLogText(value) {
    return String(value ?? '')
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

document.addEventListener('DOMContentLoaded', loadHealthLogs);