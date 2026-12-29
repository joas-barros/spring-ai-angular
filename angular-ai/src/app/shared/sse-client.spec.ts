import { TestBed } from '@angular/core/testing';
import { SseClient } from './sse-client';

describe('SseClient', () => {
  let service: SseClient;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SseClient);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
