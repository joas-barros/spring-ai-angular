import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CancelConfirmation } from './cancel-confirmation';

describe('CancelConfirmation', () => {
  let component: CancelConfirmation;
  let fixture: ComponentFixture<CancelConfirmation>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CancelConfirmation],
    }).compileComponents();

    fixture = TestBed.createComponent(CancelConfirmation);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
