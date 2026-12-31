import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { LoadingService } from '../services/loading.service';
import { loadingInterceptor } from './loading.interceptor';

describe('loadingInterceptor', () => {
  it('should be loading until the response arrives', () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(withInterceptors([loadingInterceptor])), provideHttpClientTesting()],
    });
    const loading = TestBed.inject(LoadingService);
    TestBed.inject(HttpClient).get('/x').subscribe();
    expect(loading.isLoading()).toBe(true);
    TestBed.inject(HttpTestingController).expectOne('/x').flush({});
    expect(loading.isLoading()).toBe(false);
  });
});
