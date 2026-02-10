import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SolicitanteFreteComponent } from './solicitante-frete.component';

describe('SolicitanteFreteComponent', () => {
  let component: SolicitanteFreteComponent;
  let fixture: ComponentFixture<SolicitanteFreteComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SolicitanteFreteComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(SolicitanteFreteComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
