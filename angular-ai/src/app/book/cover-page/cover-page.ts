import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, effect, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatToolbarModule } from '@angular/material/toolbar';
import { UnreadableImageError } from '../../shared/shrink-image';
import { BookService } from '../book-service';

@Component({
  imports: [MatButtonModule, MatCardModule, MatIconModule, MatToolbarModule, MatProgressBarModule],
  selector: 'app-cover-page',
  styleUrl: './cover-page.scss',
  templateUrl: './cover-page.html',
})
export class CoverPage {

  private readonly bookService = inject(BookService);

  protected readonly photo = signal<File | undefined>(undefined);
  protected readonly previewUrl = signal<string | undefined>(undefined);

  protected readonly book = rxResource({
    params: () => this.photo(),
    stream: ({ params: photo }) => this.bookService.identifyCover(photo),
  });

  protected readonly errorMessage = computed(() => {
    const error = this.book.error();
    if (!error) {
      return undefined;
    }
    if (error instanceof UnreadableImageError) {
      return 'Your browser could not open this file. Try a PNG, JPEG or WebP image.';
    }
    if (error instanceof HttpErrorResponse && error.status === 504) {
      return 'The model took too long to answer.';
    }
    return 'Unable to identify the cover right now.';
  });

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
