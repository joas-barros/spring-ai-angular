import { HttpEventType, HttpDownloadProgressEvent, provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { SseClient } from './sse-client';

describe('SseClient', () => {
  let client: SseClient;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    client = TestBed.inject(SseClient);
    http = TestBed.inject(HttpTestingController);
  });

  it('should emit each event once, even when it arrives cut in half', () => {
    const received: unknown[] = [];
    client.post('/stream', {}).subscribe((event) => received.push(event));

    const request = http.expectOne('/stream');
    const first = 'event:answer\ndata:{"content":" 10"}\n\n';
    const second = 'event:answer\ndata:{"content":" reais"}\n\n';
    const progress = (partialText: string) =>
      request.event({ type: HttpEventType.DownloadProgress, loaded: 0, partialText } as HttpDownloadProgressEvent);

    progress(first + second.slice(0, 20));
    expect(received).toEqual([{ content: ' 10' }]);

    progress(first + second);
    request.flush(first + second);
    expect(received).toEqual([{ content: ' 10' }, { content: ' reais' }]);
  });
});
