import { TestBed } from '@angular/core/testing';

import { SolicitanteFreteService } from './solicitante-frete.service';

describe('SolicitanteFreteService', () => {
  let service: SolicitanteFreteService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SolicitanteFreteService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
