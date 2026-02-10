import { Component, inject, OnInit } from '@angular/core';
import { FreteService } from '../../../core/services/frete-service/frete.service';
import { Frete, PontoRota, StatusFrete, TipoPonto } from '../../../core/models/frete/frete.model';
import { MatCardModule } from '@angular/material/card';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatBadgeModule } from '@angular/material/badge';
import { GoogleMapsModule } from '@angular/google-maps';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-corridas',
  imports: [CommonModule, MatBadgeModule, MatCardModule, MatToolbarModule, MatButtonModule, MatIconModule, MatSlideToggleModule, GoogleMapsModule],
  templateUrl: './corridas.component.html',
  styleUrl: './corridas.component.scss'
})
export class CorridasComponent implements OnInit {
  private freteService = inject(FreteService);

  directionsResult?: google.maps.DirectionsResult;

  pontos: PontoRota[] = [];
  fretesAceitos: Frete[] = [];
  freteDetalheAberto: number | null = null;

  watchId?: number;

  center: google.maps.LatLngLiteral = {
    lat: this.pontos.find((p) => {p.tipo === TipoPonto.POSICAO_MOTOBOY})?.latitude as number,
    lng: this.pontos.find((p) => {p.tipo === TipoPonto.POSICAO_MOTOBOY})?.longitude as number,
  };


  ngOnInit() {
    this.freteService.buscarFretesPorStatus(StatusFrete.ACEITO).subscribe({
      next: (response) => {
        this.fretesAceitos = response.data.content;
      },
      error: (err) => {
        console.error('Erro ao buscar fretes:', err);
      },
    });

    this.freteService.rota().subscribe({
      next: (res) => {
        this.pontos = res.data;
        this.montarRota();

        this.freteService.inserirPontos(this.pontos);
      },
      error: (err) => {
        console.error('Erro ao buscar rota:', err);
      },
    });
  }

  concluirFrete(frete: any) {
    this.freteService.concluirFrete(frete.id).subscribe({
      next: () => {
        this.fretesAceitos = this.fretesAceitos.filter(
          (f) => f.id !== frete.id,
        );

        if (this.freteDetalheAberto === frete.id) {
          this.freteDetalheAberto = null;
        }

        this.montarRota();
        this.freteService.inserirPontos(this.pontos);
      },
      error: (err) => {
        console.error('Erro ao concluir frete', err);
      },
    });
  }

  detalhesFrete(frete: any) {
    this.freteDetalheAberto =
      this.freteDetalheAberto === frete.id ? null : frete.id;
  }

  montarRota() {
    if (!this.pontos || this.pontos.length === 0) {
      console.error('Nenhum ponto disponível para montar a rota');
      return;
    }

    const origem = this.pontos.find(
      (p) => p.tipo === TipoPonto.POSICAO_MOTOBOY,
    );

    const destino = this.pontos[this.pontos.length - 1];

    const waypoints = this.pontos
      .slice(1, this.pontos.length - 1)
      .map((p) => ({
        location: { lat: p.latitude, lng: p.longitude },
        stopover: true,
      }));

    if (!origem || !destino) {
      console.error('Origem ou destino não encontrado');
      return;
    }

    const directionsService = new google.maps.DirectionsService();

    directionsService.route(
      {
        origin: { lat: origem.latitude, lng: origem.longitude },
        destination: { lat: destino.latitude, lng: destino.longitude },
        waypoints,
        travelMode: google.maps.TravelMode.DRIVING,
      },
      (result, status) => {
        if (status === google.maps.DirectionsStatus.OK && result) {
          this.directionsResult = result;
          this.center = {
            lat: origem.latitude,
            lng: origem.longitude,
          };
        } else {
          console.error('Erro ao gerar rota:', status);
        }
      },
    );
  }

  iniciarNavegacao() {
    if (!this.pontos || this.pontos.length < 2) {
      console.error('Não há pontos suficientes para iniciar a navegação');
      return;
    }

    // Origem → posição do motoboy
    const origem = this.pontos.find(
      (p) => p.tipo === TipoPonto.POSICAO_MOTOBOY,
    );
    // Destino final → último ponto do array
    const destino = this.pontos[this.pontos.length - 1];

    if (!origem || !destino) {
      console.error('Origem ou destino não encontrado');
      return;
    }

    const origin = `${origem.latitude},${origem.longitude}`;
    const destination = `${destino.latitude},${destino.longitude}`;

    // Waypoints → todos os pontos intermediários (origens e destinos), exceto o último
    const waypointsArray = this.pontos
      .slice(1, this.pontos.length - 1) // do segundo ao penúltimo
      .map((p) => `${p.latitude},${p.longitude}`);

    let url =
      `https://www.google.com/maps/dir/?api=1` +
      `&origin=${encodeURIComponent(origin)}` +
      `&destination=${encodeURIComponent(destination)}` +
      `&travelmode=driving`;

    if (waypointsArray.length > 0) {
      url += `&waypoints=${encodeURIComponent(waypointsArray.join('|'))}`;
    }

    window.open(url, '_blank');
  }

  private localizacaoMotoboy(): number[] {
    const posicao = this.pontos.find(
      (p) => p.tipo === TipoPonto.POSICAO_MOTOBOY,
    );

    const coordenadas: number[] = [
      posicao?.latitude as number,
      posicao?.longitude as number
    ];

    return coordenadas;
  }
}
