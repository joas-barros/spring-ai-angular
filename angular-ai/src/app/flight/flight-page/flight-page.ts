import { Component } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { ConciergePanel } from '../concierge-panel/concierge-panel';
import { ReservationList } from '../reservation-list/reservation-list';

@Component({
  imports: [MatCardModule, MatSidenavModule, MatToolbarModule, ReservationList, ConciergePanel],
  selector: 'app-flight-page',
  styleUrl: './flight-page.scss',
  templateUrl: './flight-page.html',
})
export class FlightPage {}
