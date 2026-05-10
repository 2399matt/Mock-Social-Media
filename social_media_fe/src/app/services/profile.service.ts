import {Injectable} from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {map, Observable} from "rxjs";
import {environment} from "../../environments/environment.development";

@Injectable({
  providedIn: 'root'
})
export class ProfileService {

  private readonly profilesUrl: string = environment.profilesApiUrl;

  constructor(private http: HttpClient) {

  }

  // Only used on init, resource handler everywhere else.
  fetchUserAvatar(): Observable<string> {
    return this.http.get<AvatarResponse>(`${this.profilesUrl}/me/avatar`).pipe(
      map(res => res.avatarUrl)
    );
  }

  fetchCurrentUserProfile(id: string): Observable<ProfileResponse> {
    return this.http.get<ProfileResponse>(`${this.profilesUrl}/${id}`);
  }

  changeAvatar(file: File): Observable<AvatarResponse> {
    const data = new FormData();
    data.append('avatar', file);
    return this.http.post<AvatarResponse>(`${this.profilesUrl}/me/avatar`, data);
  }

  updateProfile(username: string, description: string): Observable<ProfileResponse> {
    const body = {username, description};
    return this.http.put<ProfileResponse>(`${this.profilesUrl}/me`, body);
  }
}

export interface ProfileResponse {
  userId: string,
  username: string,
  description: string,
  avatarUrl: string,
  createdAt: Date
}

export interface AvatarResponse {
  avatarUrl: string;
}
