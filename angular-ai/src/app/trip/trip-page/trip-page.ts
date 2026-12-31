import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { BudgetCard } from '../budget-card/budget-card';
import { DocsCard } from '../docs-card/docs-card';
import { FlightCard } from '../flight-card/flight-card';
import { ItineraryCard } from '../itinerary-card/itinerary-card';
import { StageCard } from '../stage-card/stage-card';
import { stageError } from '../trip-plan';
import { TripService } from '../trip-service';

@Component({
  imports: [
    CurrencyPipe, DatePipe, FormsModule, MatButtonModule, MatIconModule, MatInputModule,
    StageCard, FlightCard, ItineraryCard, BudgetCard, DocsCard,
  ],
  selector: 'app-trip-page',
  styleUrl: './trip-page.scss',
  templateUrl: './trip-page.html',
})
export class TripPage {

  private readonly tripService = inject(TripService);

  protected readonly maxLength = 500; // same limit as TripPlanRequest
  protected readonly userInput = signal('');

  // A new object for each click, so that the same text can be planned again
  private readonly request = signal<{ message: string } | undefined>(undefined);

  protected readonly planResource = rxResource({
    params: () => this.request(),
    stream: ({ params }) => this.tripService.plan(params.message),
  });

  protected readonly isPlanning = computed(() => {
    const plan = this.planResource.value();
    return !!plan && !plan.done;
  });

  protected readonly stageError = stageError;

  planTrip() {
    const message = this.userInput().trim();
    if (message && !this.isPlanning()) {
      this.request.set({ message });
    }
  }

  cancel() {
    this.request.set(undefined); // closes the connection and clears the plan
  }

  onEnter(event: Event) {
    if (!(event as KeyboardEvent).shiftKey) {
      event.preventDefault();
      this.planTrip();
    }
  }
}
