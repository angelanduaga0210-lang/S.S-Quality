import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { KeycloakService } from 'keycloak-angular';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent implements OnInit {
  username: string = '';
  roles: string[] = [];

  userResponse: any = null;
  userError: any = null;
  userStatus: number | null = null;

  adminResponse: any = null;
  adminError: any = null;
  adminStatus: number | null = null;

  datosClienteResponse: any = null;
  datosClienteError: any = null;
  datosClienteStatus: number | null = null;

  constructor(
    private keycloakService: KeycloakService,
    private http: HttpClient,
    private cdr: ChangeDetectorRef
  ) {}

  async ngOnInit(): Promise<void> {
    const loggedIn = await this.keycloakService.isLoggedIn();
    if (!loggedIn) {
      return;
    }

    const kc = this.keycloakService.getKeycloakInstance();
    const tokenData = (kc.tokenParsed ?? {}) as Record<string, any>;

    this.username = tokenData['preferred_username'] || 'Usuario';

    const realmRoles: string[] = tokenData['realm_access']?.['roles'] ?? [];
    const instanceRoles: string[] = kc.realmAccess?.roles ?? [];
    const helperRoles: string[] = this.keycloakService.getUserRoles(true) ?? [];

    this.roles = Array.from(
      new Set([...realmRoles, ...instanceRoles, ...helperRoles])
    ).filter((role: string) => role.startsWith('ROLE_'));

    this.cdr.detectChanges();
  }

  logout() {
    this.keycloakService.logout('http://localhost:4200');
  }

  callUserEndpoint() {
    this.userResponse = null;
    this.userError = null;
    this.userStatus = null;
    this.cdr.detectChanges();

    this.http.get('http://localhost:8082/api/user').subscribe({
      next: (res: any) => {
        this.userResponse = res;
        this.userStatus = 200;
        this.cdr.detectChanges();
      },
      error: (err: any) => {
        this.userError = err.error || err.message;
        this.userStatus = err.status;
        this.cdr.detectChanges();
      }
    });
  }

  callAdminEndpoint() {
    this.adminResponse = null;
    this.adminError = null;
    this.adminStatus = null;
    this.cdr.detectChanges();

    this.http.get('http://localhost:8082/api/admin').subscribe({
      next: (res: any) => {
        this.adminResponse = res;
        this.adminStatus = 200;
        this.cdr.detectChanges();
      },
      error: (err: any) => {
        this.adminError = err.error || err.message;
        this.adminStatus = err.status;
        this.cdr.detectChanges();
      }
    });
  }

  callDatosClienteEndpoint() {
    this.datosClienteResponse = null;
    this.datosClienteError = null;
    this.datosClienteStatus = null;
    this.cdr.detectChanges();

    this.http.get('http://localhost:8082/api/datos-cliente').subscribe({
      next: (res: any) => {
        this.datosClienteResponse = res;
        this.datosClienteStatus = 200;
        this.cdr.detectChanges();
      },
      error: (err: any) => {
        this.datosClienteError = err.error || err.message;
        this.datosClienteStatus = err.status;
        this.cdr.detectChanges();
      }
    });
  }

  hasColumn(columnName: string): boolean {
    if (!this.datosClienteResponse || !Array.isArray(this.datosClienteResponse) || this.datosClienteResponse.length === 0) {
      return false;
    }
    return this.datosClienteResponse.some((row: any) => row[columnName] !== undefined && row[columnName] !== null);
  }
}


