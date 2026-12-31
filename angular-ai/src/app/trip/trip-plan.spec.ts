import { TripDetails, TripEvent, TripFlight } from './trip-models';
import { applyEvent, EMPTY_PLAN, stageError } from './trip-plan';

const DETAILS = { destination: 'Lisboa' } as TripDetails;
const FLIGHT = { airline: 'SpringFly' } as TripFlight;

function planAfter(...events: TripEvent[]) {
  return events.reduce(applyEvent, EMPTY_PLAN);
}

describe('TripPlan', () => {
  it('keeps what already arrived', () => {
    const plan = planAfter({ type: 'details', details: DETAILS }, { type: 'flight', flight: FLIGHT });
    expect(plan).toEqual({ details: DETAILS, flight: FLIGHT, errors: {}, done: false });
  });

  it('does not change the previous plan', () => {
    planAfter({ type: 'error', stage: 'flight', message: 'x' }, { type: 'done' });
    expect(EMPTY_PLAN).toEqual({ errors: {}, done: false });
  });

  it('keeps an error in its own stage', () => {
    const plan = planAfter({ type: 'error', stage: 'flight', message: 'sem origem' });
    expect(stageError(plan, 'flight')).toBe('sem origem');
    expect(stageError(plan, 'budget')).toBeUndefined();
  });

  it('reports the missing stages only at the end', () => {
    const waiting = planAfter({ type: 'flight', flight: FLIGHT });
    expect(stageError(waiting, 'docs')).toBeUndefined();

    const finished = applyEvent(waiting, { type: 'done' });
    expect(stageError(finished, 'docs')).toBe('This part did not arrive.');
    expect(stageError(finished, 'flight')).toBeUndefined();
  });
});
