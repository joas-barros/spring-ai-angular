import { Component, signal } from '@angular/core';
import { RouterOutlet, RouterLink } from '@angular/router';
import {MatToolbarModule} from '@angular/material/toolbar';
import {MatButtonModule} from '@angular/material/button';
import { ChatList } from './chat/memory-chat/chat-list/chat-list';

@Component({
  imports: [RouterOutlet, RouterLink, MatToolbarModule, MatButtonModule, ChatList],
  selector: 'app-root',
  styleUrl: './app.scss',
  templateUrl: './app.html',
})
export class App {
  protected readonly title = signal('AI-SPRING-ANGULAR');
}
