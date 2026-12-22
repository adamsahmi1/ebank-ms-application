import { Component, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { AsyncPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MarkdownComponent } from 'ngx-markdown';
import { Observable } from 'rxjs';
import { LoadingService } from '../services/loading-service';

@Component({
  selector: 'app-bot',
  imports: [FormsModule, AsyncPipe, MarkdownComponent],
  templateUrl: './bot.html',
  styleUrl: './bot.css',
})
export class Bot {
  private http = inject(HttpClient);
  public loadingService = inject(LoadingService);
  query: any;
  response$!: Observable<string>;

  askAgent() {
    this.response$ = this.http.get('http://localhost:9999/EBANK-BOT/chat?query=' + this.query, {
      responseType: 'text',
    });
  }
}
