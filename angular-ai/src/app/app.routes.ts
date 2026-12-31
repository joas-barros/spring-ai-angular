import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'simple-chat',
    pathMatch: 'full'
  },
  {
  path: 'document-chat',
  loadComponent: () => import('./chat/document-chat/document-chat').then(c => c.DocumentChat)
  },
  {
    path: 'simple-chat',
    loadComponent: () => import('./chat/simple-chat/simple-chat').then(c => c.SimpleChat)
  },
  {
    path: 'memory-chat',
    loadComponent: () => import('./chat/memory-chat/chat-list/chat-list').then(c => c.ChatList)
  },
  {
  path: 'flight-reservation',
  loadComponent: () => import('./flight/flight-page/flight-page').then(c => c.FlightPage)
  },
  {
  path: 'book-cover',
  loadComponent: () => import('./book/cover-page/cover-page').then(c => c.CoverPage)
  },
  {
  path: 'trip',
  loadComponent: () => import('./trip/trip-page/trip-page').then(c => c.TripPage)
  },
  { path: '**', redirectTo: 'simple-chat' }

];
