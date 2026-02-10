import { ComponentFixture, TestBed } from '@angular/core/testing';

import { FretesConcluidosComponent } from './fretes-concluidos.component';

describe('FretesConcluidosComponent', () => {
  let component: FretesConcluidosComponent;
  let fixture: ComponentFixture<FretesConcluidosComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [FretesConcluidosComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(FretesConcluidosComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
