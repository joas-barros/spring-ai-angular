import { CurrencyPipe } from '@angular/common';
import { Component, computed, input } from '@angular/core';
import { Budget } from '../trip-models';

@Component({
  imports: [CurrencyPipe],
  selector: 'app-budget-card',
  styleUrl: './budget-card.scss',
  templateUrl: './budget-card.html',
})
export class BudgetCard {

  readonly budget = input.required<Budget>();

  protected readonly costs = computed(() => {
    const { flight, lodging, food, activities } = this.budget();
    return [
      { label: 'Flight', value: flight },
      { label: 'Lodging', value: lodging },
      { label: 'Food', value: food },
      { label: 'Activities', value: activities },
    ];
  });
}
