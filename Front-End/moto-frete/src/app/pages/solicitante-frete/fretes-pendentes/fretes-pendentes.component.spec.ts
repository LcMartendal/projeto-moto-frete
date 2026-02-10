import { ComponentFixture, TestBed } from '@angular/core/testing';

import { FretesPendentesComponent } from './fretes-pendentes.component';

describe('FretesPendentesComponent', () => {
  let component: FretesPendentesComponent;
  let fixture: ComponentFixture<FretesPendentesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [FretesPendentesComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(FretesPendentesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
