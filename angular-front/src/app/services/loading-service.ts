import { Injectable, signal } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class LoadingService {
  private loading = signal<boolean>(false);
  public isLoading = this.loading.asReadonly();

  setLoading(value: boolean) {
    this.loading.set(value);
  }
}
