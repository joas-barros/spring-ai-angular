import { HttpClient, HttpDownloadProgressEvent, HttpEvent, HttpEventType } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { concatMap, defer, Observable } from 'rxjs';

@Service()
export class SseClient {

  private readonly http = inject(HttpClient);

  /**
   * Sends a POST and emits the JSON of each server-sent event as it arrives.
   */
  post<T>(url: string, body: unknown): Observable<T> {
    return defer(() => {
      let processed = 0; // how much of the text was already emitted

      return this.http
        .post(url, body, { observe: 'events', responseType: 'text', reportProgress: true })
        .pipe(
          concatMap((event) => {
            const text = receivedText(event);
            const end = text.lastIndexOf('\n\n'); // end of the last complete event
            if (end < processed) {
              return [];
            }
            const complete = text.slice(processed, end);
            processed = end + 2;
            return complete.split('\n\n').flatMap((block) => parseEvent<T>(block));
          }),
        );
    });
  }
}

function receivedText(event: HttpEvent<string>): string {
  switch (event.type) {
    case HttpEventType.DownloadProgress:
      return (event as HttpDownloadProgressEvent).partialText ?? '';
    case HttpEventType.Response:
      return event.body ?? '';
    default:
      return '';
  }
}

function parseEvent<T>(block: string): T[] {
  const data = block
    .split('\n')
    .filter((line) => line.startsWith('data:'))
    .map((line) => line.slice('data:'.length))
    .join('\n');
  return data ? [JSON.parse(data) as T] : [];
}
