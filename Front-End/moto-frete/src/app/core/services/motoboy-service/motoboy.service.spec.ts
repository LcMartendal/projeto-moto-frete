import { TestBed } from '@angular/core/testing';

import { MotoboyService } from './motoboy.service';

describe('MotoboyService', () => {
  let service: MotoboyService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(MotoboyService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
