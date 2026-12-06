// Shows a message under the form (red if it is an error, green if not)
function showMessage(text, isError) {
    const message = document.getElementById('signupMessage');
    message.textContent = text;

    if (isError) {
        message.className = 'login-error';
    } else {
        message.className = 'login-success';
    }
}

async function createAccount(event) {
    // stop the page from reloading when the form is submitted
    event.preventDefault();

    // get what the user typed in
    const name = document.getElementById('signupName').value.trim();
    const email = document.getElementById('signupEmail').value.trim();
    const password = document.getElementById('signupPassword').value;
    const confirmPassword = document.getElementById('signupConfirm').value;

    // check the form before sending anything to the server
    if (name === '' || email === '' || password === '') {
        showMessage('Please enter your name, email and password.', true);
        return;
    }

    if (password !== confirmPassword) {
        showMessage('The passwords do not match.', true);
        return;
    }

    try {
        // create the user
        const response = await fetch('/users', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ name: name, email: email, password: password })
        });

        if (response.status === 409) {
            // the email is already in the database
            showMessage('An account with that email already exists.', true);
            return;
        }

        if (response.status === 400) {
            // the server sends back what was wrong, like { email: "Please enter a valid email address" }
            const errors = await response.json();
            showMessage(Object.values(errors)[0], true);
            return;
        }

        if (!response.ok) {
            showMessage('Something went wrong. Please try again.', true);
            return;
        }

        // log the new user in so the other pages know who they are
        const loginResponse = await fetch('/auth/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email: email, password: password })
        });

        if (loginResponse.ok) {
            showMessage('Account created!', false);
            setTimeout(function () {
                window.location.href = 'appointments.html';
            }, 1000);
        } else {
            showMessage('Account created.', false);
            setTimeout(function () {
                window.location.href = 'login.html';
            }, 1500);
        }
    } catch (error) {
        console.error(error);
        showMessage('Could not reach the server. Please try again.', true);
    }
}

// run createAccount when the form is submitted
document.getElementById('signup-form').addEventListener('submit', createAccount);