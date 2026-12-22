import { Component, inject } from '@angular/core';
import { HttpClient, HttpDownloadProgressEvent, HttpEventType } from '@angular/common/http';
import { AsyncPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MarkdownComponent } from 'ngx-markdown';
import { map, Observable } from 'rxjs';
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
  response$!: Observable<any>;

  askAgent() {
    this.response$ = this.http.get('http://localhost:9999/EBANK-BOT/chat?query=' + this.query, {
      responseType: 'text',
    });
  }

  askAgentStream() {
    this.response$ = this.http
      .get('http://localhost:9999/EBANK-BOT/chatStream?query=' + this.query, {
        responseType: 'text',
        observe: 'events',
        reportProgress: true,
      })
      .pipe(
        map((event) => {
          switch (event.type) {
            case HttpEventType.Sent:
              return { type: 'SENT' };
            case HttpEventType.DownloadProgress:
              return { type: 'RESPONSE', content: (event as HttpDownloadProgressEvent).partialText };
            case HttpEventType.Response:
              return { type: 'RESPONSE', content: event.body };
            default:
              return { type: 'OTHER', event: event };
          }
        })
      );
  }
}
