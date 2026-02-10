import { ComponentFixture, TestBed } from '@angular/core/testing';

import { FretesAceitosComponent } from './fretes-aceitos.component';

describe('FretesAceitosComponent', () => {
  let component: FretesAceitosComponent;
  let fixture: ComponentFixture<FretesAceitosComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [FretesAceitosComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(FretesAceitosComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
