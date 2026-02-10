import { ComponentFixture, TestBed } from '@angular/core/testing';

import { NovoFreteComponent } from './novo-frete.component';

describe('NovoFreteComponent', () => {
  let component: NovoFreteComponent;
  let fixture: ComponentFixture<NovoFreteComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [NovoFreteComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(NovoFreteComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
