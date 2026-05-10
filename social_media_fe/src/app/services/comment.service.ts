import {Injectable} from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {environment} from "../../environments/environment.development";
import {Observable} from "rxjs";

@Injectable({
  providedIn: 'root'
})
export class CommentService {

  private readonly postApiUrl: string = environment.postsApiUrl;

  constructor(private http: HttpClient) {
  }

  fetchComments(postId: number): Observable<Comment[]> {
    return this.http.get<Comment[]>(`${this.postApiUrl}/${postId}/comments`);
  }

  createComment(postId: number, body: string): Observable<Comment> {
    return this.http.post<Comment>(`${this.postApiUrl}/${postId}/comments`, {body});
  }
}

export interface Comment {
  id: number,
  postId: number
  userId: string,
  username: string,
  avatarUrl: string,
  body: string
}
