import { Budget, Itinerary, TravelDocs, TripDetails, TripEvent, TripFlight, TripStage } from './trip-models';

/** What is known about the plan so far. */
export interface TripPlan {
  details?: TripDetails;
  flight?: TripFlight;
  itinerary?: Itinerary;
  budget?: Budget;
  docs?: TravelDocs;
  errors: Partial<Record<TripStage, string>>;
  done: boolean;
}

export const EMPTY_PLAN: TripPlan = { errors: {}, done: false };

/** Returns the plan after one more event, without changing the previous one. */
export function applyEvent(plan: TripPlan, event: TripEvent): TripPlan {
  switch (event.type) {
    case 'details':
      return { ...plan, details: event.details };
    case 'flight':
      return { ...plan, flight: event.flight };
    case 'itinerary':
      return { ...plan, itinerary: event.itinerary };
    case 'budget':
      return { ...plan, budget: event.budget };
    case 'docs':
      return { ...plan, docs: event.docs };
    case 'error':
      return { ...plan, errors: { ...plan.errors, [event.stage]: event.message } };
    case 'done':
      return { ...plan, done: true };
  }
}

/** The error of a stage, or a notice when the plan ended without it. */
export function stageError(plan: TripPlan, stage: TripStage): string | undefined {
  if (plan.errors[stage]) {
    return plan.errors[stage];
  }
  return plan.done && !plan[stage] ? 'This part did not arrive.' : undefined;
}
