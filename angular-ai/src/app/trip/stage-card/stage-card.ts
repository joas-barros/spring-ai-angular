import { Component, input } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';

@Component({
  imports: [MatCardModule, MatIconModule, MatProgressBarModule],
  selector: 'app-stage-card',
  styleUrl: './stage-card.scss',
  templateUrl: './stage-card.html',
})
export class StageCard {
  readonly heading = input.required<string>();
  readonly icon = input.required<string>();
  readonly ready = input.required<boolean>();
  readonly error = input<string>();
}
