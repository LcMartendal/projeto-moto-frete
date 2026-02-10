import { ComponentFixture, TestBed } from '@angular/core/testing';

import { HistoricoCorridasComponent } from './historico-corridas.component';

describe('HistoricoCorridasComponent', () => {
  let component: HistoricoCorridasComponent;
  let fixture: ComponentFixture<HistoricoCorridasComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HistoricoCorridasComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(HistoricoCorridasComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
