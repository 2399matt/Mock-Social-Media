import {Injectable} from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {BehaviorSubject, map, Observable, ReplaySubject, tap} from "rxjs";
import {environment} from "../../environments/environment.development";

@Injectable({
  providedIn: 'root'
})
export class FollowerService {

  private readonly profileApiUrl: string = environment.profilesApiUrl;
  private pendingFollowers = new BehaviorSubject<FollowerListItem[]>([]);
  public pendingFollowers$ = this.pendingFollowers.asObservable();
  private currUserFollows = new ReplaySubject<FollowResponse>(1);
  public currUserFollows$ = this.currUserFollows.asObservable();

  constructor(private http: HttpClient) {

  }

  // using this cache for ownProfile == true, gonna have to check for stale data
  loadCurrUserFollowings(): Observable<FollowResponse> {
      return this.http.get<FollowResponse>(`${this.profileApiUrl}/me/follows`).pipe(
        tap(res => this.currUserFollows.next(res))
      );
  }

  fetchUserFollows(id: string): Observable<FollowResponse> {
    return this.http.get<FollowResponse>(`${this.profileApiUrl}/${id}/follows`);
  }

  fetchPendingFollowerList(): Observable<FollowerListItem[]> {
    return this.http.get<FollowerListItem[]>(`${this.profileApiUrl}/me/pending`).pipe(
      tap(pending => this.pendingFollowers.next(pending))
    );
  }

  unfollowUser(recipId: string): Observable<void> {
    return this.http.post<void>(`${this.profileApiUrl}/requests/${recipId}/unfollow`, {}).pipe(
      tap(() => this.loadCurrUserFollowings().subscribe())
    );
  }

  sendFollowerRequest(recipId: string): Observable<void> {
    return this.http.post<void>(`${this.profileApiUrl}/requests/${recipId}/send`, {});
  }

  acceptFollowerRequest(senderId: string): Observable<void> {
    return this.http.post<void>(`${this.profileApiUrl}/requests/${senderId}/accept`, {}).pipe(
      tap(() => {
        const currentPending = this.pendingFollowers.value;
        this.pendingFollowers.next(currentPending.filter(req => req.userId !== senderId));
        this.loadCurrUserFollowings().subscribe();
      })
    );
  }

  rejectFollowerRequest(senderId: string): Observable<void> {
    return this.http.post<void>(`${this.profileApiUrl}/requests/${senderId}/reject`, {}).pipe(
      tap(() => {
        const currentPending = this.pendingFollowers.value;
        this.pendingFollowers.next(currentPending.filter(req => req.userId !== senderId));
      })
    );
  }
}

export interface FollowResponse {
  followers: FollowerListItem[],
  following: FollowerListItem[]
}
export interface FollowerListItem {
  userId: string,
  username: string,
  avatarUrl: string
}
