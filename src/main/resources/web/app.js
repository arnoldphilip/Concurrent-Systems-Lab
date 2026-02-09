const POLLING_INTERVAL = 1000;

async function fetchStats() {
    try {
        const response = await fetch('/api/stats');
        const data = await response.json();
        updateDashboard(data);
    } catch (error) {
        console.error('Error fetching stats:', error);
        document.getElementById('system-status').innerText = 'Connection Lost';
        document.getElementById('system-status').style.borderColor = '#ef4444';
        document.getElementById('system-status').style.color = '#ef4444';
    }
}

function updateDashboard(data) {
    // Basic Stats
    document.getElementById('stat-produced').innerText = data.totalProduced;
    document.getElementById('stat-consumed').innerText = data.totalConsumed;
    
    // Buffer
    const bufferPercent = (data.bufferSize / data.bufferCapacity) * 100;
    document.getElementById('buffer-progress').style.width = `${bufferPercent}%`;
    document.getElementById('buffer-text').innerText = `${data.bufferSize} / ${data.bufferCapacity}`;

    // Producers
    const producerContainer = document.getElementById('producer-list');
    updateActors(producerContainer, data.producers, 'Producer');

    // Consumers
    const consumerContainer = document.getElementById('consumer-list');
    updateActors(consumerContainer, data.consumers, 'Consumer');

    // Logs
    const logContainer = document.getElementById('log-container');
    logContainer.innerHTML = '';
    data.logs.reverse().forEach(log => {
        const entry = document.createElement('div');
        entry.className = 'log-entry';
        const timestamp = new Date().toLocaleTimeString();
        entry.innerHTML = `<span>[${timestamp}]</span> ${log}`;
        logContainer.appendChild(entry);
    });
}

function updateActors(container, actors, label) {
    container.innerHTML = '';
    Object.entries(actors).forEach(([id, state]) => {
        const div = document.createElement('div');
        const isActive = state === 'PRODUCING' || state === 'PROCESSING';
        div.className = `actor-item ${isActive ? 'active' : 'waiting'}`;
        div.innerHTML = `
            <span>${label} #${id}</span>
            <div style="display:flex; align-items:center; gap:0.5rem">
                <span style="font-size:0.75rem; color:var(--text-dim)">${state}</span>
                <div class="status-dot"></div>
            </div>
        `;
        container.appendChild(div);
    });
}

// Start polling
setInterval(fetchStats, POLLING_INTERVAL);
fetchStats();
