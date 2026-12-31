import { HttpEventType, provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting, TestRequest } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { TripPlan } from './trip-plan';
import { TripService } from './trip-service';

const FLIGHT = 'event:flight\ndata:{"type":"flight","flight":{"airline":"SpringFly"}}\n\n';

describe('TripService', () => {
  let plans: TripPlan[];
  let request: TestRequest;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    plans = [];
    TestBed.inject(TripService).plan('Lisboa').subscribe((plan) => plans.push(plan));
    request = TestBed.inject(HttpTestingController).expectOne('/api/trip/plan/stream');
  });

  it('starts empty and emits the plan as it grows', () => {
    expect(request.request.body).toEqual({ message: 'Lisboa' });
    expect(plans).toEqual([{ errors: {}, done: false }]);

    request.event({ type: HttpEventType.DownloadProgress, loaded: 1, partialText: FLIGHT } as never);
    expect(plans.at(-1)?.flight?.airline).toBe('SpringFly');
    expect(plans.at(-1)?.done).toBe(false);

    request.flush(FLIGHT);
    expect(plans.at(-1)?.done).toBe(true);
  });

  it('keeps what arrived when the connection drops', () => {
    request.event({ type: HttpEventType.DownloadProgress, loaded: 1, partialText: FLIGHT } as never);
    request.error(new ProgressEvent('error'));
    expect(plans.at(-1)?.flight?.airline).toBe('SpringFly');
    expect(plans.at(-1)?.errors.details).toContain('connection was lost');
    expect(plans.at(-1)?.done).toBe(true);
  });
});
