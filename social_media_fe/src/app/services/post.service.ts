import {Injectable} from '@angular/core';
import {environment} from "../../environments/environment.development";
import {HttpClient, HttpParams} from "@angular/common/http";
import {Observable} from "rxjs";

@Injectable({
  providedIn: 'root'
})
export class PostService {

  private readonly postApiUrl: string = environment.postsApiUrl;

  constructor(private http: HttpClient) {
  }

  fetchUsersPosts(id: string, page?: number): Observable<PagePostResponse> {
    let params = new HttpParams();
    if (page) {
      params = params.set('page', page - 1);
    }
    return this.http.get<PagePostResponse>(`${this.postApiUrl}/${id}`, {params});
  }

  fetchUsersFeed(page: number, term?: string): Observable<PagePostResponse> {
    let params = new HttpParams();
    if (page) {
      params = params.set('page', page - 1);
    }
    if (term) {
      params = params.set('term', term);
    }
    return this.http.get<PagePostResponse>(`${this.postApiUrl}/feed`, {params});
  }

  fetchAllPosts(page: number, term?: string): Observable<PagePostResponse> {
    let params = new HttpParams();
    if (page) {
      params = params.set('page', page - 1);
    }
    if (term) {
      params = params.set('term', term);
    }
    return this.http.get<PagePostResponse>(`${this.postApiUrl}`, {params});
  }

  createPost(content: string): Observable<void> {
    const body = {content};
    return this.http.post<void>(`${this.postApiUrl}`, body);
  }

  //TODO Figure out where this is going.
  likePost(postId: number): Observable<void> {
    return this.http.post<void>(`${this.postApiUrl}/${postId}/like`, null);
  }

  fetchCurrentUserLikedPosts(): Observable<number[]> {
    return this.http.get<number[]>(`${this.postApiUrl}/liked`);
  }

  fetchUserLikedPosts(userId: string): Observable<PagePostResponse> {
    return this.http.get<PagePostResponse>(`${this.postApiUrl}/liked/${userId}`);
  }


}

export interface PostResponse {
  id: number,
  userId: string,
  content: string,
  createdAt: Date,
  username: string,
  avatarUrl: string,
  likes: number
}

export interface PagePostResponse {
  content: PostResponse[],
  page: {
    size: number,
    number: number,
    totalElements: number,
    totalPages: number
  }
}
