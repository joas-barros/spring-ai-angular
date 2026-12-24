import { Component, signal } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatToolbar } from '@angular/material/toolbar';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { FormsModule } from '@angular/forms';
import { NgClass } from '@angular/common';

@Component({
  imports: [MatCardModule, MatToolbar, MatInputModule, MatButtonModule, MatIconModule, FormsModule, NgClass],
  selector: 'app-simple-chat',
  styleUrl: './simple-chat.scss',
  templateUrl: './simple-chat.html',
})
export class SimpleChat {

  userInput = '';

  messages = signal([
    {text: "Hello! How can I assist you today?", isBot: true},
  ]);

  sendMessage(): void {
    this.trimUserMessage();
    if (this.userInput !== '') {
      this.updateMessages(this.userInput);
      this.userInput = '';
      this.simulateResponse();
    }
  }

  private updateMessages(text: string, isBot = false): void {
    this.messages.update(messages => [...messages, {text: text, isBot: isBot}]);
  }

  private trimUserMessage(): void {
    this.userInput = this.userInput.trim();
  }

  private simulateResponse(): void {
    setTimeout(() => {
      const response = "This is a simulated response from the bot.";
      this.updateMessages(response, true);
    }, 2000);
  }
}
