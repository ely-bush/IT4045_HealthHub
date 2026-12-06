async function loadProviders() {
    try {
        const adminDashboard = Boolean(document.getElementById('userTable'));
        const user = adminDashboard ? null : await window.HealthHubAuth.requireAuth();
        if (!adminDashboard && !user) {
            return;
        }
        const url = adminDashboard
            ? '/providers'
            : `/providers?userId=${encodeURIComponent(user.id)}`;
        const response = await fetch(url);

        if(!response.ok) {
            throw new Error('Status ' + response.status);
        }

        const providers = await response.json();
        const table = document.getElementById('providerTable');
        const grid = document.getElementById('providerGrid');
        if (table) {
            table.innerHTML = '';
        }
        if (grid) {
            grid.innerHTML = '';
        }
        if (providers.length === 0) {
            if (table) {
                table.innerHTML = '<tr><td colspan="5">No providers yet.</td></tr>';
            }
            if (grid) {
                grid.innerHTML = '<div class="empty-state">No providers on your care team yet.</div>';
            }
            return;
        }

        providers.forEach(provider => {
            if (table) {
                table.innerHTML += `
                    <tr>
                        <td>${escapeProviderText(provider.name)}</td>
                        <td>${escapeProviderText(provider.specialty)}</td>
                        <td>${escapeProviderText(provider.contactInfo)}</td>
                        <td>${escapeProviderText(provider.userId)}</td>
                        <td><button onclick="deleteProvider('${provider.id}')">Delete</button></td>
                    </tr>`;
            }
            if (grid) {
                grid.innerHTML += `
                    <article class="tile">
                        <div class="tile-avatar" aria-hidden="true">+</div>
                        <div class="tile-name">${escapeProviderText(provider.name)}</div>
                        <div class="tile-specialty">${escapeProviderText(provider.specialty)}</div>
                        <div class="tile-detail">${escapeProviderText(provider.contactInfo)}</div>
                        <button class="btn btn-danger" onclick="deleteProvider('${provider.id}')">Remove</button>
                    </article>`;
            }
        });
    } catch (error) {
        console.error(error);
    }
}

async function createProvider() {
    const adminDashboard = Boolean(document.getElementById('userTable'));
    const user = adminDashboard ? null : await window.HealthHubAuth.requireAuth();
    if (!adminDashboard && !user) {
        return;
    }
    const userEmail = adminDashboard
        ? document.getElementById('providerUserEmail').value.trim()
        : '';
    if (adminDashboard && !userEmail) {
        alert('User email is required.');
        return;
    }

    const provider = {
        name: document.getElementById('providerName').value.trim(),
        specialty: document.getElementById('providerSpecialty').value.trim(),
        contactInfo: document.getElementById('providerContact').value.trim()
    };

    if (!provider.name) {
        alert('Provider name is required.');
        return;
    }

    try {
        provider.userId = adminDashboard
            ? await window.HealthHubAuth.resolveUserIdByEmail(userEmail)
            : user.id;
        if (!provider.userId) {
            alert('No user found with that email address.');
            return;
        }

        const response = await fetch('/providers', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            credentials: 'same-origin',
            body: JSON.stringify(provider)
        });

        if (response.status === 400) {
            alert('No user found with that email address.');
            return;
        }

        if (!response.ok) {
            throw new Error(`Server rejected the provider (status ${response.status}).`);
        }

        //Clear input
        ['providerName', 'providerSpecialty', 'providerContact', 'providerUserEmail'].forEach(id => {
            const input = document.getElementById(id);
            if (input) {
                input.value = '';
            }
        });
        loadProviders();
    } catch (error) {
        console.error(error);
        alert(`Unable to create provider: ${error.message}`);
    }
}

async function deleteProvider(id) {
    const user = await window.HealthHubAuth.requireAuth();
    if (!user) {
        return;
    }
    const confirmed = confirm('Delete this provider?');

    if (!confirmed) {
        return;
    }

    try {
        const response = await fetch(`/providers/${id}`, {
            method: 'DELETE'
        });

        if (!response.ok) {
            throw new Error('Status ' + response.status);
        }

        loadProviders();

    } catch (error) {
        console.error(error);
    }
}

function escapeProviderText(value) {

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

document.addEventListener('DOMContentLoaded', () => {
    loadProviders();
});