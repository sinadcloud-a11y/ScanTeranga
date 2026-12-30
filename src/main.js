import { Capacitor } from '@capacitor/core';
import './style.css';

const app = document.querySelector('#app');
const isAndroidApp = Capacitor.isNativePlatform() && Capacitor.getPlatform() === 'android';

app.innerHTML = `
    <section class="welcome" aria-labelledby="title">
        <div class="brand-mark" aria-hidden="true">ST</div>
        <p class="eyebrow">PROTOTYPE ANDROID</p>
        <h1 id="title">ScanTeranga</h1>
        <p class="intro">Le lecteur manga pensé pour Android, construit à partir du moteur HakuNeko.</p>
        <div class="status" role="status">
            <span class="status-dot" aria-hidden="true"></span>
            ${isAndroidApp ? 'Application Android prête' : 'Aperçu web prêt'}
        </div>
        <div class="next-step">
            <h2>Première étape</h2>
            <p>Le conteneur Android est en place. L’intégration du catalogue et du moteur de récupération arrive ensuite.</p>
        </div>
        <p class="footnote">Aucun téléchargement manga n’est encore activé dans ce prototype.</p>
    </section>
`;
