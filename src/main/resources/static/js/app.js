document.addEventListener('DOMContentLoaded', async () => {
    const user = await window.HealthHubAuth.requireAuth();
    if (!user) {
        return;
    }

    const name = document.getElementById('profileName');
    const email = document.getElementById('profileEmail');
    if (name) {
        name.textContent = user.name || 'HealthHub User';
    }
    if (email) {
        email.textContent = user.email || '';
    }
});

// ---------- "Add New" forms ----------

function toggleForm(id) {
    const form = document.getElementById(id);
    form.classList.toggle('open');
    if (form.classList.contains('open')) {
        const firstInput = form.querySelector('input:not([type="hidden"])');
        if (firstInput) {
            firstInput.focus();
        }
    }
}