function login(event) {
    event.preventDefault();

    const email = document.getElementById('email').value.trim();
    const password = document.getElementById('password').value.trim();
    const error = document.getElementById('error');

    if (email === 'admin@school.com' && password === 'admin') {
        localStorage.setItem('connectedUser', email);
        window.location.href = 'dashboard.html';
        return;
    }

    error.textContent = 'Email ou mot de passe incorrect';
}

function logout() {
    localStorage.removeItem('connectedUser');
    window.location.href = 'index.html';
}

function checkAuth() {
    if (!localStorage.getItem('connectedUser')) {
        window.location.href = 'index.html';
    }
}

const API_BASE = 'http://localhost:9000/api';

async function chargerJson(type) {
    const response = await fetch(`${API_BASE}/${type}`);
    if (!response.ok) throw new Error(`HTTP ${response.status}`);
    return response.json();
}

async function chargerDashboard() {
    try {
        const [classes, etudiants, professeurs, cours, seances, presences, notifications] = await Promise.all([
            chargerJson('classes'),
            chargerJson('etudiants'),
            chargerJson('professeurs'),
            chargerJson('cours'),
            chargerJson('seances'),
            chargerJson('presences'),
            chargerJson('notifications')
        ]);

        setText('statClasses', classes.length);
        setText('statEtudiants', etudiants.length);
        setText('statProfesseurs', professeurs.length);
        setText('statCours', cours.length);
        setText('statSeances', seances.length);
        setText('statNotifications', notifications.length);

        const present = presences.filter(p => p.statut === 'Present').length;
        const absent = presences.filter(p => p.statut === 'Absent').length;
        const retard = presences.filter(p => p.statut === 'Retard').length;
        const justifie = presences.filter(p => p.statut === 'Justifie').length;
        const totalPresences = presences.length || 1;
        const presenceRate = Math.round((present / totalPresences) * 100);

        setText('countPresent', present);
        setText('countAbsent', absent);
        setText('countRetard', retard);
        setText('countJustifie', justifie);
        setText('presenceRate', `${presenceRate}%`);

        setBar('barPresent', present, totalPresences);
        setBar('barAbsent', absent, totalPresences);
        setBar('barRetard', retard, totalPresences);
        setBar('barJustifie', justifie, totalPresences);
        setRingRate(presenceRate);

        const avgEtudiantsClasse = classes.length ? (etudiants.length / classes.length).toFixed(1) : '0';
        const avgSeancesCours = cours.length ? (seances.length / cours.length).toFixed(1) : '0';
        setText('avgEtudiantsClasse', avgEtudiantsClasse);
        setText('avgSeancesCours', avgSeancesCours);
        setText('absencesTotal', absent);
        setText('retardsTotal', retard);

        renderCoursChart(cours);
    } catch (error) {
        console.error('[DASHBOARD] Erreur:', error);
    }
}

function setText(id, value) {
    const el = document.getElementById(id);
    if (el) el.textContent = value;
}

function setBar(id, value, total) {
    const el = document.getElementById(id);
    if (el) el.style.width = `${Math.max(6, Math.round((value / total) * 100))}%`;
}

function setRingRate(rate) {
    const ring = document.getElementById('presenceRing');
    if (ring) ring.style.setProperty('--rate', `${rate}%`);
}

function renderCoursChart(cours) {
    const container = document.getElementById('coursChart');
    if (!container) return;
    container.innerHTML = '';
    const max = Math.max(1, ...cours.map(() => 1));

    cours.forEach((item, index) => {
        const row = document.createElement('div');
        row.className = 'mini-chart-item';
        row.innerHTML = `
            <div class="mini-chart-head">
                <span>${item.nom}</span>
                <strong>${item.jour}</strong>
            </div>
            <div class="mini-chart-track">
                <div class="mini-chart-fill" style="width:${Math.round(((index + 1) / Math.max(cours.length, max)) * 100)}%"></div>
            </div>
        `;
        container.appendChild(row);
    });
}

async function chargerDonnees(type) {
    try {
        console.log(`[LOAD] Chargement ${type}...`);
        const response = await fetch(`${API_BASE}/${type}`);
        if (!response.ok) throw new Error(`HTTP ${response.status}`);
        const data = await response.json();
        console.log(`[LOAD] ${type} reçu:`, data);
        populerTableau(type, data);
    } catch (error) {
        console.error(`[ERROR] Erreur chargement ${type}:`, error);
    }
}

function populerTableau(type, data) {
    const tables = {
        'classes': ['nom', 'filiere'],
        'etudiants': ['nom', 'prenom', 'email', 'code', 'classe'],
        'professeurs': ['nom', 'prenom', 'email', 'admin'],
        'cours': ['nom', 'jour', 'heure', 'classe', 'prof'],
        'seances': ['cours', 'date'],
        'presences': ['etudiant', 'seance', 'statut'],
        'notifications': ['etudiant', 'message']
    };

    const table = document.querySelector('table');
    if (!table) return;

    const tbody = table.querySelector('tbody');
    if (!tbody) return;

    while (tbody.rows.length > 0) tbody.deleteRow(0);

    data.forEach(item => {
        const row = tbody.insertRow();
        const cols = tables[type] || [];

        row.insertCell().textContent = item.id || '';
        cols.forEach(col => {
            row.insertCell().textContent = item[col] || '';
        });

        if (type === 'classes') {
            row.insertCell().innerHTML = `<a href="#" onclick='modifierClasse(${JSON.stringify(item.id)}, ${JSON.stringify(item.nom)}, ${JSON.stringify(item.filiere)})'>Modifier</a> | <a href="#" onclick='supprimerClasse(${JSON.stringify(item.id)})'>Supprimer</a>`;
        } else {
            row.insertCell().innerHTML = 'Non disponible';
        }
    });
}

function remplirFormClasse(nom, filiere) {
    const nomInput = document.querySelector('input[name="nom"]');
    const filiereInput = document.querySelector('input[name="filiere"]');
    if (nomInput) nomInput.value = nom;
    if (filiereInput) filiereInput.value = filiere;
}

async function modifierClasse(id, nom, filiere) {
    const nouveauNom = prompt('Nouveau nom de classe', nom);
    if (nouveauNom === null) return;
    const nouvelleFiliere = prompt('Nouvelle filière', filiere);
    if (nouvelleFiliere === null) return;

    try {
        const response = await fetch(`${API_BASE}/classes`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ id, nom: nouveauNom, filiere: nouvelleFiliere })
        });
        const result = await response.json();
        if (result.success) chargerDonnees('classes');
        else alert(result.error || 'Erreur modification');
    } catch (error) {
        alert('Erreur modification: ' + error.message);
    }
}

async function supprimerClasse(id) {
    if (!confirm('Supprimer cette classe ?')) return;

    try {
        const response = await fetch(`${API_BASE}/classes?id=${id}`, {
            method: 'DELETE'
        });
        const result = await response.json();
        if (result.success) chargerDonnees('classes');
        else alert(result.error || 'Erreur suppression');
    } catch (error) {
        alert('Erreur suppression: ' + error.message);
    }
}

function typeCourant() {
    const pathname = window.location.pathname;
    return pathname.includes('classes') ? 'classes' :
           pathname.includes('etudiants') ? 'etudiants' :
           pathname.includes('professeurs') ? 'professeurs' :
           pathname.includes('cours') ? 'cours' :
           pathname.includes('seances') ? 'seances' :
           pathname.includes('presences') ? 'presences' :
           pathname.includes('notifications') ? 'notifications' : '';
}

function modifierElement(id) {
    if (typeCourant() === 'classes') return modifierClasse(id, '', '');
    alert('Modification non disponible sur cette page pour le moment');
}

function supprimerElement(id) {
    if (typeCourant() === 'classes') return supprimerClasse(id);
    alert('Suppression non disponible sur cette page pour le moment');
}

async function ajouterLigne(button) {
    const panel = button.closest('.panel');
    const inputs = panel.querySelectorAll('input, select, textarea');

    const data = {};
    inputs.forEach(input => {
        if (input.name) data[input.name] = input.value;
    });

    const type = typeCourant();

    console.log(`[ADD] Ajout à ${type}:`, data);

    try {
        const response = await fetch(`${API_BASE}/${type}`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        });
        const result = await response.json();
        console.log(`[ADD] Réponse:`, result);
        if (result.success) {
            inputs.forEach(i => i.value = '');
            console.log(`[ADD] Succès, rechargement...`);
            chargerDonnees(type);
        } else {
            alert('Erreur lors de l\'ajout');
        }
    } catch (error) {
        console.error('[ADD] Erreur:', error);
        alert('Erreur: ' + error.message);
    }
}
