// Extract event ID from URL parameters
function getEventIdFromUrl() {
    const urlParams = new URLSearchParams(window.location.search);
    return urlParams.get('id');
}

// Template for event detail page
const eventDetailTemplate = `
<section>
    {{#partnerEvent}}
        <span class="partner-badge">
            <small>Partner Event</small>
        </span>
    {{/partnerEvent}}

    <hgroup class="event-header" id="{{id}}">
        <p>{{eventDate}} | {{venue}}</p>
        <h2>
            {{#partnerEvent}}«{{eventGroupName}}» {{/partnerEvent}}{{name}}
        </h2>
    </hgroup>

    <p>
        <a href="{{link}}" target="_blank">Teilnehmen auf Mobilizon</a>
    </p>

    {{#rsvpLimit}}
        {{#eventFull}}
            <p class="rsvp">Event ausgebucht, trag dich auf der Warteliste ein!</p>
        {{/eventFull}}
        {{^eventFull}}
            <p class="rsvp">Noch {{openRsvp}} von {{rsvpLimit}} Plätzen frei!</p>
        {{/eventFull}}
    {{/rsvpLimit}}

    <p>
        <a id="ical-link" href="{{iCalLink}}">Termin speichern</a>
    </p>

    <h3>Details zum Event</h3>
    <div class="event-details">
        {{{details}}}
    </div>
</section>
<hr>
<section>
    <h2>Über uns</h2>
    <p>
        Die JUG Mainz bietet eine Plattform für Java und JVM Entwickler:innen im Raum
        Mainz um sich über aktuelle Themen auszutauschen. Seit unserer Gründung im Jahr 2017
        organisiert unsere Community Vorträge zum Thema Java und Software Entwicklung darüber hinaus. Bei
        unseren
        Treffen legen wir Wert auf ein positives soziales Miteinander. <br>
    </p>
</section>
<section>
    <h2>Alle Events</h2>
    <p>
        Du findest alle unsere geplanten und vergangenen Events auf der <a href="/">Startseite</a>
    </p>
</section>
`;

const errorTemplate = `
<section>
    <h2>Event nicht gefunden</h2>
    <p>
        Das angeforderte Event konnte nicht gefunden werden.
    </p>
    <p>
        <a href="/">Zurück zur Startseite</a>
    </p>
</section>
`;

// Render the event detail
const renderEventDetail = async () => {
    const eventId = getEventIdFromUrl();
    const mainContent = document.querySelector('main');

    if (!eventId) {
        mainContent.innerHTML = Mustache.render(errorTemplate);
        document.title = 'Event nicht gefunden - JUG Mainz';
        return;
    }

    try {
        const response = await fetch(`/api/meetup/${eventId}`);

        if (!response.ok) {
            mainContent.innerHTML = Mustache.render(errorTemplate);
            document.title = 'Event nicht gefunden - JUG Mainz';
            return;
        }

        const event = await response.json();

        // Check if event is full
        if (event.rsvpLimit && event.openRsvp < 1) {
            event.eventFull = true;
        }

        // Clean up details formatting
        event.details = (event.details || '').split('\\').join('');

        // Render the event
        const content = Mustache.render(eventDetailTemplate, event);
        mainContent.innerHTML = content;

        // Update page title
        document.title = `${event.name} - JUG Mainz`;

        // Update meta description for better social media sharing
        const metaDescription = document.querySelector('meta[name="Description"]');
        if (metaDescription) {
            metaDescription.content = `${event.name} - ${event.eventDate}`;
        }

        // Add Open Graph meta tags for better social media sharing
        addOpenGraphTags(event);

    } catch (error) {
        console.error('Error fetching event:', error);
        mainContent.innerHTML = Mustache.render(errorTemplate);
        document.title = 'Event nicht gefunden - JUG Mainz';
    }
};

// Add Open Graph meta tags for social media sharing
function addOpenGraphTags(event) {
    const head = document.querySelector('head');

    // Remove existing OG tags
    document.querySelectorAll('meta[property^="og:"]').forEach(tag => tag.remove());
    document.querySelectorAll('meta[name^="twitter:"]').forEach(tag => tag.remove());

    const tags = [
        { property: 'og:title', content: `${event.name} - JUG Mainz` },
        { property: 'og:description', content: `${event.eventDate} | ${event.venue}` },
        { property: 'og:type', content: 'event' },
        { property: 'og:url', content: window.location.href },
        { name: 'twitter:card', content: 'summary' },
        { name: 'twitter:title', content: `${event.name} - JUG Mainz` },
        { name: 'twitter:description', content: `${event.eventDate} | ${event.venue}` }
    ];

    tags.forEach(tag => {
        const meta = document.createElement('meta');
        if (tag.property) {
            meta.setAttribute('property', tag.property);
        }
        if (tag.name) {
            meta.setAttribute('name', tag.name);
        }
        meta.setAttribute('content', tag.content);
        head.appendChild(meta);
    });
}

function renderSponsorItem(event) {
    const template = `
        <a href="{{url}}">
            <img src="img/sponsors/{{imgName}}" alt="{{name}}" width="167">
        </a>
    `;

    const content = Mustache.render(template, event);
    const li = document.createElement('li');
    li.className = 'sponsor-panel';
    li.innerHTML = content;
    return li;
}

function renderPartnerItem(event) {
    const template = `
        <a href="{{url}}">
            <img src="img/partners/{{imgName}}" alt="{{name}}" width="167">
        </a>
    `;

    const content = Mustache.render(template, event);
    const li = document.createElement('li');
    li.className = 'partner-panel';
    li.innerHTML = content;
    return li;
}

const renderSponsors = async () => {
    const response = await fetch('/api/sponsor?sortBy=random');
    const sponsorsJson = await response.json();
    const sponsors = document.getElementById('sponsor-list');
    sponsorsJson.forEach(element => sponsors.appendChild(renderSponsorItem(element)));
};

const renderPartners = async () => {
    const response = await fetch('/api/partner?sortBy=random');
    const partnersJson = await response.json();
    const partners = document.getElementById('partner-list');
    partnersJson.forEach(element => partners.appendChild(renderPartnerItem(element)));
};

// Render everything
renderEventDetail();
renderSponsors();
renderPartners();
