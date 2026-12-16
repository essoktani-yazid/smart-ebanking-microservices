import { Injectable, signal } from '@angular/core';
import Keycloak from 'keycloak-js';

@Injectable({ providedIn: 'root' })
export class CreditAuthService {
  private readonly keycloak = new Keycloak({
    url: 'http://localhost:8181',
    realm: 'ebank',
    clientId: 'ebank-angular'
  });
  private readonly sessionUser = signal<string | null>(null);
  private readonly sessionRoles = signal<string[]>([]);
  private initialization?: Promise<void>;
  readonly user = this.sessionUser.asReadonly();
  readonly roles = this.sessionRoles.asReadonly();
  readonly ready = signal(false);
  readonly error = signal('');

  initialize(): Promise<void> {
    this.initialization ??= this.keycloak.init({
      onLoad: 'check-sso',
      pkceMethod: 'S256',
      checkLoginIframe: false,
      silentCheckSsoRedirectUri: location.origin + '/silent-check-sso.html',
      silentCheckSsoFallback: false
    }).then(() => this.readSession()).catch(() => {
      this.error.set('Keycloak est indisponible. Vérifiez que le service de connexion est démarré.');
    }).finally(() => this.ready.set(true));
    return this.initialization;
  }

  async login(): Promise<void> {
    this.error.set('');
    try {
      await this.keycloak.login({ redirectUri: location.origin + '/credits', locale: 'fr' });
    } catch {
      this.error.set('Impossible d’ouvrir la connexion Keycloak.');
    }
  }

  async logout(): Promise<void> {
    try {
      await this.keycloak.logout({ redirectUri: location.origin + '/credits' });
    } catch {
      this.keycloak.clearToken();
      this.readSession();
    }
  }

  async accessToken(): Promise<string> {
    await this.initialize();
    if (!this.keycloak.authenticated) {
      throw new Error('Connectez-vous à E-Bank.');
    }
    try {
      await this.keycloak.updateToken(30);
      this.readSession();
      return this.keycloak.token!;
    } catch {
      this.keycloak.clearToken();
      this.readSession();
      throw new Error('Votre session a expiré. Reconnectez-vous.');
    }
  }

  private readSession(): void {
    this.sessionUser.set(this.keycloak.tokenParsed?.['preferred_username'] ?? null);
    this.sessionRoles.set(this.keycloak.realmAccess?.roles ?? []);
  }
}
