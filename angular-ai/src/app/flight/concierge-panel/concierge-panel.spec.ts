import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ConciergePanel } from './concierge-panel';

describe('ConciergePanel', () => {
  let component: ConciergePanel;
  let fixture: ComponentFixture<ConciergePanel>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ConciergePanel],
    }).compileComponents();

    fixture = TestBed.createComponent(ConciergePanel);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
