import { Component, effect, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatToolbarModule } from '@angular/material/toolbar';

@Component({
  imports: [MatButtonModule, MatCardModule, MatIconModule, MatToolbarModule],
  selector: 'app-cover-page',
  styleUrl: './cover-page.scss',
  templateUrl: './cover-page.html',
})
export class CoverPage {

  protected readonly photo = signal<File | undefined>(undefined);
  protected readonly previewUrl = signal<string | undefined>(undefined);

  constructor() {
    effect((onCleanup) => {
      const photo = this.photo();
      if (!photo) {
        return;
      }
      const url = URL.createObjectURL(photo);
      this.previewUrl.set(url);
      onCleanup(() => URL.revokeObjectURL(url)); // another photo, or the page closed
    });
  }

  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    input.value = ''; // lets the user pick the same file again

    if (file) {
      this.photo.set(file);
    }
  }
}
