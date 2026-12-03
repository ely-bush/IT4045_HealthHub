async function loadProviders() {
    try {
        const response = await fetch('/providers');

        if(!response.ok) {
            throw new Error('Status ' + response.status);
        }

        const providers = await response.json();
        const table = document.getElementById('providerTable');
        table.innerHTML = '';

        if (providers.length === 0) {
            table.innerHTML = `
            <tr>
                <td colspan="5">No providers yet.</td>
            </tr>
            `;
            return;
        }

        providers.forEach(provider => {
            table.innerHTML += `
                <tr>
                    <td>${escapeProviderText(provider.name)}</td>
                    <td>${escapeProviderText(provider.specialty)}</td>
                    <td>${escapeProviderText(provider.contactInfo)}</td>
                    <td>${escapeProviderText(provider.userId)}</td>
                    <td><button onclick="deleteProvider('${provider.id}')">Delete</button> </td>
                </tr>
            `;
        });
    } catch (error) {
        console.error(error);
    }
}

async function createProvider() {
    const provider = {
        name: document.getElementById('providerName').value.trim(),
        specialty: document.getElementById('providerSpecialty').value.trim(),
        contactInfo: document.getElementById('providerContact').value.trim(),
        userId: document.getElementById('providerUserId').value.replace(/["'\s]/g, '')    };

    if (!provider.name) {
        alert('Provider name is required.');
        return;
    }

    if (!provider.userId) {
        alert('User ID is required.');
        return;
    }

    try {
        const response = await fetch('/providers', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(provider)
        });

        if (response.status === 400) {
            alert('No user found with that User ID.');
            return;
        }

        if (!response.ok) {
            throw new Error('Status' + response.status);
        }

        //Clear input
        ['providerName', 'providerSpecialty', 'providerContact', 'providerUserId'].forEach(id => document.getElementById(id).value = '');

        loadProviders();
    } catch (error) {
        console.error(error);
        alert('Unable to create provider.');
    }
}

async function deleteProvider(id) {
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