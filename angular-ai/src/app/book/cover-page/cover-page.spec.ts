import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Subject } from 'rxjs';
import { CoverBook } from '../book-models';
import { BookService } from '../book-service';
import { CoverPage } from './cover-page';

const BOOK: CoverBook = {
  bookFound: true,
  title: 'Dom Casmurro',
  author: 'Machado de Assis',
  isbn: '',
  description: 'Bentinho desconfia de Capitu.',
};

describe('CoverPage', () => {
  let fixture: ComponentFixture<CoverPage>;
  let requests: Subject<CoverBook>[];

  beforeEach(async () => {
    // jsdom does not have these two functions
    let count = 0;
    URL.createObjectURL = vi.fn(() => `blob:photo-${++count}`);
    URL.revokeObjectURL = vi.fn();

    requests = [];
    const identifyCover = () => {
      const request = new Subject<CoverBook>();
      requests.push(request);
      return request;
    };
    TestBed.configureTestingModule({
      providers: [{ provide: BookService, useValue: { identifyCover } }],
    });
    fixture = TestBed.createComponent(CoverPage);
    await fixture.whenStable();
  });

  const text = () => fixture.nativeElement.textContent as string;

  function choosePhoto() {
    fixture.componentInstance['photo'].set(new File(['x'], 'cover.jpg'));
    TestBed.tick();
  }

  it('shows the book', async () => {
    choosePhoto();
    expect(text()).toContain('Reading the cover...');

    requests[0].next(BOOK);
    requests[0].complete();
    await fixture.whenStable();
    expect(text()).toContain('Dom Casmurro');
    expect(text()).toContain('No readable ISBN in the photo');
  });

  it('says when there is no book', async () => {
    choosePhoto();
    requests[0].next({ bookFound: false, title: '', author: '', isbn: '', description: '' });
    await fixture.whenStable();
    expect(text()).toContain('No book recognized');
  });

  it('drops the previous photo when another one is chosen', () => {
    choosePhoto();
    choosePhoto();
    expect(requests[0].observed).toBe(false);
    expect(requests[1].observed).toBe(true);
    expect(URL.revokeObjectURL).toHaveBeenCalledWith('blob:photo-1');
  });

  it('explains a timeout and tries again', async () => {
    choosePhoto();
    requests[0].error(new HttpErrorResponse({ status: 504 }));
    await fixture.whenStable();
    expect(text()).toContain('The model took too long to answer.');

    fixture.nativeElement.querySelector('.result button').click();
    TestBed.tick();
    expect(requests.length).toBe(2);
    expect(text()).toContain('Reading the cover...');
  });
});
