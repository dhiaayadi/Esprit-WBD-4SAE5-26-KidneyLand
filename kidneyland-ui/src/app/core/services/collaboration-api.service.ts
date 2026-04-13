import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { CommentCreateRequest, ContextualComment } from '../models/comment.model';

@Injectable({ providedIn: 'root' })
export class CollaborationApiService {
  private readonly comments = `${environment.apiUrl}/collaboration-service/api/comments`;
  private readonly mentions = `${environment.apiUrl}/collaboration-service/api/mentions`;

  constructor(private http: HttpClient) {}

  commentsByAppointment(appointmentId: number): Observable<ContextualComment[]> {
    return this.http.get<ContextualComment[]>(this.comments, {
      params: { type: 'APPOINTMENT', referenceId: String(appointmentId) },
    });
  }

  /** Demo: list all comments (Collaboration-Service). */
  listAllForDemo(): Observable<ContextualComment[]> {
    return this.http.get<ContextualComment[]>(`${this.comments}/demo/list-all`);
  }

  createComment(body: CommentCreateRequest): Observable<ContextualComment> {
    return this.http.post<ContextualComment>(this.comments, body);
  }

  updateComment(id: number, body: { content?: string }): Observable<ContextualComment> {
    return this.http.patch<ContextualComment>(`${this.comments}/${id}`, body);
  }

  deleteComment(id: number): Observable<void> {
    return this.http.delete<void>(`${this.comments}/${id}`);
  }

  addMentions(commentId: number, doctorIds: number[]): Observable<unknown> {
    return this.http.post(`${this.mentions}`, { commentId, doctorIds });
  }

  myMentions(): Observable<unknown[]> {
    return this.http.get<unknown[]>(`${this.mentions}/my`);
  }

  unreadMentionCount(): Observable<number> {
    return this.http.get<number>(`${this.mentions}/unread-count`);
  }

  markMentionRead(mentionId: number): Observable<void> {
    return this.http.patch<void>(`${this.mentions}/${mentionId}/read`, {});
  }
}
