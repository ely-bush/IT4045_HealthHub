//header and nav bar

const NAV_LINKS = [
    {href: 'appointments.html', label: 'Home'},
    {href: 'care-team.html',    label: 'Care Team'},
    {href: 'appointments.html', label: 'Appointments'},
    {href: 'medications.html',  label: 'Medications'},
    {href: 'problems.html',     label: 'Problems'},
    {href: 'profile.html',      label: 'Profile'}
];

(function () {
    const currentPage = location.pathname.split('/').pop() || 'appointments.html';

    const navLinks = NAV_LINKS.map(link => {
        const isActive = link.href === currentPage;
        return `<a href="${link.href}"${isActive ? ' class="active" aria-current="page"' : ''}>${link.label}</a>`;
    }).join('\n            ');

    const layoutHtml = `
<header class="site-header">
    <div class="header-inner">
        <a href="appointments.html" class="logo">HealthHub</a>
        <div id="sessionBox" class="session">
            <span>Logged in as <a href="profile.html" id="currentUserLink">Guest</a></span>
            <button type="button" id="logout-btn" class="btn btn-ghost btn-small">Log out</button>
        </div>
    </div>
</header>
 
<nav class="site-nav">
    <div class="nav-inner">
            ${navLinks}
    </div>
</nav>`;

    document.currentScript.insertAdjacentHTML('beforebegin', layoutHtml);
})();