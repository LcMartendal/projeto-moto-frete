import { HttpClient } from '@angular/common/http';
import { Injectable, DestroyRef } from '@angular/core';
import { Observable, filter } from 'rxjs';
import { DadosLocalizacaoMotoboy } from '../../models/usuario/motoboy.model';
import { ApiResponse } from '../../models/api-response.model';
import { PontoRota } from '../../models/frete/frete.model';
import { AuthService } from '../autenticacao-service/auth.service';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

@Injectable({
  providedIn: 'root',
})
export class MotoboyService {
  private apiUrl = 'http://localhost:8080/motoboys';

  private watchId?: number;
  private isTracking = false;

  constructor(
    private http: HttpClient,
    private authService: AuthService,
    private destroyRef: DestroyRef
  ) {
    this.listenAuthState();
  }

  private listenAuthState(): void {
    this.authService.authUser$
      .pipe(
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(user => {
        if (user?.motoboyId) {
          this.startTracking(user.motoboyId);
          return;
        }
        this.stopTracking();
      });
  }

  private startTracking(motoboyId: number): void {
    if (this.isTracking) return;

    if (!navigator.geolocation) {
      console.error('Geolocation not supported');
      return;
    }

    this.isTracking = true;

    this.watchId = navigator.geolocation.watchPosition(
      position => {
        const locationData: DadosLocalizacaoMotoboy = {
          latitude: position.coords.latitude,
          longitude: position.coords.longitude,
        };

        this.sendLocation(motoboyId, locationData).subscribe({
          error: err => console.error('Error sending location', err),
        });
      },
      error => console.error('GPS error:', error),
      {
        enableHighAccuracy: true,
        maximumAge: 5000,
        timeout: 10000,
      }
    );
  }

  private stopTracking(): void {
    if (this.watchId !== undefined) {
      navigator.geolocation.clearWatch(this.watchId);
      this.watchId = undefined;
    }

    this.isTracking = false;
  }

  private sendLocation(
    motoboyId: number,
    locationData: DadosLocalizacaoMotoboy
  ): Observable<void> {
    return this.http.put<void>(
      `${this.apiUrl}/localizacao/${motoboyId}`,
      locationData
    );
  }

  getRoute(): Observable<ApiResponse<PontoRota>> {
    return this.http.get<ApiResponse<PontoRota>>(
      `${this.apiUrl}/route/${this.authService.getMotoboyId()}`
    );
  }
}
