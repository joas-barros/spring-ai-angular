import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { defer, switchMap } from 'rxjs';
import { shrinkImage } from '../shared/shrink-image';
import { CoverBook } from './book-models';

@Service()
export class BookService {

  private readonly API = '/api/books';
  private readonly http = inject(HttpClient);

  /**
   * Identify a book from the photo of its cover: POST /api/books/identify-cover
   */
  identifyCover(photo: File) {
    return defer(() => shrinkImage(photo)).pipe(
      switchMap((image) => {
        const formData = new FormData();
        formData.append('file', image, 'cover.jpg');
        return this.http.post<CoverBook>(`${this.API}/identify-cover`, formData);
      }),
    );
  }
}
