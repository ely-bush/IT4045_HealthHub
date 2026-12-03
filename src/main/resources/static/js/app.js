// ---------- TODO: Read user information ----------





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