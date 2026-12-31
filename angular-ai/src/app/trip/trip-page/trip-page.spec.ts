import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Subject } from 'rxjs';
import { Budget, TripDetails, TripFlight } from '../trip-models';
import { EMPTY_PLAN, TripPlan } from '../trip-plan';
import { TripService } from '../trip-service';
import { TripPage } from './trip-page';

const DETAILS: TripDetails = {
  origin: 'Fortaleza',
  destination: 'Lisboa',
  startDate: '2027-01-10',
  endDate: '2027-01-14',
  travelers: 2,
  budget: 10000,
  currency: 'BRL',
  interests: 'museus',
};
const FLIGHT = { airline: 'SpringFly', currency: 'USD', totalPrice: 900, pricePerPerson: 450 } as TripFlight;
const BUDGET: Budget = {
  currency: 'BRL', flight: null, lodging: 6000, food: 3000, activities: 2000, total: 11000, remaining: -1000, tip: '',
};

describe('TripPage', () => {
  let fixture: ComponentFixture<TripPage>;
  let plans: Subject<TripPlan>[];

  beforeEach(async () => {
    plans = [];
    const plan = () => {
      const subject = new Subject<TripPlan>();
      plans.push(subject);
      return subject;
    };
    TestBed.configureTestingModule({ providers: [{ provide: TripService, useValue: { plan } }] });
    fixture = TestBed.createComponent(TripPage);
    await fixture.whenStable();
  });

  const text = () => fixture.nativeElement.textContent as string;
  const waiting = () => fixture.nativeElement.querySelectorAll('mat-progress-bar').length;

  function planTrip() {
    fixture.componentInstance['userInput'].set('Lisboa');
    fixture.componentInstance.planTrip();
    TestBed.tick();
  }

  async function receive(plan: Partial<TripPlan>) {
    plans.at(-1)!.next({ ...EMPTY_PLAN, ...plan });
    await fixture.whenStable();
  }

  it('shows each part as soon as it arrives', async () => {
    planTrip();
    await receive({});
    expect(text()).toContain('Reading your request...');

    await receive({ details: DETAILS });
    expect(text()).toContain('Fortaleza → Lisboa');
    expect(waiting()).toBe(4);

    await receive({ details: DETAILS, flight: FLIGHT });
    expect(text()).toContain('SpringFly');
    expect(waiting()).toBe(3);
  });

  it('shows the error of one stage and keeps the others', async () => {
    planTrip();
    await receive({ details: DETAILS, budget: BUDGET, errors: { flight: 'Diga de onde você sai' } });
    expect(text()).toContain('Diga de onde você sai');
    expect(text()).toContain('not included');
    expect(text()).toContain('Over budget by');
    expect(waiting()).toBe(2);
  });

  it('shows only the message when the request was not understood', async () => {
    planTrip();
    await receive({ errors: { details: 'Diga para onde você quer viajar.' }, done: true });
    expect(text()).toContain('Diga para onde você quer viajar.');
    expect(fixture.nativeElement.querySelector('app-stage-card')).toBeNull();
  });

  it('closes the connection when canceled', async () => {
    planTrip();
    await receive({ details: DETAILS });
    fixture.componentInstance.cancel();
    TestBed.tick();
    expect(plans[0].observed).toBe(false);
    expect(text()).not.toContain('Lisboa');
  });
});
